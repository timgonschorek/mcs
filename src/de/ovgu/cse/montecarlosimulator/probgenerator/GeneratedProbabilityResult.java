package de.ovgu.cse.montecarlosimulator.probgenerator;

import java.util.List;
import java.util.Map;

import de.ovgu.cse.montecarlosimulator.util.AdjustedProbabilitySystemResult;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class GeneratedProbabilityResult extends AdjustedProbabilitySystemResult {
	List<Double[]> probabilities;

	public GeneratedProbabilityResult(Map<ProbabilisticAssignment, Integer> probassigns, List<Double[]> probabilities) {
		super(probassigns);
		this.probabilities = probabilities;
	}

	@Override
	public List<Double[]> getProbabilities() {
		return probabilities;
	}
}
