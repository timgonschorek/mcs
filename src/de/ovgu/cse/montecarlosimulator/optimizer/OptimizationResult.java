package de.ovgu.cse.montecarlosimulator.optimizer;

import java.util.Map;

import de.ovgu.cse.montecarlosimulator.util.AdjustedProbabilitySystemResult;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class OptimizationResult extends AdjustedProbabilitySystemResult{
	double[] probabilities;
	
	public OptimizationResult(double[] revisedProbalities, 
			Map<ProbabilisticAssignment, Integer> probassigns) {
		super(probassigns);
		this.probabilities = revisedProbalities;
	}
	
	public double[] getProbabilities() {
		return probabilities;
	}

	public void setProbabilities(double[] probabilities) {
		this.probabilities = probabilities;
	}
	
	@Override
	public String toString() {
		return "probassigns: " + probassigns + "\n with probabilities: " + probabilities;
	}
}
