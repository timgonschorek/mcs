package de.ovgu.cse.montecarlosimulator.optimizer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import de.ovgu.cse.montecarlosimulator.util.AdjustedProbabilitySystemResult;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import jdk.nashorn.internal.ir.LiteralNode.ArrayLiteralNode.ArrayUnit;

public class OptimizationResult extends AdjustedProbabilitySystemResult{
	Double[] probabilities;
	
	public OptimizationResult(Double[] revisedProbalities, 
			Map<ProbabilisticAssignment, Integer> probassigns) {
		super(probassigns);
		this.probabilities = revisedProbalities;
	}

	public List<Double[]> getProbabilities() {
		List<Double[]> res = new ArrayList<>();
		res.add(probabilities);
		return new ArrayList<>();
	}
	
	public Double[] getOptimizedProbabilities() {
		return probabilities;
	}

	public void setProbabilities(Double[] probabilities) {
		this.probabilities = probabilities;
	}
	
	@Override
	public String toString() {
		return "probassigns: " + probassigns + "\n with probabilities: " + probabilities;
	}
}
