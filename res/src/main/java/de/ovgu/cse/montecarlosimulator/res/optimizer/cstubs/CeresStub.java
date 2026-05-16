package de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs;

import de.ovgu.cse.montecarlosimulator.res.optimizer.IOptimizer;
import de.ovgu.cse.montecarlosimulator.utils.NativeLibraryLoader;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public class CeresStub implements IOptimizer {
    static final String LIB_NAME = "mcsopti";
    static final String CONFIGURED_DIR_PROPERTY = "mcsopti.native.dir";
    static final String CONFIGURED_LIB_PROPERTY = "mcsopti.native.lib";
    static final String CERES_OPTIONS_PROPERTY = "mcsopti.ceres.options";
    private static final String NATIVE_DIR_NAME = "mcsopti-native";
    private static final String LEGACY_DIR_NAME = "mcsopti-lib";
    private static volatile boolean nativeLibraryLoaded;

    private final int[][] m_paths;
    private final int[] m_dist;
    private final String ceresOptions;
    double[] probs;
    List<int[]> witnessPaths;
    List<Integer> p_distMap;
    BigDecimal minBorder;

    private native double[] get_optimized_probs(int[][] paths_, double[] probs_, String ceresOptions_, String min_border_,
                                                int[] dist_);

    public CeresStub(double[] _pp, List<int[]> _paths, List<Integer> _p_distMap, BigDecimal _minBorder) {
        this(_pp, _paths, _p_distMap, _minBorder, getConfiguredCeresOptions(System.getProperty(CERES_OPTIONS_PROPERTY)));
    }

    public CeresStub(double[] _pp, List<int[]> _paths, List<Integer> _p_distMap, BigDecimal _minBorder, String _ceresOptions) {
        this.probs = copyProbabilities(_pp);
        this.m_paths = copyPaths(_paths, probs.length);
        this.m_dist = copyDistributionMap(_p_distMap, probs.length);
        this.witnessPaths = copyWitnessPaths(m_paths);
        this.p_distMap = new ArrayList<>(_p_distMap);
        this.minBorder = Objects.requireNonNull(_minBorder, "minBorder must not be null");
        this.ceresOptions = getConfiguredCeresOptions(_ceresOptions);

        loadNativeLibrary();
    }

    static double[] copyProbabilities(double[] probabilities) {
        Objects.requireNonNull(probabilities, "probabilities must not be null");
        if (probabilities.length == 0) {
            throw new IllegalArgumentException("probabilities must not be empty");
        }

        double[] copy = probabilities.clone();
        for (int i = 0; i < copy.length; i++) {
            if (Double.isNaN(copy[i]) || Double.isInfinite(copy[i])) {
                throw new IllegalArgumentException("probabilities[" + i + "] must be finite: " + copy[i]);
            }
        }
        return copy;
    }

    static int[][] copyPaths(List<int[]> paths, int probabilityCount) {
        Objects.requireNonNull(paths, "paths must not be null");
        if (paths.isEmpty()) {
            throw new IllegalArgumentException("paths must not be empty");
        }

        int[][] copy = new int[paths.size()][];
        for (int i = 0; i < paths.size(); i++) {
            int[] path = paths.get(i);
            if (path == null) {
                throw new IllegalArgumentException("paths[" + i + "] must not be null");
            }
            if (path.length != probabilityCount) {
                throw new IllegalArgumentException(
                        "paths[" + i + "] length " + path.length + " must match probabilities length " + probabilityCount);
            }
            copy[i] = path.clone();
        }
        return copy;
    }

    static int[] copyDistributionMap(List<Integer> distributionMap, int probabilityCount) {
        Objects.requireNonNull(distributionMap, "distributionMap must not be null");
        if (distributionMap.size() != probabilityCount) {
            throw new IllegalArgumentException(
                    "distributionMap length " + distributionMap.size() + " must match probabilities length " + probabilityCount);
        }

        int[] copy = new int[distributionMap.size()];
        for (int i = 0; i < distributionMap.size(); i++) {
            Integer value = distributionMap.get(i);
            if (value == null) {
                throw new IllegalArgumentException("distributionMap[" + i + "] must not be null");
            }
            copy[i] = value;
        }
        return copy;
    }

    private static List<int[]> copyWitnessPaths(int[][] paths) {
        List<int[]> copy = new ArrayList<>(paths.length);
        for (int[] path : paths) {
            copy.add(path.clone());
        }
        return copy;
    }

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        Objects.requireNonNull(_pNew, "pNew must not be null");
        if (_pNew.length != probs.length) {
            throw new IllegalArgumentException("pNew length " + _pNew.length + " must match probabilities length " + probs.length);
        }

        double[] retVal = get_optimized_probs(m_paths, probs, ceresOptions, minBorder.toEngineeringString(), m_dist);
        applyOptimizedProbabilities(_pNew, retVal);

        return BigDecimal.ZERO;
    }

    static void applyOptimizedProbabilities(BigDecimal[] pNew, double[] optimizedProbabilities) {
        Objects.requireNonNull(pNew, "pNew must not be null");
        if (optimizedProbabilities == null) {
            throw new IllegalStateException("Native optimizer returned null probabilities");
        }
        if (optimizedProbabilities.length != pNew.length) {
            throw new IllegalStateException(
                    "Native optimizer returned " + optimizedProbabilities.length + " probabilities, expected " + pNew.length);
        }

        for (int i = 0; i < pNew.length; i++) {
            double value = optimizedProbabilities[i];
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalStateException("Native optimizer returned non-finite probability at index " + i + ": " + value);
            }
            pNew[i] = BigDecimal.valueOf(value);
        }
    }

    private static final NativeLibraryLoader LOADER = new NativeLibraryLoader(
            LIB_NAME,
            CONFIGURED_DIR_PROPERTY,
            CONFIGURED_LIB_PROPERTY,
            Arrays.asList(NATIVE_DIR_NAME, LEGACY_DIR_NAME),
            Arrays.asList(
                    Paths.get("/opt/mcs/native/mcsopti-current"),
                    Paths.get("/opt/mcs/native").resolve(NATIVE_DIR_NAME),
                    Paths.get("/opt/mcs/native/mcsopti-lib"),
                    Paths.get("/app"),
                    Paths.get("/tmp").resolve(NATIVE_DIR_NAME),
                    Paths.get("/tmp").resolve(LEGACY_DIR_NAME)
            )
    );

    public static synchronized void loadNativeLibrary() {
        if (nativeLibraryLoaded) return;
        LOADER.load();
        nativeLibraryLoaded = true;
    }

    static Path getConfiguredNativeLib(String configuredLib) {
        if (configuredLib == null || configuredLib.trim().isEmpty()) {
            return null;
        }
        return Paths.get(configuredLib.trim());
    }

    static Path getConfiguredNativeDir(String configuredDir) {
        if (configuredDir == null || configuredDir.trim().isEmpty()) {
            return null;
        }
        return Paths.get(configuredDir.trim());
    }

    static String getConfiguredCeresOptions(String configuredOptions) {
        if (configuredOptions == null) {
            return "";
        }
        return configuredOptions.trim();
    }

    static List<Path> buildCandidateDirectories(Path userDir, Path configuredDir) {
        Set<Path> dirs = new LinkedHashSet<>();
        if (configuredDir != null) {
            dirs.add(configuredDir);
        }

        addBuildCandidateDirectories(dirs, userDir, NATIVE_DIR_NAME);
        addBuildCandidateDirectories(dirs, userDir, LEGACY_DIR_NAME);
        dirs.add(userDir);
        Path parent = userDir.getParent();
        if (parent != null) {
            addBuildCandidateDirectories(dirs, parent, NATIVE_DIR_NAME);
            addBuildCandidateDirectories(dirs, parent, LEGACY_DIR_NAME);
        }
        dirs.add(Paths.get("/opt/mcs/native/mcsopti-current"));
        dirs.add(Paths.get("/opt/mcs/native").resolve(NATIVE_DIR_NAME));
        dirs.add(Paths.get("/opt/mcs/native/mcsopti-lib"));
        dirs.add(Paths.get("/app"));
        dirs.add(Paths.get("/tmp").resolve(NATIVE_DIR_NAME));
        dirs.add(Paths.get("/tmp").resolve(LEGACY_DIR_NAME));
        return new ArrayList<>(dirs);
    }

    private static void addBuildCandidateDirectories(Set<Path> dirs, Path baseDir, String nativeDirectory) {
        dirs.add(baseDir.resolve("target").resolve(nativeDirectory));
        dirs.add(baseDir.resolve(nativeDirectory));
        dirs.add(baseDir.resolve("res").resolve("target").resolve(nativeDirectory));
        dirs.add(baseDir.resolve("mcscmd").resolve("target").resolve(nativeDirectory));
    }

    static Path tryLoadFromDirectory(String mappedLibName, Path directory) {
        Path loadCandidate = findLoadCandidate(mappedLibName, directory);
        if (loadCandidate == null) {
            return null;
        }
        System.load(loadCandidate.toAbsolutePath().toString());
        return loadCandidate;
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
}
