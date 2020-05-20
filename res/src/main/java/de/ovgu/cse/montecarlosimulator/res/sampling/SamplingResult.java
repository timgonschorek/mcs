package de.ovgu.cse.montecarlosimulator.res.sampling;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * \brief Represents all for the evaluation required results of a single sapling simulation run.
 *
 * @author Tim Gonschorek
 */
public class SamplingResult {
    /** variable for the ratio on a sampled path used for the calculation of the estimation - P/\tilde{P} */
    private BigDecimal m_probRatio;
    /** variable for the ratio on a sampled path used for the calculation of the variance - P^2/\tilde{P} */
    private BigDecimal m_varRatio;
    /** array containing the valuations of the state variables - dimension one is the index of the variables and
     *  dimension two is the index of the step on the path
     */
    private int [][] m_stateVal;

    private BigDecimal m_prob;

    public SamplingResult(final BigDecimal _probRatio, final BigDecimal _varRatio, final int [][] _stateVal){
        this.m_probRatio = _probRatio;
        this.m_varRatio = _varRatio;
        this.m_stateVal = _stateVal;
    }

    public SamplingResult(final BigDecimal _probRatio, final BigDecimal _varRatio, final BigDecimal _prob){
        this.m_probRatio = _probRatio;
        this.m_varRatio = _varRatio;
        this.m_prob = _prob;

//        System.out.println(_probRatio.setScale(64, RoundingMode.HALF_EVEN) + " + " + _prob.setScale(64, RoundingMode.HALF_EVEN));

    }

    public BigDecimal getProbRatio(){
        return this.m_probRatio;
    }

    public BigDecimal getVarProbRatio(){
        if (this.m_prob.compareTo(BigDecimal.ZERO) < 1) {
            return BigDecimal.ZERO;
        } else {
            return this.getProbRatio();
        }
    }
//    public BigDecimal getVarRatio(){
//        return this.m_varRatio;
//    }

    public int[][] getStatVals(){
        return this.m_stateVal;
    }
    public BigDecimal getProb(){return this.m_prob;}

    public void setStateVal(int[][] _stateVals){
        this.m_stateVal = _stateVals;
    }
}
