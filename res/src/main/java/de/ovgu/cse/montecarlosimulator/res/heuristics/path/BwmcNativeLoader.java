package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import de.ovgu.cse.montecarlosimulator.utils.NativeLibraryLoader;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;

/**
 * Thin wrapper around {@link NativeLibraryLoader} for the bwmclib native library.
 *
 * <p>Existing test entry points ({@link #buildCandidateDirectories}, {@link #findLoadCandidate},
 * {@link #getConfiguredNativeDir}, ...) are preserved as static helpers that delegate to a
 * pre-configured loader instance so existing tests keep working.
 */
final class BwmcNativeLoader {
    static final String LIB_NAME = "bwmclib";
    static final String CONFIGURED_DIR_PROPERTY = "bwmc.native.dir";
    static final String CONFIGURED_LIB_PROPERTY = "bwmc.native.lib";

    private static final String NATIVE_DIR_NAME = "bwmc-native";

    private static final NativeLibraryLoader LOADER = new NativeLibraryLoader(
            LIB_NAME,
            CONFIGURED_DIR_PROPERTY,
            CONFIGURED_LIB_PROPERTY,
            Collections.singletonList(NATIVE_DIR_NAME),
            Arrays.asList(
                    Paths.get("/tmp").resolve(NATIVE_DIR_NAME),
                    Paths.get("/opt/mcs").resolve(NATIVE_DIR_NAME),
                    Paths.get("/opt/mcs/native").resolve(NATIVE_DIR_NAME)
            )
    );

    private BwmcNativeLoader() {
    }

    static void load() {
        LOADER.load();
    }

    // -------- compatibility shims kept for the existing test suite --------

    static Path getConfiguredNativeDir(String configuredDir) {
        if (configuredDir == null || configuredDir.trim().isEmpty()) return null;
        return Paths.get(configuredDir.trim());
    }

    static Path getConfiguredNativeLib(String configuredLib) {
        if (configuredLib == null || configuredLib.trim().isEmpty()) return null;
        return Paths.get(configuredLib.trim());
    }

    static java.util.List<Path> buildCandidateDirectories(Path userDir, Path configuredDir) {
        return LOADER.buildCandidateDirectories(userDir, configuredDir);
    }

    static Path findLoadCandidate(String mappedLibName, Path directory) {
        return NativeLibraryLoader.findLoadCandidate(mappedLibName, directory);
    }

    static Path tryLoadFromDirectory(String mappedLibName, Path directory) {
        return NativeLibraryLoader.tryLoadFromDirectory(mappedLibName, directory);
    }

    static String getExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return idx >= 0 ? fileName.substring(idx) : "";
    }

    static String buildFailureMessage(String mappedLibName, java.util.List<Path> candidateDirectories) {
        StringBuilder sb = new StringBuilder();
        sb.append("Unable to load native library '").append(mappedLibName)
          .append("'. Tried java.library.path and directories: ");
        for (int i = 0; i < candidateDirectories.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(candidateDirectories.get(i));
        }
        sb.append(". You can override lookup using -D").append(CONFIGURED_LIB_PROPERTY)
          .append("=/abs/path/").append(mappedLibName).append(" or -D").append(CONFIGURED_DIR_PROPERTY)
          .append("=/abs/path/to/native/dir");
        return sb.toString();
    }
}
