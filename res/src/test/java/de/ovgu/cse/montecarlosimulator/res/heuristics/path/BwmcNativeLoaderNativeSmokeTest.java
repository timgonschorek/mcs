package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class BwmcNativeLoaderNativeSmokeTest {

    @Test
    void loadsNativeLibraryWhenNativeTestsAreEnabled() {
        assumeTrue(Boolean.getBoolean("native.tests"),
                "Set -Dnative.tests=true to enable native smoke tests.");

        Path nativeDir = locateNativeDir();
        assumeTrue(nativeDir != null, "No unpacked bwmc-native directory found for smoke test.");

        String previous = System.getProperty(BwmcNativeLoader.CONFIGURED_DIR_PROPERTY);
        System.setProperty(BwmcNativeLoader.CONFIGURED_DIR_PROPERTY, nativeDir.toString());
        try {
            assertDoesNotThrow(BwmcNativeLoader::load);
        } finally {
            if (previous == null) {
                System.clearProperty(BwmcNativeLoader.CONFIGURED_DIR_PROPERTY);
            } else {
                System.setProperty(BwmcNativeLoader.CONFIGURED_DIR_PROPERTY, previous);
            }
        }
    }

    private static Path locateNativeDir() {
        Path[] candidates = new Path[] {
                Paths.get("target", "bwmc-native"),
                Paths.get("res", "target", "bwmc-native")
        };
        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate)) {
                return candidate.toAbsolutePath();
            }
        }
        return null;
    }
}
