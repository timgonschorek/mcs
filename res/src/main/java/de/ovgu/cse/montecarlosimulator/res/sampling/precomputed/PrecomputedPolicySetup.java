package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PrecomputedPolicySetup {
    private final List<BigDecimal> originalProbabilities;
    private final PrecomputedSamplingPolicy policy;

    public PrecomputedPolicySetup(List<BigDecimal> originalProbabilities, PrecomputedSamplingPolicy policy) {
        this.originalProbabilities = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(originalProbabilities, "originalProbabilities")));
        this.policy = Objects.requireNonNull(policy, "policy");
        if (this.originalProbabilities.size() != policy.getTransitionCount()) {
            throw new IllegalArgumentException("Original probability vector and policy have different sizes");
        }
    }

    public List<BigDecimal> getOriginalProbabilities() {
        return originalProbabilities;
    }

    public PrecomputedSamplingPolicy getPolicy() {
        return policy;
    }
}
