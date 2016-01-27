package de.ovgu.cse.montecarlosimulator.optimizer;

import java.util.Map;

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class OptimizationResult {
	double[] probabilities;
	Map<ProbabilisticAssignment, Integer> probassigns;
	
	public OptimizationResult(double[] revisedProbalities, 
			Map<ProbabilisticAssignment, Integer> probassigns) {
		this.probabilities = revisedProbalities;
		this.probassigns = probassigns;
	}
	
	public double[] getProbabilities() {
		return probabilities;
	}

	public void setProbabilities(double[] probabilities) {
		this.probabilities = probabilities;
	}

	public Map<ProbabilisticAssignment, Integer> getProbassigns() {
		return probassigns;
	}

	public void setProbassigns(Map<ProbabilisticAssignment, Integer> probassigns) {
		this.probassigns = probassigns;
	}
	
	@Override
	public String toString() {
		return "probassigns: " + probassigns + "\n with probabilities: " + probabilities;
	}
}
