package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

final class BwmcNativeLoader {
    static final String LIB_NAME = "bwmclib";
    static final String CONFIGURED_DIR_PROPERTY = "bwmc.native.dir";
    static final String CONFIGURED_LIB_PROPERTY = "bwmc.native.lib";

    private BwmcNativeLoader() {
    }

    static void load() {
        Path configuredLibPath = getConfiguredNativeLib(System.getProperty(CONFIGURED_LIB_PROPERTY));
        if (configuredLibPath != null && Files.isRegularFile(configuredLibPath)) {
            System.load(configuredLibPath.toAbsolutePath().toString());
            return;
        }

        try {
            System.loadLibrary(LIB_NAME);
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // fallback to explicit directories
        }

        String mappedLibName = System.mapLibraryName(LIB_NAME);
        Path userDir = Paths.get(System.getProperty("user.dir"));
        List<Path> candidateDirectories = buildCandidateDirectories(
                userDir,
                getConfiguredNativeDir(System.getProperty(CONFIGURED_DIR_PROPERTY))
        );

        for (Path directory : candidateDirectories) {
            Path loadedFrom = tryLoadFromDirectory(mappedLibName, directory);
            if (loadedFrom != null) {
                return;
            }
        }

        throw new UnsatisfiedLinkError(buildFailureMessage(mappedLibName, candidateDirectories));
    }

    static Path getConfiguredNativeDir(String configuredDir) {
        if (configuredDir == null || configuredDir.trim().isEmpty()) {
            return null;
        }
        return Paths.get(configuredDir.trim());
    }

    static List<Path> buildCandidateDirectories(Path userDir, Path configuredDir) {
        Set<Path> dirs = new LinkedHashSet<>();
        if (configuredDir != null) {
            dirs.add(configuredDir);
        }

        dirs.add(userDir.resolve("target").resolve("bwmc-native"));
        dirs.add(userDir.resolve("bwmc-native"));
        dirs.add(userDir.resolve("res").resolve("target").resolve("bwmc-native"));
        dirs.add(userDir.resolve("mcscmd").resolve("target").resolve("bwmc-native"));
        Path parent = userDir.getParent();
        if (parent != null) {
            dirs.add(parent.resolve("target").resolve("bwmc-native"));
            dirs.add(parent.resolve("res").resolve("target").resolve("bwmc-native"));
            dirs.add(parent.resolve("mcscmd").resolve("target").resolve("bwmc-native"));
        }
        dirs.add(Paths.get("/tmp/bwmc-native"));
        return new ArrayList<>(dirs);
    }

    static String buildFailureMessage(String mappedLibName, List<Path> candidateDirectories) {
        StringBuilder sb = new StringBuilder();
        sb.append("Unable to load native library '")
          .append(mappedLibName)
          .append("'. Tried java.library.path and directories: ");
        for (int i = 0; i < candidateDirectories.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(candidateDirectories.get(i));
        }
        sb.append(". You can override lookup using -D")
          .append(CONFIGURED_LIB_PROPERTY)
          .append("=/abs/path/")
          .append(mappedLibName)
          .append(" or -D")
          .append(CONFIGURED_DIR_PROPERTY)
          .append("=/abs/path/to/native/dir");
        return sb.toString();
    }

    static Path findLoadCandidate(String mappedLibName, Path directory) {
        if (directory == null || !Files.isDirectory(directory)) {
            return null;
        }

        Path exactMatch = directory.resolve(mappedLibName);
        if (Files.isRegularFile(exactMatch)) {
            return exactMatch;
        }

        Path recursiveCandidate = findRecursiveLoadCandidate(mappedLibName, directory);
        if (recursiveCandidate != null) {
            return recursiveCandidate;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, mappedLibName + "*")) {
            for (Path candidate : stream) {
                if (Files.isRegularFile(candidate)) {
                    return candidate;
                }
            }
        } catch (IOException ignored) {
        }

        return null;
    }

    static Path getConfiguredNativeLib(String configuredLib) {
        if (configuredLib == null || configuredLib.trim().isEmpty()) {
            return null;
        }
        return Paths.get(configuredLib.trim());
    }

    private static Path findRecursiveLoadCandidate(String mappedLibName, Path rootDir) {
        try (Stream<Path> stream = Files.walk(rootDir, 6)) {
            String mappedPrefix = mappedLibName + ".";
            return stream
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparingInt((Path p) -> p.getNameCount()))
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.equals(mappedLibName) || fileName.startsWith(mappedPrefix);
                    })
                    .findFirst()
                    .orElse(null);
        } catch (IOException ignored) {
            return null;
        }
    }

    static Path tryLoadFromDirectory(String mappedLibName, Path directory) {
        Path loadCandidate = findLoadCandidate(mappedLibName, directory);
        if (loadCandidate == null) {
            return null;
        }
        System.load(loadCandidate.toAbsolutePath().toString());
        return loadCandidate;
    }

    static String getExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return idx >= 0 ? fileName.substring(idx) : "";
    }
}
