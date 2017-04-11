package de.ovgu.cse.montecarlosimulator.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public abstract class AdjustedProbabilitySystemResult {
    protected Map<ProbabilisticAssignment, Integer> probassigns;

    public AdjustedProbabilitySystemResult(Map<ProbabilisticAssignment, Integer> probassigns) {
        this.probassigns = probassigns;
    }

    public Map<ProbabilisticAssignment, Integer> getProbassigns() {
        return probassigns;
    }

    public void setProbassigns(Map<ProbabilisticAssignment, Integer> probassigns) {
        this.probassigns = probassigns;
    }

    public abstract List<BigDecimal[]> getProbabilities();
}
