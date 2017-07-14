package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

/**
 * Represents estimator for hazard paths. In fact it provides functionality is
 * required to calculate {@link Variance} and {@link ConfidenceInterval}.
 * 
 * @author Philipp Bergt
 *
 */
public class Estimator {

	private BigDecimal runs = BigDecimal.ZERO;
	private BigDecimal totalFactors = BigDecimal.ZERO;
	private BigDecimal totalSquaredFactors = BigDecimal.ZERO;
	private BigDecimal revisedFudgeFactor = BigDecimal.ZERO;

	public final BigDecimal getSteps() {
		return runs;
	}

	/**
	 * @see BigDecimal#compareTo(BigDecimal)
	 */
	public int compareStep(BigDecimal value) {
		return runs.compareTo(value);
	}

	/**
	 * Adds new path to estimation calculation operations, if given path is a
	 * hazard one. Otherwise the path will be rejected.
	 * 
	 * @param path
	 *            hazard path
	 */
	public void addPath(Path path) {
		runs = runs.add(BigDecimal.ONE);
		if (path.isSuccess()) {
			totalFactors = totalFactors.add(path.fudgeFactor());
			totalSquaredFactors = totalSquaredFactors.add(path.squaredFudgeFactor());
			revisedFudgeFactor = revisedFudgeFactor.add((path.getOriginalProb().pow(2)).divide(path.getModifiedProb(), Path.PROBABILITY_CONTEXT));
		}
	}

	/**
	 * Divides total sum of {@link Path#fudgeFactor()} of hazard paths by number
	 * of simulations.
	 * 
	 * @return current relative frequency
	 */
	public BigDecimal relativeFrequency() {
		return totalFactors.divide(runs, Path.PROBABILITY_CONTEXT);
	}
	
	public BigDecimal revisedFudgeFactor() {
		return revisedFudgeFactor;
	}

	/**
	 * Divides total sum of {@link Path#squaredFudgeFactor()} of hazard paths by
	 * number of simulations.
	 * 
	 * @return current valued probabilities
	 */
	public BigDecimal valuedProbabilites() {
		return totalSquaredFactors.divide(runs, Path.PROBABILITY_CONTEXT);
	}

	@Override
	public String toString() {
		return String.format("steps: %s, sum of all fudge factors (expectation value): %s, sum of all squard fudge factors: %s", runs.toString(),
				relativeFrequency().toString(), valuedProbabilites().toString());
	}

}
