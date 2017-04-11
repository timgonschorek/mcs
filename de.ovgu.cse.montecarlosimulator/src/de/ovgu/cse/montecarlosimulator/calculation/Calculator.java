package de.ovgu.cse.montecarlosimulator.calculation;

import java.math.BigDecimal;

import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

/**
 * Represents simple, thread-safe calculator class, which is necessary to check
 * if simulation fits to desired value.
 * 
 * @author Philipp Bergt
 *
 */
public class Calculator implements Runnable {

    final ExpectedValue expectedValue;
    final ConfidenceInterval confidenceInterval;
    final Estimator estimator = new Estimator();
    final Variance variance;

    final Thread thread = new Thread(this);
    boolean isActive = true;

    /**
     * Constructs and starts new {@code Calculator} based on a pre-selected
     * interval.
     * 
     * @param interval
     */
    public Calculator(BigDecimal intervall) {
        this.variance = new Variance(estimator);
        expectedValue = new ExpectedValue(estimator);
        confidenceInterval = new ConfidenceInterval(variance, intervall, estimator);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Stops execution of calculator, if it's still running. Otherwise throws an
     * {@code AlreadyStoppedException}.
     * 
     * @throws AlreadyStoppedException
     */
    public final void stop() throws AlreadyStoppedException {
        if (!isActive) {
            throw new AlreadyStoppedException();
        }
        isActive = false;
    }

    public synchronized final ExpectedValue getExpectedValue() {
        return expectedValue;
    }

    public synchronized final ConfidenceInterval getConfidenceInterval() {
        return confidenceInterval;
    }

    @Override
    public void run() {
        while (isActive) {
            try {
                Thread.sleep(3L);
            } catch (InterruptedException e) {
                SamlLogger.SIMULATOR.error(e);
            }
        }
    }

    /**
     * Adds new path to {@link ExpectedValue} and {@link ConfidenceInterval}.
     * Used to force recalculation of {@code Calculator}.
     * 
     * @param path
     *            current simulation path
     */
    public synchronized void addPath(Path path) {
        estimator.addPath(path);
        expectedValue.addPath(path);
    }

    public Variance getVariance() {
        return this.variance;
    }
}
