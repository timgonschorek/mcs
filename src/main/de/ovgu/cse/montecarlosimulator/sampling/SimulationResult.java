package de.ovgu.cse.montecarlosimulator.sampling;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

/**
 * \brief Wrapper for the important numbers of a simulation, i.e., a set of samplings.
 *
 */
public class SimulationResult {
    int m_hits = 0;
    int m_noSamples = 0;
    BigDecimal m_estimate;
    BigDecimal m_variance;

    CILevel ciLevel;
    BigDecimal m_ciWidth;
    BigDecimal[] m_sampleProbs;

    public SimulationResult(BigDecimal _estimate, BigDecimal _var, BigDecimal _ciWidth, CILevel _cilevel, int _hits, int _samples, BigDecimal[] _sampleProbs){
        this.m_hits = _hits;
        this.m_noSamples = _samples;
        this.m_estimate = _estimate;
        this.m_variance = _var;
        this.ciLevel = _cilevel;
        this.m_ciWidth = _ciWidth;
        this.m_sampleProbs = _sampleProbs;
    }

    public int getNoSamples(){ return this.m_noSamples; }
    public int getHits(){ return this.m_hits; }
    public BigDecimal getEstimate(){ return this.m_estimate; }
    public BigDecimal getVariance(){ return this.m_variance; }
    public CILevel getCiLevel(){ return this.ciLevel; }
    public BigDecimal getCiWidth(){ return this.m_ciWidth; }
    public BigDecimal[] getSampleProbs(){ return this.m_sampleProbs; }

    public boolean isWithinCi(BigDecimal _estimator) {
        return _estimator.compareTo(getEstimate().subtract(getCiWidth())) > -1 || _estimator.compareTo(getEstimate().add(getCiWidth())) < 1;
    }
    
    public String toString() {
    	String result = "";
    	
    	result += "total samples:  " + m_noSamples + "\n";
    	result += "number of hits: " + m_hits + "\n";
    	result += "variance: " + m_variance.toEngineeringString() + "\n";
    	result += "estimate: " + m_estimate.toEngineeringString() + "\n";
    	
    	return result;
    }
    public String toCsvLine(){
        StringBuilder out = new StringBuilder();
        out.append(this.getEstimate() + ";");
        out.append(this.getHits() + ";");
        out.append(this.getVariance() + ";");
        out.append(BigDecimalUtil.bigSqrt(this.getVariance()).divide(this.getEstimate(), MathContext.DECIMAL128)).append(";");
        out.append(this.getCiWidth().divide(this.getEstimate(),MathContext.DECIMAL128).multiply(new BigDecimal("100"))).append(";");
        out.append(this.getEstimate().subtract(this.getCiWidth()).toEngineeringString() + ";"
                + this.getEstimate().add(this.getCiWidth()).toEngineeringString() + ";");
        for (BigDecimal sampledP : this.getSampleProbs()){
            out.append(sampledP.toEngineeringString() + ";");
        }

        out.append("\n");
        return out.toString();
    }
}
