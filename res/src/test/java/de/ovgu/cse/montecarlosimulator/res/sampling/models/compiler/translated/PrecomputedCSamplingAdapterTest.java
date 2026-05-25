package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedSamplingPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PrecomputedCSamplingAdapterTest {

    @Test
    void constructorRejectsPolicyWithDifferentTransitionCount() {
        PrecomputedSamplingPolicy policy = PrecomputedSamplingPolicy.identity(
                Arrays.asList(new BigDecimal("0.3"), new BigDecimal("0.7")));

        assertThrows(IllegalArgumentException.class, () ->
                new PrecomputedCSamplingAdapter(Arrays.asList(new BigDecimal("1.0")), policy));
    }
}
