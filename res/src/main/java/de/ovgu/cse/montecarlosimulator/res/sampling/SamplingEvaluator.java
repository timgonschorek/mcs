package de.ovgu.cse.montecarlosimulator.res.sampling;

import org.apache.commons.math3.distribution.NormalDistribution;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;


/**
 * \brief This class implements the main methods for evaluating the results of a sampling process.
 *
 * The scope of this class is to implement the main methods for evaluating the sampling. This includes the computation
 * of:
 *  - mean of the sampling results as point estimator
 *  - variance of the sampling
 *  - confidence interval
 *
 * Therefore, this class collects all <code>SamplingResults</code> from a sampling run.
 */
public class SamplingEvaluator {
    /** Holds all collected <code>SamplingResults</code> of a specific sampling run*/
    private ArrayList<SamplingResult> m_samplingResults;
    /** Sum variable for the calculated probability values of the sample paths */
    private BigDecimal m_acc_probRatio = new BigDecimal("0");
    /** Total number of processed sample paths */
    private int m_noResults = 0;
    /** Number of paths which modelled the specification under test */
    private int m_noHits;
    /** Save the processed results */
    private List<SamplingResult> m_results = new LinkedList<>();
    private CILevel ciLevel;

    private List<BigDecimal> m_samplingProbs;
    /**
     * \brief Constructor of the <code>SamplingEvaluator</code> class.
     */
    public SamplingEvaluator(List<BigDecimal> _sampledProbs){

        this.m_samplingResults = new ArrayList<>();
        this.m_samplingProbs = _sampledProbs;
    }

    /**
     * \brief safes a <code>SamplingResult</code> and evaluates whether it models the specification or not and counts
     *        results and whether it fulfills the spec
     * @param _result
     */
    public void addResult(SamplingResult _result){
        m_results.add(_result);
        m_noResults++;
        if (_result.getProb().compareTo(BigDecimal.ZERO) == 1){
            m_noHits++;
            m_acc_probRatio = m_acc_probRatio.add(_result.getProbRatio());
        }
    }

    /**
     * \brief Computes the probability with the available sampling results.
     * @return value of the actual probability of the sampling
     */
    public BigDecimal getProbability(){
        return m_acc_probRatio.divide(new BigDecimal(m_noResults), 1024, RoundingMode.HALF_UP);
    }

    /**
     * \brief computes the variance of the sampling results
     * @return  computed variance value
     */
    public BigDecimal getVariance(){
        BigDecimal var = BigDecimal.ZERO;
        BigDecimal estimate = getProbability();
        Iterator<SamplingResult> it = m_results.iterator();
        while( it.hasNext()){
            var = var.add(it.next().getVarProbRatio().subtract(estimate).pow(2));
        }

        return var.divide(new BigDecimal(m_noResults), 128, RoundingMode.HALF_DOWN);
    }


    /**
     * \brief Generates the overall evaluation of the amount of passed <code>SamplingResult</code> objects
     * @param _ciLevel confidence level for the computation of the confidence interval. It is passed as enum of type
     *                 <code>CILevel</code>.
     * @return  <code>SimulationResult</code> the represents the result of the total <code>SamplingResults</code> passed
     *          to <code>SamplingEvaluator</code> object.
     */
    public SimulationResult getSimResult(CILevel _ciLevel){
        ciLevel = _ciLevel;
        BigDecimal estimate = getProbability();
        BigDecimal var = getVariance();

        NormalDistribution nd = new NormalDistribution();
        BigDecimal sd = (var.abs()).sqrt(MathContext.DECIMAL128);

        double ci_level_half;
        switch (_ciLevel){
            case one:
                ci_level_half = .995;
                break;
            case five:
                ci_level_half = .975;
                break;
            case ten:
                ci_level_half = .95;
                break;
            default:
                throw new EnumConstantNotPresentException(CILevel.class, "The passed ci level is not " +
                        "available in this evaluation. Please refer to the documentation for information about the supported" +
                        " CI level.");
        }
        BigDecimal dInterval = sd.divide(new BigDecimal(Math.sqrt((double)this.m_noResults)), 128, RoundingMode.HALF_DOWN)
                                    .multiply(new BigDecimal(nd.inverseCumulativeProbability(ci_level_half)));
        BigDecimal dInterval01 = sd.divide(new BigDecimal(Math.sqrt((double)this.m_noResults)), 128, RoundingMode.HALF_DOWN)
                .multiply(new BigDecimal(nd.inverseCumulativeProbability(.995)));
        return new SimulationResult(estimate, var, dInterval, dInterval01, _ciLevel, m_noHits, m_noResults, m_samplingProbs);
    }

}
