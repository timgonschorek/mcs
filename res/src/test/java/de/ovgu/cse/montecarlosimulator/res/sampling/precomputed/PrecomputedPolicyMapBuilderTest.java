package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrecomputedPolicyMapBuilderTest {

    @Test
    void buildsOnePolicyEntryPerAbstractResidualPathGroup() {
        PrecomputedPolicyMapBuilder builder = new PrecomputedPolicyMapBuilder(
                probs("0.3", "0.7"),
                Arrays.asList(1, 1),
                new BigDecimal("0.000001"),
                (original, residualPaths, correlations, minSamplingProbability) ->
                        residualPaths.size() == 2 ? probs("0.8", "0.2") : probs("0.6", "0.4"));

        PrecomputedSamplingPolicy policy = builder.buildFromResidualPaths(Arrays.asList(
                new PrecomputedPolicyMapBuilder.ResidualPath(new PrecomputedPolicyKey(0, 5), new int[]{1, 0}),
                new PrecomputedPolicyMapBuilder.ResidualPath(new PrecomputedPolicyKey(0, 5), new int[]{0, 1}),
                new PrecomputedPolicyMapBuilder.ResidualPath(new PrecomputedPolicyKey(1, 4), new int[]{2, 0})));

        assertEquals(probs("0.8", "0.2"), policy.getProbabilitiesOrDefault(new PrecomputedPolicyKey(0, 5)));
        assertEquals(probs("0.6", "0.4"), policy.getProbabilitiesOrDefault(new PrecomputedPolicyKey(1, 4)));
        assertEquals(probs("0.3", "0.7"), policy.getProbabilitiesOrDefault(new PrecomputedPolicyKey(3, 2)));
    }

    @Test
    void skipsEmptyResidualPathsAndKeepsIdentityPolicy() {
        PrecomputedPolicyMapBuilder builder = new PrecomputedPolicyMapBuilder(
                probs("0.3", "0.7"),
                Arrays.asList(1, 1),
                new BigDecimal("0.000001"),
                (original, residualPaths, correlations, minSamplingProbability) -> {
                    throw new AssertionError("optimizer must not be called for empty path groups");
                });

        PrecomputedSamplingPolicy policy = builder.buildFromResidualPaths(Arrays.asList(
                new PrecomputedPolicyMapBuilder.ResidualPath(new PrecomputedPolicyKey(0, 5), new int[]{0, 0})));

        assertTrue(policy.getEntries().isEmpty());
        assertEquals(probs("0.3", "0.7"), policy.getDefaultProbabilities());
    }

    @Test
    void infersFailureVariablesInStableOrderFromPathJson() throws Exception {
        String json = "{\"paths\":[{\"steps\":["
                + "{\"step\":0,\"valuations\":["
                + "{\"id\":\"z__fail__state\",\"val\":\"0\"},"
                + "{\"id\":\"a__fail__state\",\"val\":\"1\"},"
                + "{\"id\":\"plain_state\",\"val\":\"7\"}]},"
                + "{\"step\":1,\"valuations\":["
                + "{\"id\":\"z__fail__state\",\"val\":\"1\"},"
                + "{\"id\":\"a__fail__state\",\"val\":\"1\"},"
                + "{\"id\":\"plain_state\",\"val\":\"8\"}]}]}]}";

        List<HashMap<String, HashMap<Integer, String>>> paths = PrecomputedPolicyMapBuilder.readPathSteps(json);

        assertEquals(Arrays.asList("a__fail__state", "z__fail__state"),
                PrecomputedPolicyMapBuilder.inferFailureVariables(paths));
    }

    @Test
    void readsGeneratedMcsPathsByCutsetJson() throws Exception {
        String json = "{\"paths_by_cutset\":[{\"cutset\":\"c0\",\"paths_count\":1,\"paths\":[{\"steps\":["
                + "{\"step\":0,\"valuations\":[{\"id\":\"a__fail__state\",\"val\":\"0\"}]},"
                + "{\"step\":1,\"valuations\":[{\"id\":\"a__fail__state\",\"val\":\"1\"}]}"
                + "]}]}]}";

        List<HashMap<String, HashMap<Integer, String>>> paths = PrecomputedPolicyMapBuilder.readPathSteps(json);

        assertEquals(1, paths.size());
        assertEquals("0", paths.get(0).get("a__fail__state").get(0));
        assertEquals("1", paths.get(0).get("a__fail__state").get(1));
    }

    private static List<BigDecimal> probs(String... values) {
        BigDecimal[] probabilities = new BigDecimal[values.length];
        for (int i = 0; i < values.length; i++) {
            probabilities[i] = new BigDecimal(values[i]);
        }
        return Arrays.asList(probabilities);
    }
}
