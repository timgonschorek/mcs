package de.ovgu.cse.montecarlosimulator.simulator;

import de.ovgu.cse.montecarlosimulator.calculation.ConfidenceInterval;
import de.ovgu.cse.montecarlosimulator.calculation.ExpectedValue;
import de.ovgu.cse.montecarlosimulator.calculation.Variance;

public class SimulationResult {
    final ExpectedValue      expectationValue;
    final ConfidenceInterval confidenceInt;
    final Variance           variance;
    int                      sucessfulPaths;
    final int hazards;

    public SimulationResult(ExpectedValue expectedValue, ConfidenceInterval confidenceInt, int paths,
            Variance variance, int hazard) {
        this.expectationValue = expectedValue;
        this.confidenceInt = confidenceInt;
        this.sucessfulPaths = paths;
        this.variance = variance;
        this.hazards = hazard;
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
        StringBuffer text = new StringBuffer(String.format("RUNS: %s%n", expectationValue.getEstimator()
                .getSteps()));
        text.append(String.format("Hazards: %d%n", hazards));
        text.append(String.format("PATHS: %d%n", getPaths()));
        text.append(String.format("ExpectationValue: %s%n", getExpectationValue()));
        text.append(String.format("Variance: %s%n", this.variance));
        text.append(String.format("ConfidenceInterval: %s%n", getConfidenceInt()));
        text.append(String.format("IntervalLength: %s", getConfidenceInt().length(getExpectationValue())));
        return text.toString();
    }

    public String toCSVString() {
        return String.join(",", Integer.toString(hazards), expectationValue.getEstimator()
                .getSteps()
                .toString(), Integer.toString(getPaths()), getExpectationValue().toString(),
                getConfidenceInt().toCSVString(), getConfidenceInt().length(getExpectationValue())
                        .toString());
    }
}
