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

	private BigDecimal expectation = BigDecimal.ZERO;

	public final BigDecimal getExpectation() {
		return expectation;
	}

	/**
	 * Adds path to expectation calculation.
	 * 
	 * @param related
	 *            simulation path
	 */
	public void addPath(Path path) {
		if (path.isSuccess()) {
			expectation.add(path.getOriginalProb());
		}
	}

	@Override
	public String toString() {
		return String.format("expectation: %s", expectation.toString());
	}

}
