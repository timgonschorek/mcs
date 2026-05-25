package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PrecomputedSamplingPolicyTest {

    @Test
    void serializesAndParsesPolicyEntriesDeterministically() {
        PrecomputedSamplingPolicy policy = PrecomputedSamplingPolicy
                .builder(probs("0.3", "0.7"))
                .put(0, 5, probs("0.4", "0.6"))
                .put(1, 4, probs("0.8", "0.2"))
                .build();

        String serialized = policy.serialize();
        assertEquals("MCS_PRECOMPUTED_V1;transitions=2;default=0.3,0.7;entry=0,5:0.4,0.6;entry=1,4:0.8,0.2",
                serialized);

        PrecomputedSamplingPolicy parsed = PrecomputedSamplingPolicy.parse(serialized);
        assertEquals(policy.getTransitionCount(), parsed.getTransitionCount());
        assertEquals(policy.getDefaultProbabilities(), parsed.getDefaultProbabilities());
        assertEquals(policy.getEntries(), parsed.getEntries());
    }

    @Test
    void fallsBackToDefaultVectorWhenKeyIsMissing() {
        PrecomputedSamplingPolicy policy = PrecomputedSamplingPolicy
                .builder(probs("0.3", "0.7"))
                .put(0, 5, probs("0.4", "0.6"))
                .build();

        assertEquals(probs("0.3", "0.7"), policy.getProbabilitiesOrDefault(new PrecomputedPolicyKey(3, 2)));
    }

    @Test
    void rejectsEntriesWithWrongVectorSize() {
        assertThrows(IllegalArgumentException.class, () -> PrecomputedSamplingPolicy
                .builder(probs("0.3", "0.7"))
                .put(0, 5, probs("1.0"))
                .build());
    }

    @Test
    void rejectsZeroSamplingProbabilityBecauseLikelihoodRatioWouldBeUndefined() {
        assertThrows(IllegalArgumentException.class, () -> PrecomputedSamplingPolicy
                .builder(probs("0.3", "0.7"))
                .put(0, 5, probs("0", "1"))
                .build());
    }

    private static List<BigDecimal> probs(String... values) {
        BigDecimal[] probabilities = new BigDecimal[values.length];
        for (int i = 0; i < values.length; i++) {
            probabilities[i] = new BigDecimal(values[i]);
        }
        return Arrays.asList(probabilities);
    }
}
