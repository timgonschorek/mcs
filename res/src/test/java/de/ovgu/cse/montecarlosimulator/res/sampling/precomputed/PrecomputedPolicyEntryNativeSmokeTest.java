package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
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

class PrecomputedPolicyEntryNativeSmokeTest {
    private static final String ENABLE_PROPERTY = "mcs.native.tests";

    @TempDir
    Path tempDir;

    @Test
    void generatedSimulatorUsesExplicitPrecomputedPolicyEntry() throws Exception {
        assumeTrue(Boolean.getBoolean(ENABLE_PROPERTY),
                "Set -D" + ENABLE_PROPERTY + "=true to enable native precomputed policy-entry smoke tests.");

        Path samlFile = stageResource("saml/coin_single_step.saml");
        List<BigDecimal> originalProbabilities = probs("0.3", "0.7");

        PrecomputedSamplingPolicy.Builder policyBuilder = PrecomputedSamplingPolicy.builder(originalProbabilities);
        for (int remaining = 1; remaining <= 5; remaining++) {
            policyBuilder.put(0, remaining, probs("0.9", "0.1"));
        }

        List<List<List<SimulationResult>>> results = new MCS().simulatePrecomputed(
                samlFile.toString(),
                originalProbabilities,
                policyBuilder.build(),
                5,
                Collections.singletonList(1_000),
                CILevel.five,
                1,
                1,
                new Timer(),
                false);

        SimulationResult leaf = firstLeaf(results);
        assertNotNull(leaf, "precomputed run did not return a SimulationResult");
        assertTrue(leaf.getHits() > 950,
                "explicit q=(0.9,0.1) policy should make the coin hazard almost certain; hits=" + leaf.getHits());
    }

    private Path stageResource(String classpathResource) throws Exception {
        Path samlFile = tempDir.resolve("model.saml");
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(classpathResource)) {
            assertNotNull(in, "test resource not found on classpath: " + classpathResource);
            Files.copy(in, samlFile);
        }
        return samlFile;
    }

    private static SimulationResult firstLeaf(List<List<List<SimulationResult>>> nested) {
        if (nested == null) {
            return null;
        }
        for (List<List<SimulationResult>> middle : nested) {
            if (middle == null) {
                continue;
            }
            for (List<SimulationResult> inner : middle) {
                if (inner == null) {
                    continue;
                }
                for (SimulationResult result : inner) {
                    if (result != null) {
                        return result;
                    }
                }
            }
        }
        return null;
    }

    private static List<BigDecimal> probs(String... values) {
        BigDecimal[] probabilities = new BigDecimal[values.length];
        for (int i = 0; i < values.length; i++) {
            probabilities[i] = new BigDecimal(values[i]);
        }
        return Arrays.asList(probabilities);
    }
}
