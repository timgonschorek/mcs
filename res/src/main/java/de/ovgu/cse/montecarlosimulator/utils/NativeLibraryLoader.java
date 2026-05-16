package de.ovgu.cse.montecarlosimulator.utils;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Shared lookup for project-internal JNI libraries (libmcsopti, libbwmclib, ...).
 *
 * Lookup order:
 * 1. -D{configuredLibProperty}=&lt;abs path to the .so/.dll&gt;
 * 2. System.loadLibrary(libName) — i.e. java.library.path
 * 3. The configured directory (-D{configuredDirProperty}=...) plus the built-in candidate list.
 *
 * Loaders are stateful: a successful {@link #load()} sets an internal "loaded" flag so subsequent
 * calls are no-ops, even if the lookup heuristic changes between calls.
 */
public final class NativeLibraryLoader {

    private final String libName;
    private final String configuredDirProperty;
    private final String configuredLibProperty;
    private final List<String> extraDirSubpaths;
    private final List<Path> extraAbsoluteDirs;
    private volatile boolean loaded;
    private final Object loadLock = new Object();

    /**
     * @param libName               OS-agnostic library name, e.g. "mcsopti" → "libmcsopti.so" / "mcsopti.dll".
     * @param configuredDirProperty -D-property name carrying a directory containing the lib.
     * @param configuredLibProperty -D-property name carrying an absolute path to the lib file.
     * @param extraDirSubpaths      Extra subdirectory names to probe under user.dir and its parent.
     *                              E.g. ["mcsopti-native", "mcsopti-lib"].
     * @param extraAbsoluteDirs     Extra absolute directory candidates (deployment-specific paths).
     */
    public NativeLibraryLoader(String libName,
                               String configuredDirProperty,
                               String configuredLibProperty,
                               List<String> extraDirSubpaths,
                               List<Path> extraAbsoluteDirs) {
        this.libName = Objects.requireNonNull(libName, "libName");
        this.configuredDirProperty = Objects.requireNonNull(configuredDirProperty, "configuredDirProperty");
        this.configuredLibProperty = Objects.requireNonNull(configuredLibProperty, "configuredLibProperty");
        this.extraDirSubpaths = extraDirSubpaths == null ? Collections.emptyList() : new ArrayList<>(extraDirSubpaths);
        this.extraAbsoluteDirs = extraAbsoluteDirs == null ? Collections.emptyList() : new ArrayList<>(extraAbsoluteDirs);
    }

    public void load() {
        if (loaded) return;
        synchronized (loadLock) {
            if (loaded) return;
            loadInternal();
            loaded = true;
        }
    }

    public boolean isLoaded() {
        return loaded;
    }

    private void loadInternal() {
        Path configuredLibPath = trimmedPath(System.getProperty(configuredLibProperty));
        if (configuredLibPath != null && Files.isRegularFile(configuredLibPath)) {
            System.load(configuredLibPath.toAbsolutePath().toString());
            return;
        }

        try {
            System.loadLibrary(libName);
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // fall through to directory search
        }

        String mappedLibName = System.mapLibraryName(libName);
        Path userDir = Paths.get(System.getProperty("user.dir"));
        List<Path> dirs = buildCandidateDirectories(userDir, trimmedPath(System.getProperty(configuredDirProperty)));

        for (Path dir : dirs) {
            Path loaded = tryLoadFromDirectory(mappedLibName, dir);
            if (loaded != null) return;
        }

        throw new UnsatisfiedLinkError(buildFailureMessage(mappedLibName, dirs));
    }

    // -------- visible for testing / for callers that want to inspect lookup behaviour --------

    public List<Path> buildCandidateDirectories(Path userDir, Path configuredDir) {
        Set<Path> dirs = new LinkedHashSet<>();
        if (configuredDir != null) dirs.add(configuredDir);
        for (String sub : extraDirSubpaths) {
            addCandidateUnder(dirs, userDir, sub);
        }
        dirs.add(userDir);
        Path parent = userDir.getParent();
        if (parent != null) {
            for (String sub : extraDirSubpaths) {
                addCandidateUnder(dirs, parent, sub);
            }
        }
        dirs.addAll(extraAbsoluteDirs);
        return new ArrayList<>(dirs);
    }

    private static void addCandidateUnder(Set<Path> dirs, Path base, String subdirName) {
        dirs.add(base.resolve("target").resolve(subdirName));
        dirs.add(base.resolve(subdirName));
        dirs.add(base.resolve("res").resolve("target").resolve(subdirName));
        dirs.add(base.resolve("mcscmd").resolve("target").resolve(subdirName));
    }

    public static Path tryLoadFromDirectory(String mappedLibName, Path directory) {
        Path candidate = findLoadCandidate(mappedLibName, directory);
        if (candidate == null) return null;
        System.load(candidate.toAbsolutePath().toString());
        return candidate;
    }

    public static Path findLoadCandidate(String mappedLibName, Path directory) {
        if (directory == null || !Files.isDirectory(directory)) return null;

        Path exact = directory.resolve(mappedLibName);
        if (Files.isRegularFile(exact)) return exact;

        Path nested = findNestedLoadCandidate(mappedLibName, directory);
        if (nested != null) return nested;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, mappedLibName + "*")) {
            Path preferred = null;
            for (Path c : stream) {
                if (Files.isRegularFile(c)
                        && (preferred == null || compareCandidates(mappedLibName, c, preferred) > 0)) {
                    preferred = c;
                }
            }
            return preferred;
        } catch (IOException ignored) {
            return null;
        }
    }

    private static Path findNestedLoadCandidate(String mappedLibName, Path rootDir) {
        String prefix = mappedLibName + ".";
        try (Stream<Path> stream = Files.walk(rootDir, 6)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.equals(mappedLibName) || name.startsWith(prefix);
                    })
                    .max((l, r) -> compareCandidates(mappedLibName, l, r))
                    .orElse(null);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static int compareCandidates(String mappedLibName, Path left, Path right) {
        String leftName = left.getFileName().toString();
        String rightName = right.getFileName().toString();
        boolean leftExact = leftName.equals(mappedLibName);
        boolean rightExact = rightName.equals(mappedLibName);
        if (leftExact != rightExact) return leftExact ? 1 : -1;

        String leftSuffix = leftName.length() > mappedLibName.length() ? leftName.substring(mappedLibName.length()) : "";
        String rightSuffix = rightName.length() > mappedLibName.length() ? rightName.substring(mappedLibName.length()) : "";
        int versionCmp = compareNumericParts(leftSuffix, rightSuffix);
        if (versionCmp != 0) return versionCmp;
        return left.toString().toLowerCase(Locale.ROOT).compareTo(right.toString().toLowerCase(Locale.ROOT));
    }

    private static int compareNumericParts(String left, String right) {
        String[] partsLeft = left.split("[^0-9]+");
        String[] partsRight = right.split("[^0-9]+");
        int max = Math.max(partsLeft.length, partsRight.length);
        for (int i = 0; i < max; i++) {
            long pl = parseLongSafe(i < partsLeft.length ? partsLeft[i] : "");
            long pr = parseLongSafe(i < partsRight.length ? partsRight[i] : "");
            int cmp = Long.compare(pl, pr);
            if (cmp != 0) return cmp;
        }
        return left.compareTo(right);
    }

    private static long parseLongSafe(String s) {
        if (s == null || s.isEmpty()) return 0L;
        try { return Long.parseLong(s); } catch (NumberFormatException ignored) { return 0L; }
    }

    private String buildFailureMessage(String mappedLibName, List<Path> candidateDirectories) {
        StringBuilder sb = new StringBuilder();
        sb.append("Unable to load native library '").append(mappedLibName)
          .append("'. Tried java.library.path and directories: ");
        for (int i = 0; i < candidateDirectories.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(candidateDirectories.get(i));
        }
        sb.append(". Override with -D").append(configuredLibProperty).append("=/abs/path/")
          .append(mappedLibName).append(" or -D").append(configuredDirProperty)
          .append("=/abs/path/to/native/dir");
        return sb.toString();
    }

    private static Path trimmedPath(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        if (t.isEmpty()) return null;
        return Paths.get(t);
    }
}
