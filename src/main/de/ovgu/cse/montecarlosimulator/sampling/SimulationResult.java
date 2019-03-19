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
    BigDecimal m_trainingPathProb;

    public SimulationResult(BigDecimal _estimate, BigDecimal _var, BigDecimal _ciWidth, CILevel _cilevel, int _hits, int _samples, BigDecimal[] _sampleProbs){
        this.m_hits = _hits;
        this.m_noSamples = _samples;
        this.m_estimate = _estimate;
        this.m_variance = _var;
        this.ciLevel = _cilevel;
        this.m_ciWidth = _ciWidth;
        this.m_sampleProbs = _sampleProbs;
        this.m_trainingPathProb = BigDecimal.ZERO;
    }

    public SimulationResult(BigDecimal _estimate, BigDecimal _var, BigDecimal _ciWidth, CILevel _cilevel, int _hits, int _samples, BigDecimal[] _sampleProbs, BigDecimal _trainingPathProb){
        this.m_hits = _hits;
        this.m_noSamples = _samples;
        this.m_estimate = _estimate;
        this.m_variance = _var;
        this.ciLevel = _cilevel;
        this.m_ciWidth = _ciWidth;
        this.m_sampleProbs = _sampleProbs;
        this.m_trainingPathProb = _trainingPathProb;
    }

    public int getNoSamples(){ return this.m_noSamples; }
    public int getHits(){ return this.m_hits; }
    public BigDecimal getEstimate(){ return this.m_estimate; }
    public BigDecimal getVariance(){ return this.m_variance; }
    public CILevel getCiLevel(){ return this.ciLevel; }
    public BigDecimal getCiWidth(){ return this.m_ciWidth; }
    public BigDecimal[] getSampleProbs(){ return this.m_sampleProbs; }
    public BigDecimal getTrainingPathProb(){ return this.m_trainingPathProb; }
    public void setTrainingPathProb(BigDecimal _trainingPathProb){
        this.m_trainingPathProb = _trainingPathProb;
    }

    public boolean isWithinCi(BigDecimal _estimator) {
        return _estimator.compareTo(getEstimate().subtract(getCiWidth())) > -1 || _estimator.compareTo(getEstimate().add(getCiWidth())) < 1;
    }

    public String toCsvLine(){
        StringBuilder out = new StringBuilder();
        out.append(this.getEstimate() + ";");
        out.append(this.getHits() + ";");
        out.append(this.getVariance() + ";");
        if (this.getEstimate().compareTo(BigDecimal.ZERO) < 1 ) {
            out.append("-1").append(";");
        } else {
            out.append(BigDecimalUtil.bigSqrt(this.getVariance()).divide(this.getEstimate(), MathContext.DECIMAL128)).append(";");
        }
        out.append(this.getCiWidth()).append(";");
        out.append(this.getEstimate().subtract(this.getCiWidth()).toEngineeringString() + ";"
                + this.getEstimate().add(this.getCiWidth()).toEngineeringString() + ";");
        out.append(this.getTrainingPathProb() + ";");
        for (BigDecimal sampledP : this.getSampleProbs()){
            out.append(sampledP.toEngineeringString() + ";");
        }

        out.append("\n");
        return out.toString();
    }
}
