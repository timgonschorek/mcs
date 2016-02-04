package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;
import de.ovgu.cse.montecarlosimulator.model.Path;

/**
 * Represents a two-sided confidence interval based on current {@link Variance}
 * and a specified interval. Last one is necessary to calculate normal
 * distribution. (Bernoulli distributed)
 * 
 * @author Philipp Bergt TODO: fix normal distribution
 */
public class ConfidenceInterval {

	BigDecimal normalDistribution = new BigDecimal("1.960");
	final Variance variance;

	/**
	 * Constructs new instance of {@link ConfidenceInterval} based on
	 * {@link Variance} and specified interval.
	 * 
	 * @param variance
	 *            current variance
	 * @param pre-selected
	 *            interval
	 */
	public ConfidenceInterval(Variance variance, double intervall) {
		if (variance == null) {
			throw new IllegalArgumentException();
		}
		// NormalDistribution normalDistribution = new NormalDistribution();
		// double ndValue = normalDistribution.cumulativeProbability(intervall);
		// ndValue = Math.pow(ndValue, -1d);
		// this.normalDistribution = new BigDecimal(String.valueOf(ndValue));
		this.variance = variance;
	}

	/**
	 * @return current right side value of {@link ConfidenceInterval}
	 */
	public BigDecimal max() {
		final BigDecimal relationFreq = variance.relativeFrequency();
		final BigDecimal sqrtVariance = variance.sqrtValue();
		return relationFreq.add(normalDistribution.multiply(sqrtVariance));
	}

	/**
	 * @return current left side value of {@link ConfidenceInterval}
	 */
	public BigDecimal min() {
		final BigDecimal relationFreq = variance.relativeFrequency();
		final BigDecimal sqrtVariance = variance.sqrtValue();
		return relationFreq.subtract(normalDistribution.multiply(sqrtVariance));
	}

	/**
	 * Adds new hazard path to variance calculation.
	 * 
	 * @param path
	 *            hazard path
	 * 
	 * @see Variance#addPath(Path)
	 */
	public void addPath(Path path) {
		variance.addPath(path);
	}
	
	@Override
	public String toString() {
		return String.format("max: %s, min: %s", max().toString(), min().toString());
	}

}
