package de.ovgu.cse.montecarlosimulator.optimizer;

import org.apache.commons.math3.distribution.NormalDistribution;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class SimulatedAnealing {

    //outer loop cooling down

    //inner loop => searching for new solutions

    //have a global temperature
    private BigDecimal m_annealingTemp;
    /**
     * A global random number generator for the norma distribution
     */
    private NormalDistribution m_nd;
    private Random m_rnd;
    //min border for the prob optimization
    private BigDecimal m_minBorder;
    //max border for the prob optimization
    private BigDecimal m_maxBorder;

    /**
     * Counts the iterations of the global optimization, i.e., the number {@link #optimize} is called. This value is
     * used for the cooling down computation of the annealing temperature.
     *
     * @see #coolingTmp()
     */
    private int m_its;

    /**
     * Represents the original probability distribution of the rare event process.
     */
    private BigDecimal[] m_originProb;

    /**
     * The witness paths used for the calculation of the heuristic function. Note: These paths are generated before the
     * actual simulation step and do only depend on the qualitative structure of the system model.
     */
    private List<int[]> m_witnessPaths;

    /**
     * Array containing the relative path weights normalised around the highest path probability.
     */
    private BigDecimal[] m_relPathProbWeights;

    private int[] m_dist;

    /**
     *
     * @param _probWeight
     * @param _minBorder
     * @param _originProb
     * @param _witnessPaths
     * @param _relPathProbWeights
     */
    public SimulatedAnealing(BigDecimal _probWeight, BigDecimal _minBorder, BigDecimal[] _originProb, int[] _dist, List<int[]> _witnessPaths, BigDecimal[] _relPathProbWeights){
        //this.m_annealingTemp = _probWeight.divide(new BigDecimal(Math.log((double)1/0.9))); //TODO ausrechnen!!! ==> 0.10536
        this.m_annealingTemp = _probWeight.divide(new BigDecimal("0.10536"),MathContext.DECIMAL128);
        this.m_nd = new NormalDistribution(0, 0.1);
        this.m_minBorder = _minBorder;
        this.m_maxBorder = BigDecimal.ONE.subtract(_minBorder);
        this.m_its = 0;
        this.m_rnd = new Random();
        this.m_originProb = _originProb;
        this.m_witnessPaths = _witnessPaths;
        this.m_relPathProbWeights = _relPathProbWeights;
        this.m_dist = _dist;
    }

    private void coolingTmp(){
        this.m_annealingTemp = this.m_annealingTemp.divide(new BigDecimal(Math.log(2.72 + m_its)), MathContext.DECIMAL128);
    }

    /**
     *
     * @param _pNew
     * @param _maxItCnt
     * @return
     */
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        int probPtr = 0;
        BigDecimal[] tempProb = this.m_originProb.clone();
        //find the current optimal function value
        BigDecimal optimalFctVal = GoalVarFuncDefinition.funVariance(this.m_originProb, _pNew, this.m_witnessPaths, this.m_relPathProbWeights);
        BigDecimal probOffsetSum = BigDecimal.ZERO;
        LinkedList<BigDecimal> lastRndNo = new LinkedList<>();
        while (this.m_annealingTemp.compareTo(new BigDecimal("5e-15")) > 0){
            for (int i = 0; i < _maxItCnt; i++) {
                //build the gaussian cloud around the current probability vector
                for (int distPtr = 0; distPtr < this.m_dist.length; distPtr++) {
                    lastRndNo.add(calcNormProbOffset(new BigDecimal(Double.toString(m_nd.sample())), _pNew[distPtr]));
                    probOffsetSum = probOffsetSum.add(lastRndNo.getLast());
                    // search for a change in the distribution id so we cover one distribution
                    if ((distPtr + 1 < this.m_dist.length) && this.m_dist[distPtr] == this.m_dist[distPtr + 1]) {
                        continue;
                    }
                    // found end of a distribution
                    for (; probPtr < distPtr + 1; probPtr++) {
                        BigDecimal tmpLstRnd = lastRndNo.pop();
                        System.out.println(tmpLstRnd.subtract(probOffsetSum.divide(new BigDecimal("2"), MathContext.DECIMAL128)));
                        System.out.println(_pNew[probPtr]);
                        //                    tempProb[probPtr] = _pNew[probPtr].add(tmpLstRnd.subtract(probOffsetSum.divide(new BigDecimal("2"), MathContext.DECIMAL128)));
                        tempProb[probPtr] = calcNormProbOffset(tmpLstRnd.subtract(probOffsetSum.divide(new BigDecimal("2"), MathContext.DECIMAL128)), _pNew[probPtr]);
                        System.out.println("p" + probPtr + ": " + tempProb[probPtr].toString());
                    }
                    if (askUpdateValue(tempProb, optimalFctVal)) {
                        _pNew = tempProb;
                    }
                    probOffsetSum = BigDecimal.ZERO;
                }
            }
            coolingTmp();
        }
        return optimalFctVal;
    }

    private boolean askUpdateValue(BigDecimal[] _tmpProbNew, BigDecimal _minFctVal) {
        BigDecimal tmpFctVal = GoalVarFuncDefinition.funVariance(this.m_originProb, _tmpProbNew, this.m_witnessPaths, this.m_relPathProbWeights);
        if(tmpFctVal.compareTo(_minFctVal) < 0){
            _minFctVal = tmpFctVal;
            return true;
        }else if(m_rnd.nextDouble() < Math.exp(tmpFctVal.subtract(_minFctVal).negate().divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue())){
            _minFctVal = tmpFctVal;
            return true;
        }else{
            return false;
        }
    }

    private BigDecimal calcNormProbOffset(BigDecimal _offset, BigDecimal _p){
        BigDecimal tmpProb = _p.add(_offset);
//        System.out.println(tmpProb.toEngineeringString());
        if(tmpProb.compareTo(m_minBorder) <= 0){
            return m_minBorder;
        }else if (tmpProb.compareTo(m_maxBorder) >= 0){
            return m_maxBorder;
        }else {
            return tmpProb;
        }
    }
}
