package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import de.ovgu.cse.vecs.saml.helper.SamlLogger;

/**
 * Represents mathematical mean of path probabilities. It's used to check
 * montecarlo-simulation quality.
 * 
 * @author Philipp Bergt
 *
 */
public class ExpectedValue {

	BigDecimal expectation = BigDecimal.ZERO;
	BigDecimal allPaths = BigDecimal.ZERO;
	BigDecimal successfulPaths = BigDecimal.ZERO; 
	final Estimator estimator;

	public ExpectedValue(Estimator estimator) {
		this.estimator = estimator;
	}

	public final BigDecimal getExpectation() {
		SamlLogger.PRISM.info("Steps: " + estimator.getSteps());
//		return (BigDecimalUtil.compare(estimator.getSteps(), BigDecimal.ZERO) == 0) ? BigDecimal.ZERO
//				: expectation.divide(estimator.getSteps(), Path.PROBABILITY_CONTEXT);
		if((BigDecimalUtil.compare(allPaths, BigDecimal.ZERO) == 0)) {
			return BigDecimal.ZERO;
		}
		final BigDecimal expectation = successfulPaths.divide(allPaths, Path.PROBABILITY_CONTEXT);
		return (BigDecimalUtil.compare(estimator.getSteps(), BigDecimal.ZERO) == 0) ? 
				BigDecimal.ZERO 
				: expectation.divide(estimator.getSteps(), Path.PROBABILITY_CONTEXT);
	}

	/**
	 * Adds path to expectation calculation.
	 * 
	 * @param related
	 *            simulation path
	 */
	public void addPath(Path path) {
		allPaths = allPaths.add(path.fudgeFactor());
		if (path.isSuccess()) {
			successfulPaths = successfulPaths.add(path.fudgeFactor());
		}
	}

	@Override
	public String toString() {
		return String.format("expectation: %s", getExpectation().toString());
	}

	public Estimator getEstimator() {
		return estimator;
	}

}
