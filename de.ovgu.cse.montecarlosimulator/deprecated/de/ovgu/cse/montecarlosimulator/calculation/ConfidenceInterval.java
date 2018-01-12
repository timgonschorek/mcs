package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import org.apache.commons.math3.distribution.NormalDistribution;

/**
 * Represents a two-sided confidence interval based on current {@link Variance}
 * and a specified interval. Last one is necessary to calculate normal
 * distribution. (Bernoulli distributed)
 * 
 * @author Philipp Bergt
 */
public class ConfidenceInterval {

    final BigDecimal normalDistribution;
    final Variance variance;
    final Estimator estimator;

    /**
     * Constructs new instance of {@link ConfidenceInterval} based on
     * {@link Variance} and specified interval.
     * 
     * @param variance
     *            current variance
     * @param pre-selected
     *            interval
     */
    public ConfidenceInterval(Variance variance, BigDecimal interval, Estimator estimator) {
        if (variance == null || interval.abs()
                .compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException();
        }
        NormalDistribution normalDistribution = new NormalDistribution();
        double ndValue = normalDistribution.inverseCumulativeProbability(interval.doubleValue());
        this.normalDistribution = new BigDecimal(String.valueOf(ndValue));
        this.variance = variance;
        this.estimator = estimator;
    }

    /**
     * @return current right side value of {@link ConfidenceInterval}
     */
    public BigDecimal max() {
        final BigDecimal relationFreq = variance.relativeFrequency();
        final BigDecimal sqrtVariance = variance.sqrtValue();
        return relationFreq.add(normalDistribution.multiply(sqrtVariance)
                .divide(getSquaredRuns(), Path.PROBABILITY_CONTEXT));
    }

    /**
     * @return current left side value of {@link ConfidenceInterval}
     */
    public BigDecimal min() {
        final BigDecimal relationFreq = variance.relativeFrequency();
        final BigDecimal sqrtVariance = variance.sqrtValue();

        return relationFreq.subtract(normalDistribution.multiply(sqrtVariance)
                .divide(getSquaredRuns(), Path.PROBABILITY_CONTEXT));
    }

    public BigDecimal length(ExpectedValue expect) {
        return max().subtract(expect.getExpectation());
    }

    public BigDecimal getSquaredRuns() {
        return BigDecimalUtil.sqrt(estimator.getSteps(), Path.PROBABILITY_CONTEXT);
    }

    @Override
    public String toString() {
        return String.format("min: %s, max: %s", min().toString(), max().toString());
    }

    public String toCSVString() {
        return String.join(",", min().toString(), max().toString());
    }

}
