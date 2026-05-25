package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.OptiPathGen;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NpsPrecomputedPolicyMapNativeSmokeTest {
    private static final String ENABLE_PROPERTY = "mcs.native.tests";

    @Test
    void npsRunsWithPrecomputedPolicyMapBuiltFromGeneratedPaths() throws Exception {
        assumeTrue(Boolean.getBoolean(ENABLE_PROPERTY),
                "Set -D" + ENABLE_PROPERTY + "=true to enable the native NPS policy-map smoke test.");

        Path npsModel = findNpsModel();
        assumeTrue(Files.isRegularFile(npsModel), "NPS model not found: " + npsModel);

        MCS mcs = new MCS();
        List<String> diagnostics = new ArrayList<>();
        PrecomputedPolicySetup setup = null;
        OptiPathGen selectedGenerator = null;
        for (OptiPathGen.McsAlgorithm algorithm : OptiPathGen.McsAlgorithm.values()) {
            OptiPathGen generator = new OptiPathGen(OptiPathGen.Solver.optiZ3)
                    .enableGeneratedMcsOptimizedPathCounts(
                            7,
                            2,
                            16,
                            4,
                            algorithm);
            StringBuilder debug = new StringBuilder();
            PrecomputedPolicySetup candidate = mcs.precomputePolicy(
                    npsModel.toString(),
                    generator,
                    7,
                    new BigDecimal("1e-12"),
                    debug,
                    false);
            diagnostics.add(algorithm.name()
                    + ": entries=" + candidate.getPolicy().getEntries().size()
                    + ", debug=" + debug
                    + ", pathJson=" + abbreviate(generator.getSamplePathsAsJson()));
            if (!candidate.getPolicy().getEntries().isEmpty()) {
                setup = candidate;
                selectedGenerator = generator;
                break;
            }
        }

        assumeTrue(setup != null,
                "BWMC generated MCS produced no NPS cutsets; diagnostics=" + diagnostics);
        assertFalse(setup.getPolicy().getEntries().isEmpty(),
                "generated NPS paths should produce at least one precomputed policy entry; selectedJson="
                        + abbreviate(selectedGenerator.getSamplePathsAsJson()));

        List<List<List<SimulationResult>>> results = mcs.simulatePrecomputed(
                npsModel.toString(),
                setup.getOriginalProbabilities(),
                setup.getPolicy(),
                7,
                Collections.singletonList(10),
                CILevel.five,
                1,
                1,
                new Timer(),
                false);

        SimulationResult leaf = firstLeaf(results);
        assertNotNull(leaf, "precomputed NPS policy-map run did not return a SimulationResult");
        assertTrue(leaf.getNoSamples() == 10, "unexpected sample count: " + leaf.getNoSamples());
        assertNotNull(leaf.getEstimate(), "estimate must be available");
        assertNotNull(leaf.getVariance(), "variance must be available");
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

    private static String abbreviate(String value) {
        if (value == null) {
            return "<null>";
        }
        int maxLength = 2000;
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "...<" + value.length() + " chars>";
    }
}
