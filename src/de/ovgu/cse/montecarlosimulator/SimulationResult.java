package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.calculation.ConfidenceInterval;
import de.ovgu.cse.montecarlosimulator.calculation.ExpectedValue;

public class SimulationResult {
	final ExpectedValue expectationValue;
	final ConfidenceInterval confidenceInt;
	
	public SimulationResult(ExpectedValue expectedValue, ConfidenceInterval confidenceInt) {
		this.expectationValue = expectedValue;
		this.confidenceInt = confidenceInt;
	}

	public ExpectedValue getExpectationValue() {
		return expectationValue;
	}

	public ConfidenceInterval getConfidenceInt() {
		return confidenceInt;
	}
}
