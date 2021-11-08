package de.ovgu.cse.montecarlosimulator.res.sampling;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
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

    //CILevel ciLevel;
    BigDecimal m_ciWidth;
    BigDecimal m_ciWidth01;
    List<BigDecimal> m_sampleProbs;
    BigDecimal m_trainingPathProb;

    public SimulationResult(BigDecimal _estimate, BigDecimal _var, BigDecimal _ciWidth, BigDecimal _ciWidth01, CILevel _cilevel, int _hits, int _samples, List<BigDecimal> _sampleProbs){
        this.m_hits = _hits;
        this.m_noSamples = _samples;
        this.m_estimate = _estimate;
        this.m_variance = _var;
        //this.ciLevel = _cilevel;
        this.m_ciWidth = _ciWidth;
        this.m_ciWidth01 = _ciWidth01;
        this.m_sampleProbs = _sampleProbs;
        this.m_trainingPathProb = BigDecimal.ZERO;
    }

    public SimulationResult(BigDecimal _estimate, BigDecimal _var, BigDecimal _ciWidth, BigDecimal _ciWidth01,CILevel _cilevel, int _hits, int _samples, List<BigDecimal> _sampleProbs, BigDecimal _trainingPathProb){
        this.m_hits = _hits;
        this.m_noSamples = _samples;
        this.m_estimate = _estimate;
        this.m_variance = _var;
        //this.ciLevel = _cilevel;
        this.m_ciWidth01 = _ciWidth01;
        this.m_ciWidth = _ciWidth;
        this.m_sampleProbs = _sampleProbs;
        this.m_trainingPathProb = _trainingPathProb;
    }

    public int getNoSamples(){ return m_noSamples; }
    public int getHits(){ return m_hits; }
    public BigDecimal getEstimate(){ return m_estimate; }
    public BigDecimal getVariance(){ return m_variance; }
    //public CILevel getCiLevel(){ return ciLevel; }
    public BigDecimal getCiWidth(){ return m_ciWidth; }
    public BigDecimal getCiWidth01(){ return m_ciWidth01; }
    public List<BigDecimal> getSampleProbs(){ return m_sampleProbs; }
    public BigDecimal getTrainingPathProb(){ return m_trainingPathProb; }
    public void setTrainingPathProb(BigDecimal _trainingPathProb){
        m_trainingPathProb = _trainingPathProb;
    }


    public void setSampleProbs(List<BigDecimal> _sampleP) {
        this.m_sampleProbs = _sampleP;
    }

    public boolean isWithinCi(BigDecimal _estimator) {
        return _estimator.compareTo(getEstimate().subtract(getCiWidth())) > -1 || _estimator.compareTo(getEstimate().add(getCiWidth())) < 1;
    }

    public String toCsvLine(){
        StringBuilder out = new StringBuilder();
        out.append(getEstimate().setScale(32, RoundingMode.HALF_DOWN) + ";");
        out.append(getHits() + ";");
        out.append(getNoSamples() + ";");
        out.append(getVariance().setScale(32, RoundingMode.HALF_DOWN) + ";");
        if (getEstimate().compareTo(BigDecimal.ZERO) < 1 ) {
            out.append("-1").append(";");
        } else {
            out.append((getVariance().abs().sqrt(MathContext.DECIMAL128)).divide(getEstimate(),  32, RoundingMode.HALF_DOWN)).append(";");
        }
        out.append(getCiWidth().setScale(32, RoundingMode.HALF_DOWN)).append(";");
        out.append(getEstimate().subtract(getCiWidth()).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + ";"
                + getEstimate().add(getCiWidth()).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + ";");

        out.append(getCiWidth01().setScale(32, RoundingMode.HALF_DOWN)).append(";");
        out.append(getEstimate().subtract(getCiWidth01()).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + ";"
                           + getEstimate().add(getCiWidth01()).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + ";");

//        out.append(getTrainingPathProb().setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + ";");

//        for (BigDecimal sampledP : getSampleProbs()){
//            out.append(sampledP.toEngineeringString()).append(";");
//        }

        return out.toString();
    }

    public String toString(){
        return this.toCsvLine();
    }
}
