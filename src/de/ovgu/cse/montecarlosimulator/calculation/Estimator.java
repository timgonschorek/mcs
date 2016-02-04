package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;
import de.ovgu.cse.montecarlosimulator.model.Path;

/**
 * Represents estimator for hazard paths. In fact it provides functionality is
 * required to calculate {@link Variance} and {@link ConfidenceInterval}.
 * 
 * @author Philipp Bergt
 *
 */
public class Estimator {

	private BigDecimal steps = BigDecimal.ZERO;
	private BigDecimal totalFactors = BigDecimal.ZERO;
	private BigDecimal totalSquaredFactors = BigDecimal.ZERO;

	public final BigDecimal getSteps() {
		return steps;
	}
	
	/**
	 * @see BigDecimal#compareTo(BigDecimal)
	 */
	public int compareStep(BigDecimal value) {
		return steps.compareTo(value);
	}

	/**
	 * Adds new path to estimation calculation operations, if given path is a
	 * hazard one. Otherwise the path will be rejected.
	 * 
	 * @param path
	 *            hazard path
	 */
	public void addPath(Path path) {
		if (path.isSuccess()) {
			steps = steps.add(BigDecimal.ONE);
			totalFactors = totalFactors.add(path.fudgeFactor());
			totalSquaredFactors = totalSquaredFactors.add(path.squaredFudgeFactor());
		}
	}

	/**
	 * Divides total sum of {@link Path#fudgeFactor()} of hazard paths by number
	 * of simulations.
	 * 
	 * @return current relative frequency
	 */
	public BigDecimal relativeFrequency() {
		return totalFactors.divide(steps, Path.PROBABILITY_CONTEXT);
	}

	/**
	 * Divides total sum of {@link Path#squaredFudgeFactor()} of hazard paths by
	 * number of simulations.
	 * 
	 * @return current valued probabilities
	 */
	public BigDecimal valuedProbabilites() {
		return totalSquaredFactors.divide(steps, Path.PROBABILITY_CONTEXT);
	}

	@Override
	public String toString() {
		return String.format("steps: %s, relative frequency: %s, value probabilities: %s", steps.toString(),
				relativeFrequency().toString(), valuedProbabilites().toString());
	}

}
