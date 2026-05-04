package de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs;

import de.ovgu.cse.montecarlosimulator.res.optimizer.IOptimizer;

import java.io.IOException;
import java.math.BigDecimal;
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

public class CeresStub implements IOptimizer {
    static final String LIB_NAME = "mcsopti";
    static final String CONFIGURED_DIR_PROPERTY = "mcsopti.native.dir";
    static final String CONFIGURED_LIB_PROPERTY = "mcsopti.native.lib";

    private int[][] m_paths;
    private int[] m_dist;
    double[] probs;
    List<int[]> witnessPaths;
    List<Integer> p_distMap;
    BigDecimal minBorder;

    static {
        loadNativeLibrary();
    }

    private native double[] get_optimized_probs(int[][] paths_, double[] probs_, String ceresOptions_, String min_border_,
                                                int[] dist_);

    public CeresStub(double[] _pp, List<int[]> _paths, List<Integer> _p_distMap, BigDecimal _minBorder) {

        this.probs = _pp;
        this.witnessPaths = _paths;
        this.p_distMap = _p_distMap;


        m_paths = new int[_paths.size()][_paths.get(0).length];
        for(int i=0; i < _paths.size(); i++){
            for(int j=0; j < _paths.get(0).length; j++){
                m_paths[i][j] = _paths.get(i)[j];
            }
        }

        m_dist = new int[_p_distMap.size()];
        int idx = 0;
        for(int val : _p_distMap){
            m_dist[idx++] = val;
        }
        minBorder = _minBorder;
    }

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {

        double[] retVal = get_optimized_probs(m_paths, probs,  "", minBorder.toEngineeringString(), m_dist);

        for (int i=0; i < _pNew.length; i++){
            _pNew[i] = new BigDecimal(retVal[i]);
        }

        return BigDecimal.ZERO;
    }

    private static void loadNativeLibrary() {
        Path configuredLibPath = getConfiguredNativeLib(System.getProperty(CONFIGURED_LIB_PROPERTY));
        if (configuredLibPath != null && Files.isRegularFile(configuredLibPath)) {
            System.load(configuredLibPath.toAbsolutePath().toString());
            return;
        }

        try {
            System.loadLibrary(LIB_NAME);
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // fallback to explicit directories below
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

    static List<Path> buildCandidateDirectories(Path userDir, Path configuredDir) {
        Set<Path> dirs = new LinkedHashSet<>();
        if (configuredDir != null) {
            dirs.add(configuredDir);
        }

        dirs.add(userDir.resolve("target").resolve("mcsopti-lib"));
        dirs.add(userDir.resolve("mcsopti-lib"));
        dirs.add(userDir.resolve("res").resolve("target").resolve("mcsopti-lib"));
        dirs.add(userDir.resolve("mcscmd").resolve("target").resolve("mcsopti-lib"));
        dirs.add(userDir);
        Path parent = userDir.getParent();
        if (parent != null) {
            dirs.add(parent.resolve("target").resolve("mcsopti-lib"));
            dirs.add(parent.resolve("res").resolve("target").resolve("mcsopti-lib"));
            dirs.add(parent.resolve("mcscmd").resolve("target").resolve("mcsopti-lib"));
        }
        dirs.add(Paths.get("/opt/mcs/native/mcsopti-current"));
        dirs.add(Paths.get("/opt/mcs/native/mcsopti-lib"));
        dirs.add(Paths.get("/app"));
        dirs.add(Paths.get("/tmp/mcsopti-lib"));
        return new ArrayList<>(dirs);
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
