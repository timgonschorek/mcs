package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BwmcNativeLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void getConfiguredNativeDirReturnsNullForBlankValues() {
        assertNull(BwmcNativeLoader.getConfiguredNativeDir(null));
        assertNull(BwmcNativeLoader.getConfiguredNativeDir(""));
        assertNull(BwmcNativeLoader.getConfiguredNativeDir("   "));
    }

    @Test
    void getConfiguredNativeDirReturnsPathForNonBlankValue() {
        Path configured = BwmcNativeLoader.getConfiguredNativeDir(" /tmp/bwmc-native ");
        assertNotNull(configured);
        assertEquals(Paths.get("/tmp/bwmc-native"), configured);
    }

    @Test
    void getConfiguredNativeLibReturnsNullForBlankValues() {
        assertNull(BwmcNativeLoader.getConfiguredNativeLib(null));
        assertNull(BwmcNativeLoader.getConfiguredNativeLib(""));
        assertNull(BwmcNativeLoader.getConfiguredNativeLib("   "));
    }

    @Test
    void getConfiguredNativeLibReturnsPathForNonBlankValue() {
        Path configured = BwmcNativeLoader.getConfiguredNativeLib(" /tmp/bwmc-native/libbwmclib.so ");
        assertNotNull(configured);
        assertEquals(Paths.get("/tmp/bwmc-native/libbwmclib.so"), configured);
    }

    @Test
    void buildCandidateDirectoriesUsesConfiguredDirFirst() {
        Path userDir = tempDir.resolve("userdir");
        Path configuredDir = tempDir.resolve("configured");
        List<Path> dirs = BwmcNativeLoader.buildCandidateDirectories(userDir, configuredDir);

        assertEquals(configuredDir, dirs.get(0));
        assertEquals(userDir.resolve("target").resolve("bwmc-native"), dirs.get(1));
        assertEquals(userDir.resolve("bwmc-native"), dirs.get(2));
        assertTrue(dirs.contains(Paths.get("/tmp/bwmc-native")));
    }

    @Test
    void buildCandidateDirectoriesOmitsConfiguredDirWhenMissing() {
        Path userDir = tempDir.resolve("userdir");
        List<Path> dirs = BwmcNativeLoader.buildCandidateDirectories(userDir, null);

        assertEquals(userDir.resolve("target").resolve("bwmc-native"), dirs.get(0));
        assertEquals(userDir.resolve("bwmc-native"), dirs.get(1));
        assertTrue(dirs.contains(Paths.get("/tmp/bwmc-native")));
    }

    @Test
    void getExtensionExtractsSuffix() {
        assertEquals(".so", BwmcNativeLoader.getExtension("libbwmclib.so"));
        assertEquals(".dll", BwmcNativeLoader.getExtension("bwmclib.dll"));
        assertEquals("", BwmcNativeLoader.getExtension("libbwmclib"));
    }

    @Test
    void findLoadCandidatePrefersExactMatch() throws IOException {
        String mapped = "libbwmclib.so";
        Path dir = Files.createDirectory(tempDir.resolve("native"));
        Path exact = Files.createFile(dir.resolve(mapped));
        Files.createFile(dir.resolve("libbwmclib.so.0.5.0"));

        Path found = BwmcNativeLoader.findLoadCandidate(mapped, dir);

        assertEquals(exact, found);
    }

    @Test
    void findLoadCandidateFallsBackToVersionedLibrary() throws IOException {
        String mapped = "libbwmclib.so";
        Path dir = Files.createDirectory(tempDir.resolve("native-versioned"));
        Files.createFile(dir.resolve("libbwmclib.so.0.5.0"));
        Path versioned = Files.createFile(dir.resolve("libbwmclib.so.1.0.0"));

        Path found = BwmcNativeLoader.findLoadCandidate(mapped, dir);

        assertEquals(versioned, found);
    }

    @Test
    void findLoadCandidateFindsNestedVersionedLibrary() throws IOException {
        String mapped = "libbwmclib.so";
        Path dir = Files.createDirectory(tempDir.resolve("native-nested"));
        Path nestedDir = Files.createDirectories(dir.resolve("linux-x86_64").resolve("lib"));
        Files.createFile(nestedDir.resolve("libbwmclib.so.0.5.0"));
        Path nestedVersioned = Files.createFile(nestedDir.resolve("libbwmclib.so.1.0.0"));

        Path found = BwmcNativeLoader.findLoadCandidate(mapped, dir);

        assertEquals(nestedVersioned, found);
    }

    @Test
    void buildFailureMessageContainsMappedNameAndAllDirectories() {
        List<Path> dirs = List.of(
                Paths.get("/x/target/bwmc-native"),
                Paths.get("/x/bwmc-native"),
                Paths.get("/tmp/bwmc-native")
        );

        String msg = BwmcNativeLoader.buildFailureMessage("libbwmclib.so", dirs);

        assertTrue(msg.contains("libbwmclib.so"));
        assertTrue(msg.contains(dirs.get(0).toString()));
        assertTrue(msg.contains(dirs.get(1).toString()));
        assertTrue(msg.contains(dirs.get(2).toString()));
    }
}
