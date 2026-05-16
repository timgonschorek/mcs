package de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class CeresStubNativeSmokeTest {

    @Test
    void optimizesProbabilitiesWhenNativeTestsAreEnabled() {
        assumeTrue(Boolean.getBoolean("native.tests"),
                "Set -Dnative.tests=true to enable native smoke tests.");

        Path nativeDir = locateNativeDir();
        assumeTrue(nativeDir != null, "No unpacked mcsopti-native directory with libmcsopti found for smoke test.");

        String previousNativeDir = System.getProperty(CeresStub.CONFIGURED_DIR_PROPERTY);
        System.setProperty(CeresStub.CONFIGURED_DIR_PROPERTY, nativeDir.toString());
        try {
            double[] probabilities = new double[] {0.5, 0.5};
            List<int[]> paths = Arrays.asList(
                    new int[] {1, 0},
                    new int[] {0, 1}
            );
            List<Integer> distributionMap = Arrays.asList(0, 0);
            BigDecimal[] optimized = new BigDecimal[probabilities.length];

            CeresStub stub = new CeresStub(probabilities, paths, distributionMap, new BigDecimal("1e-12"));
            stub.optimize(optimized, -1);

            for (BigDecimal probability : optimized) {
                assertNotNull(probability);
                assertTrue(probability.compareTo(BigDecimal.ZERO) >= 0,
                        "optimized probability must be non-negative: " + probability);
                assertTrue(probability.compareTo(BigDecimal.ONE) <= 0,
                        "optimized probability must not exceed one: " + probability);
            }
        } finally {
            restoreProperty(CeresStub.CONFIGURED_DIR_PROPERTY, previousNativeDir);
        }
    }

    private static Path locateNativeDir() {
        Path[] candidates = new Path[] {
                Paths.get("target", "mcsopti-native"),
                Paths.get("res", "target", "mcsopti-native"),
                Paths.get("mcscmd", "target", "mcsopti-native")
        };
        String mappedLibName = System.mapLibraryName(CeresStub.LIB_NAME);
        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate) && CeresStub.findLoadCandidate(mappedLibName, candidate) != null) {
                return candidate.toAbsolutePath();
            }
        }
        return null;
    }

    private static void restoreProperty(String propertyName, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(propertyName);
        } else {
            System.setProperty(propertyName, previousValue);
        }
    }
}
