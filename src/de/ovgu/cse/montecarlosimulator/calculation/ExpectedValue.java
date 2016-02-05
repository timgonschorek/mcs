package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import de.ovgu.cse.montecarlosimulator.model.Path;

/**
 * Represents mathematical mean of path probabilities. It's used to check
 * montecarlo-simulation quality.
 * 
 * @author Philipp Bergt
 *
 */
public class ExpectedValue {

	BigDecimal expectation = BigDecimal.ZERO;
	final Estimator estimator;

	public ExpectedValue(Estimator estimator) {
		this.estimator = estimator;
	}

	public final BigDecimal getExpectation() {
		return (BigDecimalUtil.compare(estimator.getSteps(), BigDecimal.ZERO) == 0) 
				? BigDecimal.ZERO
				: expectation.divide(estimator.getSteps(), Path.PROBABILITY_CONTEXT);
	}

	/**
	 * Adds path to expectation calculation.
	 * 
	 * @param related
	 *            simulation path
	 */
	public void addPath(Path path) {
		if (path.isSuccess()) {
			expectation.add(path.fudgeFactor());
		}
	}

	@Override
	public String toString() {
		return String.format("expectation: %s", expectation.toString());
	}

}
