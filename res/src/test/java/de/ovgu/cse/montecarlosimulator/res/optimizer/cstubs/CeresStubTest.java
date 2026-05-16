package de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CeresStubTest {

    @TempDir
    Path tempDir;

    @Test
    void getConfiguredNativeDirReturnsNullForBlankValues() {
        assertNull(CeresStub.getConfiguredNativeDir(null));
        assertNull(CeresStub.getConfiguredNativeDir(""));
        assertNull(CeresStub.getConfiguredNativeDir("   "));
    }

    @Test
    void getConfiguredNativeDirReturnsPathForNonBlankValue() {
        Path configured = CeresStub.getConfiguredNativeDir(" /tmp/mcsopti-native ");
        assertNotNull(configured);
        assertEquals(Paths.get("/tmp/mcsopti-native"), configured);
    }

    @Test
    void getConfiguredNativeLibReturnsNullForBlankValues() {
        assertNull(CeresStub.getConfiguredNativeLib(null));
        assertNull(CeresStub.getConfiguredNativeLib(""));
        assertNull(CeresStub.getConfiguredNativeLib("   "));
    }

    @Test
    void getConfiguredNativeLibReturnsPathForNonBlankValue() {
        Path configured = CeresStub.getConfiguredNativeLib(" /tmp/mcsopti-native/libmcsopti.so ");
        assertNotNull(configured);
        assertEquals(Paths.get("/tmp/mcsopti-native/libmcsopti.so"), configured);
    }

    @Test
    void getConfiguredCeresOptionsTrimsOuterWhitespace() {
        assertEquals("", CeresStub.getConfiguredCeresOptions(null));
        assertEquals("--max_num_iterations=10", CeresStub.getConfiguredCeresOptions("  --max_num_iterations=10  "));
    }

    @Test
    void buildCandidateDirectoriesUsesConfiguredDirFirstAndNativeBeforeLegacy() {
        Path userDir = tempDir.resolve("userdir");
        Path configuredDir = tempDir.resolve("configured");
        List<Path> dirs = CeresStub.buildCandidateDirectories(userDir, configuredDir);

        assertEquals(configuredDir, dirs.get(0));
        assertEquals(userDir.resolve("target").resolve("mcsopti-native"), dirs.get(1));
        assertEquals(userDir.resolve("mcsopti-native"), dirs.get(2));
        assertTrue(dirs.indexOf(userDir.resolve("target").resolve("mcsopti-native"))
                < dirs.indexOf(userDir.resolve("target").resolve("mcsopti-lib")));
        assertTrue(dirs.contains(Paths.get("/tmp").resolve("mcsopti-native")));
        assertTrue(dirs.contains(Paths.get("/tmp").resolve("mcsopti-lib")));
    }

    @Test
    void findLoadCandidatePrefersExactMatch() throws IOException {
        String mapped = "libmcsopti.so";
        Path dir = Files.createDirectory(tempDir.resolve("native"));
        Path exact = Files.createFile(dir.resolve(mapped));
        Files.createFile(dir.resolve("libmcsopti.so.0.0.1"));

        Path found = CeresStub.findLoadCandidate(mapped, dir);

        assertEquals(exact, found);
    }

    @Test
    void findLoadCandidateFindsNestedVersionedLibrary() throws IOException {
        String mapped = "libmcsopti.so";
        Path dir = Files.createDirectory(tempDir.resolve("native-nested"));
        Path nestedDir = Files.createDirectories(dir.resolve("linux-x86_64").resolve("lib"));
        Path nestedVersioned = Files.createFile(nestedDir.resolve("libmcsopti.so.0.0.1"));

        Path found = CeresStub.findLoadCandidate(mapped, dir);

        assertEquals(nestedVersioned, found);
    }

    @Test
    void copyProbabilitiesRejectsEmptyInputBeforeNativeLoad() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> CeresStub.copyProbabilities(new double[0]));

        assertTrue(thrown.getMessage().contains("probabilities"));
    }

    @Test
    void copyPathsRejectsEmptyInputBeforeNativeLoad() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> CeresStub.copyPaths(Collections.emptyList(), 1));

        assertTrue(thrown.getMessage().contains("paths"));
    }

    @Test
    void copyPathsRejectsPathLengthMismatchBeforeNativeLoad() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> CeresStub.copyPaths(Collections.singletonList(new int[] {1, 0}), 1));

        assertTrue(thrown.getMessage().contains("must match probabilities length"));
    }

    @Test
    void copyDistributionMapRejectsLengthMismatchBeforeNativeLoad() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> CeresStub.copyDistributionMap(Collections.singletonList(0), 2));

        assertTrue(thrown.getMessage().contains("must match probabilities length"));
    }

    @Test
    void copyHelpersDefensivelyCopyInputs() {
        double[] probabilities = new double[] {0.25, 0.75};
        int[] path = new int[] {1, 0};
        List<Integer> distributionMap = Arrays.asList(0, 0);

        double[] copiedProbabilities = CeresStub.copyProbabilities(probabilities);
        int[][] copiedPaths = CeresStub.copyPaths(Collections.singletonList(path), probabilities.length);
        int[] copiedDistributionMap = CeresStub.copyDistributionMap(distributionMap, probabilities.length);

        probabilities[0] = 0.9;
        path[0] = 7;

        assertArrayEquals(new double[] {0.25, 0.75}, copiedProbabilities);
        assertArrayEquals(new int[] {1, 0}, copiedPaths[0]);
        assertArrayEquals(new int[] {0, 0}, copiedDistributionMap);
    }

    @Test
    void applyOptimizedProbabilitiesUsesDecimalValueOf() {
        BigDecimal[] pNew = new BigDecimal[2];

        CeresStub.applyOptimizedProbabilities(pNew, new double[] {0.1, 0.2});

        assertEquals(BigDecimal.valueOf(0.1), pNew[0]);
        assertEquals(BigDecimal.valueOf(0.2), pNew[1]);
    }

    @Test
    void applyOptimizedProbabilitiesRejectsLengthMismatch() {
        BigDecimal[] pNew = new BigDecimal[2];

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> CeresStub.applyOptimizedProbabilities(pNew, new double[] {0.1}));

        assertTrue(thrown.getMessage().contains("expected 2"));
    }

    @Test
    void applyOptimizedProbabilitiesRejectsNonFiniteValues() {
        BigDecimal[] pNew = new BigDecimal[1];

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> CeresStub.applyOptimizedProbabilities(pNew, new double[] {Double.NaN}));

        assertTrue(thrown.getMessage().contains("non-finite"));
    }
}
