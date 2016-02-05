package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import de.ovgu.cse.montecarlosimulator.model.Path;

/**
 * Represents mathematical variance, which is necessary to calculate
 * {@link ConfidenceInterval}.
 * 
 * @author Philipp Bergt
 *
 */
public class Variance {

	final Estimator estimator;

	/**
	 * Constructs new variance based on estimator.
	 * 
	 * @param estimator
	 *            related estimator
	 */
	public Variance(Estimator estimator) {
		if (estimator == null) {
			throw new IllegalArgumentException();
		}
		this.estimator = estimator;
	}

	/**
	 * Adds new hazard path to variance calculation.
	 * 
	 * @param path
	 *            hazard path
	 * 
	 * @see Estimator#addPath(Path)
	 */
	public void addPath(Path path) {
		estimator.addPath(path);
	}

	/**
	 * Calculates current variance by estimator values.
	 * 
	 * @return current variance
	 */
	public BigDecimal value() {
		final BigDecimal steps = estimator.getSteps();
		if(BigDecimalUtil.compare(estimator.getSteps(), BigDecimal.ONE) <= 0) {
			return BigDecimal.ZERO;
		}
		final BigDecimal relationFreq = estimator.relativeFrequency();
		final BigDecimal valuedProbs = estimator.valuedProbabilites();
		final BigDecimal euclidean = valuedProbs.subtract(relationFreq.pow(2));
		return euclidean.divide(steps.subtract(BigDecimal.ONE));
	}

	/**
	 * Calculates square root of variance given by {@link #value()}.
	 * 
	 * @return square root of current variance
	 */
	public BigDecimal sqrtValue() {
		return BigDecimalUtil.sqrt(value(), Path.PROBABILITY_CONTEXT);
	}

	/**
	 * @see Estimator#relativeFrequency()
	 */
	public BigDecimal relativeFrequency() {
		return estimator.relativeFrequency();
	}

	@Override
	public String toString() {
		return String.format("estimator: %s, variance: %s", estimator.toString(), value().toString());
	}

}
