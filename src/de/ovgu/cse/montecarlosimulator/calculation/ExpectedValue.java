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

    BigDecimal      expectation = BigDecimal.ZERO;
    final Estimator estimator;

    public ExpectedValue(Estimator estimator) {
        this.estimator = estimator;
    }

    public final BigDecimal getExpectation() {
        SamlLogger.PRISM.info("Steps: " + estimator.getSteps());
        return (BigDecimalUtil.compare(estimator.getSteps(), BigDecimal.ZERO) == 0) ? BigDecimal.ZERO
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
            expectation = expectation.add(path.fudgeFactor());
        }
    }

    @Override
    public String toString() {
        return getExpectation().toString();
    }

    public Estimator getEstimator() {
        return estimator;
    }

}
