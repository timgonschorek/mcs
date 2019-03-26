package de.ovgu.cse.montecarlosimulator.sampling;

import java.math.BigDecimal;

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

    public SamplingResult(final BigDecimal probRatio, final BigDecimal varRatio, final int [][] stateVal){
        this.m_probRatio = probRatio;
        this.m_varRatio = varRatio;
        this.m_stateVal = stateVal;
    }

    public SamplingResult(final BigDecimal probRatio, final BigDecimal varRatio, final BigDecimal prob){
        this.m_probRatio = probRatio;
        this.m_varRatio = varRatio;
        this.m_prob = prob;
    }

    public BigDecimal getProbRatio(){
        return this.m_probRatio;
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
