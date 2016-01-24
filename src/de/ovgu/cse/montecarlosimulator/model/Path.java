package de.ovgu.cse.montecarlosimulator.model;

import java.math.BigDecimal;

public class Path {
	BigDecimal prob = new BigDecimal(1);
	boolean pathSuccess = false;
    
    public BigDecimal getProb(){
        return prob;
    }
    
    public boolean isSuccess() {
    	return pathSuccess;
    }
    
    public void addProb(BigDecimal multiplicand) {
    	prob.multiply(multiplicand);
    }
    
    public void success() {
    	pathSuccess = true;
    }
    
    @Override
    public String toString() {
    	return "Prob: " + prob + " success" + pathSuccess; 
    }
}
