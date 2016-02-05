package de.ovgu.cse.montecarlosimulator;

import java.util.List;

import de.ovgu.cse.montecarlosimulator.calculation.ConfidenceInterval;
import de.ovgu.cse.montecarlosimulator.calculation.ExpectedValue;
import de.ovgu.cse.montecarlosimulator.calculation.Path;

public class SimulationResult {
	final ExpectedValue expectationValue;
	final ConfidenceInterval confidenceInt;
	List<Path> sucessfulPaths;
	
	public SimulationResult(ExpectedValue expectedValue, ConfidenceInterval confidenceInt, List<Path> paths) {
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
	
	public List<Path> getPaths() {
		return this.sucessfulPaths;
	}
	
	@Override
	public String toString() {
    	StringBuffer text = new StringBuffer("Found Path " + getPaths() + "\n size" + getPaths().size() + System.lineSeparator());
		text.append("Calc " + getExpectationValue() + System.lineSeparator());
		text.append(("Calc IntVal " + getConfidenceInt()) + System.lineSeparator());
		text.append("IntVal Length " + getConfidenceInt().
				length(getExpectationValue()) + System.lineSeparator());
		text.append(("RUNS " + getExpectationValue().getEstimator().getSteps()) + System.lineSeparator());
		return text.toString();
	}
}
