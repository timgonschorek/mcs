package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import de.ovgu.cse.vecs.saml.helper.SamlLogger;

/**
 * Represents estimator for hazard paths. In fact it provides functionality is
 * required to calculate {@link Variance} and {@link ConfidenceInterval}.
 * 
 * @author Philipp Bergt
 *
 */
public class Estimator {

	private BigDecimal runs = BigDecimal.ZERO;
	private BigDecimal allFactors = BigDecimal.ZERO;
	private BigDecimal allSqrtFactors = BigDecimal.ZERO;
	private BigDecimal successfulFactors = BigDecimal.ZERO;
	private BigDecimal successfulSqrtFactors = BigDecimal.ZERO;
	private BigDecimal totalFactors = BigDecimal.ZERO;
	private BigDecimal totalSquaredFactors = BigDecimal.ZERO;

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
		allFactors = allFactors.add(path.fudgeFactor());
		allSqrtFactors = allSqrtFactors.add(path.squaredFudgeFactor());
		if (path.isSuccess()) {
			successfulFactors = successfulFactors.add(path.fudgeFactor());
			successfulSqrtFactors = successfulSqrtFactors.add(path.squaredFudgeFactor());
			System.out.println("successful run; ");
		}
		System.out.println(String.format(" (%s/%s); ", successfulFactors, allFactors));
		System.out.println(String.format(" (%s/%s) ", successfulSqrtFactors, allSqrtFactors));
		System.out.println(System.lineSeparator());
	}

	/**
	 * Divides total sum of {@link Path#fudgeFactor()} of hazard paths by number
	 * of simulations.
	 * 
	 * @return current relative frequency
	 */
	public BigDecimal relativeFrequency() {
		final BigDecimal relativeFrequency = successfulFactors.divide(allFactors, Path.PROBABILITY_CONTEXT);
		return relativeFrequency.divide(runs, Path.PROBABILITY_CONTEXT);
	}

	/**
	 * Divides total sum of {@link Path#squaredFudgeFactor()} of hazard paths by
	 * number of simulations.
	 * 
	 * @return current valued probabilities
	 */
	public BigDecimal valuedProbabilites() {
		final BigDecimal valuedProb = successfulSqrtFactors.divide(successfulFactors, Path.PROBABILITY_CONTEXT);
		return valuedProb.divide(runs, Path.PROBABILITY_CONTEXT);
	}

	@Override
	public String toString() {
		return String.format("steps: %s, relative frequency: %s, value probabilities: %s", runs.toString(),
				relativeFrequency().toString(), valuedProbabilites().toString());
	}

}
