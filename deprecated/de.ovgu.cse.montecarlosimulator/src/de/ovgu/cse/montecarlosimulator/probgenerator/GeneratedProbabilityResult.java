package de.ovgu.cse.montecarlosimulator.probgenerator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import de.ovgu.cse.montecarlosimulator.util.AdjustedProbabilitySystemResult;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class GeneratedProbabilityResult extends AdjustedProbabilitySystemResult {
    List<BigDecimal[]> probabilities;

    public GeneratedProbabilityResult(Map<ProbabilisticAssignment, Integer> probassigns,
            List<BigDecimal[]> probabilities) {
        super(probassigns);
        this.probabilities = probabilities;
    }

    @Override
    public List<BigDecimal[]> getProbabilities() {
        return probabilities;
    }
}
