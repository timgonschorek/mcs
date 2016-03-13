package de.ovgu.cse.montecarlosimulator.simulator;

import de.ovgu.cse.montecarlosimulator.calculation.ConfidenceInterval;
import de.ovgu.cse.montecarlosimulator.calculation.ExpectedValue;

public class SimulationResult {
	final ExpectedValue expectationValue;
	final ConfidenceInterval confidenceInt;
	int sucessfulPaths;

	public SimulationResult(ExpectedValue expectedValue, ConfidenceInterval confidenceInt, int paths) {
		this.expectationValue = expectedValue;
		this.confidenceInt = confidenceInt;
		this.sucessfulPaths = paths;
	}

	public ExpectedValue getExpectationValue() {
		return expectationValue;
	}

	public ConfidenceInterval getConfidenceInt() {
		return confidenceInt;
	}

	public int getPaths() {
		return this.sucessfulPaths;
	}

	@Override
	public String toString() {
		StringBuffer text = new StringBuffer(String.format("RUNS: %s%n", expectationValue.getEstimator().getSteps()));
		text.append(String.format("PATHS: %d%n", getPaths()));
		text.append(String.format("ExpectationValue: %s%n", getExpectationValue()));
		text.append(String.format("ConfidenceInterval: %s%n", getConfidenceInt()));
		text.append(String.format("IntervalLength: %s", getConfidenceInt().length(getExpectationValue())));
		return text.toString();
	}
}
