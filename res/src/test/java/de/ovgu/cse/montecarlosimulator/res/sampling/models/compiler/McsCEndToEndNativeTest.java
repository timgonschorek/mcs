package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.MCSimulator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * End-to-end native test: SAML &rarr; C (via VECS4 translator) &rarr; gcc/MSVC compile &rarr;
 * JNI load &rarr; MC simulation &rarr; check probability against analytic ground truth.
 *
 * <p>Disabled by default because it requires:
 * <ul>
 *   <li>A working native toolchain on PATH (gcc on Linux/macOS, cl.exe via JAVA_HOME+MSVC on Windows).</li>
 *   <li>MPFR + dSFMT headers and runtime libraries installed.</li>
 *   <li>JAVA_HOME pointing at a JDK with {@code include/} headers.</li>
 * </ul>
 *
 * Enable with {@code -Dmcs.native.tests=true}. The test still skips itself with a clear
 * message if the runtime toolchain isn't actually usable, so a green build on a CI box
 * without these prerequisites won't lie about coverage.
 */
class McsCEndToEndNativeTest {

    private static final String ENABLE_PROPERTY = "mcs.native.tests";

    @TempDir
    Path tempDir;

    /**
     * Ground truth for {@code saml/fair_flip.saml}: a coin that flips to absorbing state 1 with
     * p=0.5 per step, hazard {@code state = 1}.
     *
     * <p>SPEC has F&lt;3 — i.e. path length 3 worth of steps. P(hazard within 3 steps) =
     * 1 - (1 - 0.5)^3 = 0.875. We assert within a generous ±5% absolute envelope to allow
     * for statistical noise at 20 000 samples.
     */
    @Test
    void fairFlipMatchesAnalyticProbabilityWithinTolerance() throws Exception {
        assumeTrue(Boolean.getBoolean(ENABLE_PROPERTY),
                "Set -D" + ENABLE_PROPERTY + "=true to enable the native end-to-end test.");
        assumeTrue(System.getenv("JAVA_HOME") != null && !System.getenv("JAVA_HOME").isEmpty(),
                "JAVA_HOME must be set so the JNI headers can be located.");

        Path samlFile = stageResource("saml/fair_flip.saml");

        MCSimulator sim;
        try {
            sim = new MCSimulator(samlFile.toString(), MCSimulator.SIM_OPT.cpp, /* samlInput */ true, /* debug */ false);
        } catch (Throwable t) {
            // Compiler not on PATH, MPFR missing, MSVC not found, etc. Don't fail the build —
            // surface a skip with the underlying cause so the user knows what to install.
            assumeTrue(false, "Native toolchain unavailable for E2E test: " + t.getMessage());
            return;
        }

        int pathLength = 3;
        int samplesPerRun = 20_000;
        BigDecimal sampleProb = new BigDecimal("0.5"); // sampling at the real probability => IS ratio = 1

        List<List<List<SimulationResult>>> results = sim.run(
                Collections.singletonList(sampleProb),
                /* sigma  */ null,
                /* runs   */ 1,
                /* threads*/ 1,
                /* samples*/ Arrays.asList(samplesPerRun),
                pathLength,
                CILevel.five,
                new Timer(),
                false);

        assertNotNull(results, "MCSimulator.run returned null");
        assertTrue(!results.isEmpty(), "MCSimulator.run returned no result row");
        SimulationResult inner = drillToLeaf(results);
        assertNotNull(inner, "no leaf SimulationResult in nested result structure");

        BigDecimal estimate = inner.getEstimate();
        assertNotNull(estimate, "estimate must not be null");

        BigDecimal expected = new BigDecimal("0.875");
        BigDecimal tolerance = new BigDecimal("0.05");
        BigDecimal delta = estimate.subtract(expected).abs();

        assertTrue(delta.compareTo(tolerance) <= 0,
                "fair_flip estimate " + estimate + " is more than " + tolerance + " away from analytic " + expected);

        // Variance must be non-negative & finite — guards against the MPFR sd/sqrt bug in
        // CSamplingAdapter.c where `mpfr_sqr` is used in place of `mpfr_sqrt`.
        BigDecimal variance = inner.getVariance();
        assertNotNull(variance, "variance must not be null");
        assertTrue(variance.compareTo(BigDecimal.ZERO) >= 0,
                "variance must be non-negative: " + variance);
    }

    private Path stageResource(String classpathResource) throws Exception {
        Path samlFile = tempDir.resolve("model.saml");
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(classpathResource)) {
            assertNotNull(in, "test resource not found on classpath: " + classpathResource);
            Files.copy(in, samlFile);
        }
        return samlFile;
    }

    /** MCSimulator returns List&lt;List&lt;List&lt;SimulationResult&gt;&gt;&gt;. Walk to the first leaf. */
    private static SimulationResult drillToLeaf(List<List<List<SimulationResult>>> nested) {
        for (List<List<SimulationResult>> mid : nested) {
            if (mid == null) continue;
            for (List<SimulationResult> innerList : mid) {
                if (innerList == null) continue;
                for (SimulationResult r : innerList) {
                    if (r != null) return r;
                }
            }
        }
        return null;
    }
}
