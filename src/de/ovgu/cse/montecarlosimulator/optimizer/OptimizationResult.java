package de.ovgu.cse.montecarlosimulator.optimizer;

import java.util.List;

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class OptimizationResult {
	double[] probabilities;
	List<ProbabilisticAssignment> probassigns;
	
	public OptimizationResult(double[] revisedProbalities, 
			List<ProbabilisticAssignment> probassigns) {
		this.probabilities = revisedProbalities;
		this.probassigns = probassigns;
	}
	
	public double[] getProbabilities() {
		return probabilities;
	}

	public void setProbabilities(double[] probabilities) {
		this.probabilities = probabilities;
	}

	public List<ProbabilisticAssignment> getProbassigns() {
		return probassigns;
	}

	public void setProbassigns(List<ProbabilisticAssignment> probassigns) {
		this.probassigns = probassigns;
	}
	
	@Override
	public String toString() {
		return "probassigns: " + probassigns + "\n with probabilities: " + probabilities;
	}
}
