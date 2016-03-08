package de.ovgu.cse.montecarlosimulator.probgenerator;

import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;

public class ProbabilityGenerator {
	ProbabilityExtractor extractor;
	double width;
	
	private ProbabilityGenerator(ProbabilityExtractor extractor, double width) {
		this.extractor = extractor;
		this.width = width;
	}
	
	public static class builder {
		ProbabilityExtractor extractor;
		double width = 0.1;
		
		public builder setExtractor(ProbabilityExtractor extractor) {
			this.extractor = extractor;
			return this;
		}
		
		public builder setWidth(double d) {
			width = d;
			return this;
		}

		public ProbabilityGenerator build() {
			return new ProbabilityGenerator(extractor, width);
		}

	}

	public GeneratedProbabilityResult calculateResult() {
		return null;
	}
}
