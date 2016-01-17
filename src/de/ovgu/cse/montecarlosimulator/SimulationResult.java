package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.calculation.ConfidenceInterval;

public class SimulationResult {
	final double expectationValue;
	final ConfidenceInterval confidenceInt;
	
	public SimulationResult(double expectationValue, ConfidenceInterval confidenceInt) {
		this.expectationValue = expectationValue;
		this.confidenceInt = confidenceInt;
	}

	public double getExpectationValue() {
		return expectationValue;
	}

	public ConfidenceInterval getConfidenceInt() {
		return confidenceInt;
	}
}
