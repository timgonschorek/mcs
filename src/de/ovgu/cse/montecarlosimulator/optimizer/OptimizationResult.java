package de.ovgu.cse.montecarlosimulator.optimizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import de.ovgu.cse.montecarlosimulator.util.AdjustedProbabilitySystemResult;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class OptimizationResult extends AdjustedProbabilitySystemResult {
    Double[]            probabilities;
    List<List<Integer>> pt;

    public OptimizationResult(Double[] revisedProbalities, Map<ProbabilisticAssignment, Integer> probassigns,
            List<List<Integer>> pt) {
        super(probassigns);
        this.probabilities = revisedProbalities;
        this.pt = pt;
    }

    @Override
    public List<Double[]> getProbabilities() {
        List<Double[]> res = new ArrayList<>();
        res.add(probabilities);
        return res;
    }

    public Double[] getOptimizedProbabilities() {
        return probabilities;
    }

    public List<List<Integer>> getPT() {
        return pt;
    }

    public void setProbabilities(Double[] probabilities) {
        this.probabilities = probabilities;
    }

    @Override
    public String toString() {
        return "probassigns: " + probassigns + "\n with probabilities: " + probabilities;
    }
}
