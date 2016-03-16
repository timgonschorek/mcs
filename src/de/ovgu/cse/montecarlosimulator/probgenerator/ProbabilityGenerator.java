package de.ovgu.cse.montecarlosimulator.probgenerator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.google.common.primitives.Ints;

import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

/**
 * The Algorithm provided by this class generates several new Probability Vectors by using a given width (<1.0) like 0.1.
 * 
 * @author Ben Rabeler
 *
 */
public class ProbabilityGenerator {
	final double width;
	final int[] pv;
	final int maxDistribution;
	final int pvLength;
	final HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;
	
	public ProbabilityGenerator(int[] pv, HashMap<ProbabilisticAssignment, Integer> probAssignToIndex, double width, SamlSystem system) {
		this.pv = pv;
		this.width = width;
		assert width < 1.0;
		
		this.probAssignToIndex = probAssignToIndex;
		maxDistribution = Collections.max(Ints.asList(pv));
		pvLength = pv.length;
	}
	
	public GeneratedProbabilityResult calculateResult() {
		List<Double[]> result = new ArrayList<>();
		result.addAll(calculateResult(0, 1, 0.0, new Double[pvLength]));
		
		return new GeneratedProbabilityResult(probAssignToIndex, result);
	}
	
	public Collection<? extends Double[]> calculateResult(int currentProb, 	int currentDistribution, double usedProb,
			Double[] currentArray) {
		List<Double[]> result = new ArrayList<>();
		
		if (currentProb < pvLength - 1) {
			if (pv[currentProb+1] != currentDistribution) {
				currentArray[currentProb] = 1.0 - usedProb;
				currentDistribution++;
				result.addAll(calculateResult(currentProb + 1, currentDistribution, 0, currentArray));
			} else {
				double p_i = 0.0;
				currentArray[currentProb] = p_i;
				
				while (usedProb + p_i <= 1) {	
					Double[] newArray = ProbGeneratorUtils.getNewArray(currentArray, currentProb, p_i);
					result.addAll(calculateResult(currentProb + 1, currentDistribution, usedProb+p_i, newArray));
					p_i += width;
				}
			}
		} else {
			currentArray[currentProb] = 1.0 - usedProb;
			result.add(currentArray);
		}
		
		
		return result;
	}

	public static class builder {
		ProbabilityExtractor extractor;
		double width = 0.1;
		private SamlSystem system;
		
		public builder setExtractor(ProbabilityExtractor extractor, SamlSystem system) {
			this.extractor = extractor;
			this.system = system;
			return this;
		}
		
		public builder setWidth(double d) {
			width = d;
			return this;
		}

		public ProbabilityGenerator build() {
			extractor.initPvectors(system);
			return new ProbabilityGenerator(extractor.pv(), extractor.getProbAssignToIndex(), width, system);
		}

	}
}
