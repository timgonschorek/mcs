package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NpsPrecomputedNativeSmokeTest {
    private static final String ENABLE_PROPERTY = "mcs.native.tests";

    @Test
    void npsRunsThroughPrecomputedNativeSimulatorWithIdentityPolicy() throws Exception {
        assumeTrue(Boolean.getBoolean(ENABLE_PROPERTY),
                "Set -D" + ENABLE_PROPERTY + "=true to enable the native precomputed NPS smoke test.");

        Path npsModel = findNpsModel();
        assumeTrue(Files.isRegularFile(npsModel), "NPS model not found: " + npsModel);

        List<BigDecimal> originalProbabilities = originalProbabilities(npsModel);
        PrecomputedSamplingPolicy identityPolicy = PrecomputedSamplingPolicy.identity(originalProbabilities);

        List<List<List<SimulationResult>>> results = new MCS().simulatePrecomputed(
                npsModel.toString(),
                originalProbabilities,
                identityPolicy,
                7,
                Collections.singletonList(10),
                CILevel.five,
                1,
                1,
                new Timer(),
                false);

        SimulationResult leaf = firstLeaf(results);
        assertNotNull(leaf, "precomputed NPS run did not return a SimulationResult");
        assertEquals(10, leaf.getNoSamples(), "unexpected sample count");
        assertNotNull(leaf.getEstimate(), "estimate must be available");
        assertNotNull(leaf.getVariance(), "variance must be available");
        assertTrue(leaf.getHits() >= 0, "hit count must be non-negative");
    }

    private static List<BigDecimal> originalProbabilities(Path samlFile) throws Exception {
        SamlSystem active = SamlFileHelper.getSamlSystemFromFile(samlFile.toString());
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(active);
        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();
        return retriever.getProbabilities();
    }

    private static Path findNpsModel() {
        Path[] candidates = {
                Paths.get("mcscmd", "nps_3faults.saml"),
                Paths.get("..", "mcscmd", "nps_3faults.saml")
        };
        for (Path candidate : candidates) {
            Path absolute = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(absolute)) {
                return absolute;
            }
        }
        return candidates[0].toAbsolutePath().normalize();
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
}
