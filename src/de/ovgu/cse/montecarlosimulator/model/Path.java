package de.ovgu.cse.montecarlosimulator.model;

import java.math.BigDecimal;
import java.math.MathContext;

import de.ovgu.cse.montecarlosimulator.calculation.Estimator;

/**
 * Represents a low-information path of saml ast that is containing
 * probabilities. In addition is specified if this path is a hazard one.
 * 
 * @author Ben Rabeler
 * @author Philipp Bergt
 *
 */
public class Path {
	public final static MathContext PROBABILITY_CONTEXT = MathContext.DECIMAL64;

	BigDecimal originalProb = BigDecimal.ONE;
	BigDecimal modifiedProb = BigDecimal.ONE;
	boolean success;

	public final boolean isSuccess() {
		return success;
	}

	public final void success() {
		success = true;
	}

	public final BigDecimal getOriginalProb() {
		return originalProb;
	}

	public final BigDecimal getModifiedProb() {
		return modifiedProb;
	}

	/**
	 * Adds probability of a new sub path. Indeed it multiplies current original
	 * probability by specified one.
	 * 
	 * @param probability
	 *            of sub path
	 */
	public void addOriginalProb(BigDecimal probability) {
		originalProb = originalProb.multiply(probability, PROBABILITY_CONTEXT);
	}

	/**
	 * Adds probability of a new sub path. Indeed it multiplies current modified
	 * probability by specified one.
	 * 
	 * @param probability
	 *            of sub path
	 */
	public void addModifiedProb(BigDecimal probability) {
		modifiedProb = modifiedProb.multiply(probability, PROBABILITY_CONTEXT);
	}

	/**
	 * Returns ratio of original and modified probabilities. Indeed it divides
	 * original one by modified one. It's necessary to calculate
	 * {@link Estimator}.
	 * 
	 * @return original probability divided by modified one
	 */
	public BigDecimal fudgeFactor() {
		return originalProb.divide(modifiedProb, Path.PROBABILITY_CONTEXT);
	}

	/**
	 * Squares return value of {@link #fudgeFactor()}}. It's necessary to 
	 * 
	 * @return squared result of {@link #fudgeFactor()}
	 */
	public BigDecimal squaredFudgeFactor() {
		return fudgeFactor().pow(2);
	}

	@Override
	public String toString() {
		return String.format("original prob: %s, modified prob: %s, success: %b", originalProb.toString(),
				modifiedProb.toString(), success);
	}
	BigDecimal prob;
	boolean pathSuccess = false;
	
	public Path() {
		prob = new BigDecimal(1);
	}
    
    public BigDecimal getProb(){
        return prob;
    }
    
    public void addProb(BigDecimal multiplicand) {
    	prob = prob.multiply(multiplicand);
    }
}
