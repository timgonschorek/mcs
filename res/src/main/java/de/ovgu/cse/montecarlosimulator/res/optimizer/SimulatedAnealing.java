package de.ovgu.cse.montecarlosimulator.res.optimizer;

import org.apache.commons.lang3.time.StopWatch;
import org.apache.commons.math3.distribution.NormalDistribution;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class SimulatedAnealing implements IOptimizer{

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
    private BigDecimal m_decayRate = new BigDecimal("0.999");
    private BigDecimal m_decayRatePow = BigDecimal.ONE;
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
    private List<BigDecimal> m_originProb;

    /**
     * The witness paths used for the calculation of the heuristic function. Note: These paths are generated before the
     * actual simulation step and do only depend on the qualitative structure of the system model.
     */
    private List<int[]> m_witnessPaths;

    /**
     * Array containing the relative path weights normalised around the highest path probability.
     */
    private BigDecimal[] m_relPathProbWeights;

    private List<Integer> m_dist;

    private int m_ptrHighestProbPath;

    private GoalVarFuncDefinition m_gvfd;

    private BigDecimal m_exp = new BigDecimal(Double.toString(Math.exp(1)));

    /**
     * @param _probWeight
     * @param _minBorder
     * @param _originProb
     * @param _witnessPaths
     * @param _relPathProbWeights
     */
    public SimulatedAnealing(BigDecimal _probWeight, BigDecimal _minBorder, List<BigDecimal> _originProb,
                             List<Integer> _dist, List<int[]> _witnessPaths, BigDecimal[] _relPathProbWeights,
                             int _ptrHighestProbPath, GoalVarFuncDefinition _gvfd) {
        //this.m_annealingTemp = _probWeight.divide(new BigDecimal(Math.log((double)1/0.9))); ==> 0.10536
        this.m_annealingTemp = new BigDecimal("10e-24");//_probWeight.divide(new BigDecimal("0.10536"), MathContext.DECIMAL128);
        this.m_nd = new NormalDistribution(0, 0.01);
        this.m_minBorder = _minBorder;
        this.m_maxBorder = BigDecimal.ONE.subtract(_minBorder);
        this.m_its = 0;
        this.m_rnd = new Random();
        this.m_originProb = _originProb;
        this.m_witnessPaths = _witnessPaths;
        this.m_relPathProbWeights = _relPathProbWeights;
        this.m_dist = _dist;
        this.m_ptrHighestProbPath = _ptrHighestProbPath;
        this.m_relPathProbWeights[this.m_ptrHighestProbPath] =
                this.m_relPathProbWeights[this.m_ptrHighestProbPath].multiply(new BigDecimal("0.1"));
        this.m_gvfd = _gvfd;
    }

    private void coolingTmp() {
        this.m_annealingTemp = this.m_annealingTemp.divide(new BigDecimal(Math.log(2.72 + m_its)), 128, RoundingMode.HALF_UP);
        m_decayRatePow = m_decayRatePow.multiply(m_decayRate);
    }

    /**
     * This is the main function responsible for the annealing simulation.
     *
     * @param _pNew
     * @param _maxItCnt
     * @return
     */
    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        int probPtr = 0;
        int cntAnnSteo = 0;
        BigDecimal[] tempProb = new BigDecimal[m_originProb.size()];
        m_originProb.toArray(tempProb);
        //find the current optimal function value
        //BigDecimal optimalFctVal = new BigDecimal("1e200");
        OptiFctValue optimalFctVal = new OptiFctValue(new BigDecimal("1e200"), tempProb);
        //sum used for projecting the transition probabilities of all transitions of one distribution in the plane
        // where they sum up to one
        BigDecimal probOffsetSum = BigDecimal.ZERO;
        BigDecimal tmpLstRnd = BigDecimal.ZERO;
        LinkedList<BigDecimal> lastRndNo = new LinkedList<>();
        StopWatch m_watch = new StopWatch();
        m_watch.start();
        long runTime = m_watch.getTime(TimeUnit.MILLISECONDS);
        BigDecimal minTemp = new BigDecimal("5e-25");
        boolean fstRound = true;
        while (m_annealingTemp.compareTo(minTemp) > 0) {
            if(++cntAnnSteo % 100 ==0) {
                System.out.println("Annealing Step " + cntAnnSteo + " - runtime: " + String.format("%d ms", m_watch.getTime(TimeUnit.MILLISECONDS) - runTime) + " - annealing temp: " + m_annealingTemp.stripTrailingZeros().toEngineeringString());
                runTime = m_watch.getTime(TimeUnit.MILLISECONDS);
            }
            for (int i = 0; i < _maxItCnt; i++) {
                //build the gaussian cloud around the current probability vector
                for (int distPtr = 0; distPtr < m_dist.size(); distPtr++) {
                    //computes the new variable value relative to the generated random number
                    lastRndNo.add(calcNormProbOffset(new BigDecimal(Double.toString(m_nd.sample())), tempProb[distPtr]));
                    probOffsetSum = probOffsetSum.add(lastRndNo.getLast());
                    // search for a change in the distribution id so we cover one distribution
                    if ((distPtr + 1 < m_dist.size()) && m_dist.get(distPtr).equals(m_dist.get(distPtr + 1))) {
                        continue;
                    }
                    // found end of a distribution
                    for (; probPtr < distPtr + 1; probPtr++) {
                        tmpLstRnd = lastRndNo.pop();
                        //normalize all transition probabilities of the particular distribution
                        tempProb[probPtr] = tmpLstRnd.divide(probOffsetSum, 64, RoundingMode.HALF_UP);
                    }
                    probOffsetSum = BigDecimal.ZERO;
                }
                probPtr = 0;
                // check if we update the solution
                if (askUpdateValue(tempProb, optimalFctVal)) {
                    //_pNew.clear();
                    for (int k=0; k < _pNew.length; k++){
                        _pNew[k] = tempProb[k];
                    }

//                    _pNew.addAll(tempProb);
                }
            }
            if (fstRound){
                this.m_annealingTemp = optimalFctVal.m_globalMinFctVal.multiply(BigDecimal.TEN);
                minTemp = optimalFctVal.m_globalMinFctVal.multiply(new BigDecimal("0.5"));
                fstRound = false;
                System.out.println("Initial Annealing Temp: " + m_annealingTemp.stripTrailingZeros().toEngineeringString());
            }
            coolingTmp();
        }

        optimalFctVal.setProbs(_pNew);
        System.out.println(optimalFctVal.toString());
        return optimalFctVal.getFctVal();
    }

    private boolean askUpdateValue(BigDecimal[] _tmpProbNew, OptiFctValue _minFctVal) {

        BigDecimal[] tmpOriginProb = new BigDecimal[m_originProb.size()];
        BigDecimal[] tmpNewProb = _tmpProbNew;

        BigDecimal tmpFctVal = this.m_gvfd.funVariance(tmpOriginProb, tmpNewProb, m_witnessPaths);
//        System.out.println(_minFctVal.setScale(32, RoundingMode.HALF_DOWN).stripTrailingZeros().toEngineeringString());

        if (_minFctVal.isNewValLowerAndUpdate(tmpFctVal, _tmpProbNew)){// && PathHelper.calcPathWeight(m_witnessPaths.get(m_ptrHighestProbPath), _tmpProbNew).compareTo(m_relPathProbWeights[m_ptrHighestProbPath]) > -1) {

            System.out.print("Min\n");
//            for (BigDecimal t_prob : _tmpProbNew) {
//                System.out.print(t_prob.setScale(64, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
//            }
            System.out.println(tmpFctVal.setScale(512, RoundingMode.HALF_DOWN).stripTrailingZeros().toEngineeringString() + "\n");
            //TODO: extra class to hold the value!!!
            return true;
        } else if (m_rnd.nextDouble() < Math.exp(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(m_annealingTemp, 512, RoundingMode.HALF_UP).doubleValue())){// && PathHelper.calcPathWeight(m_witnessPaths.get(m_ptrHighestProbPath), _tmpProbNew).compareTo(this.m_relPathProbWeights[m_ptrHighestProbPath]) > -1) {
//            System.out.println(tmpFctVal);
//            System.out.println(_minFctVal.getFctVal());
//            System.out.println(tmpFctVal.subtract(_minFctVal.getFctVal()).negate());
//            System.out.println(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(_minFctVal.getFctVal(),MathContext.DECIMAL128));
//            System.out.println(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(m_annealingTemp, MathContext.DECIMAL128));
//            System.out.println(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue());
//            System.out.println(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(_minFctVal.getFctVal(),MathContext.DECIMAL128).divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue());
//            System.out.println(Math.exp(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue()));
//            System.out.println(Math.exp(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(_minFctVal.getFctVal(),MathContext.DECIMAL128).divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue()));
//
//            System.out.println("e^x = " + Math.exp(tmpFctVal.subtract(_minFctVal.getFctVal()).negate().divide(m_annealingTemp, MathContext.DECIMAL128).doubleValue()));
            _minFctVal.setFctVal(tmpFctVal);
            System.out.print("Prob\n");
//            for (BigDecimal t_prob : _tmpProbNew) {
//                System.out.print(t_prob.setScale(64, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
//            }
//            System.out.println();
            System.out.println(tmpFctVal.setScale(512, RoundingMode.HALF_UP).stripTrailingZeros().toEngineeringString());
            System.out.println(m_annealingTemp.stripTrailingZeros().toEngineeringString() + "\n");

            return true;
        } else {
            return false;
        }
    }

    /**
     * \brief adds the offset to the current probability
     *
     * This method computes the new probability vector by adding the value of _offset to the current probability _p. Thereby
     * it ensures that the boundaries are not violated. After the offset is generated we check whether we are within the
     * borders. If not, we bounce the probability back at the borders regarding the value and direction.
     *
     * @param _offset   value to be added to the current probability
     * @param _p    current probability
     * @return  new probability within min and max borders regarding the offset
     */
    private BigDecimal calcNormProbOffset(BigDecimal _offset, BigDecimal _p) {
       // BigDecimal tmpProb = _p.add(_offset.multiply(m_decayRatePow));
        BigDecimal tmpProb = _p.add(_offset);

//        // if the probability is less than ZERO, we go to the right with even numbers and to the left with odd numbers
//        if (tmpProb.compareTo(BigDecimal.ZERO) <= 0) {
//            if((tmpProb.intValue() & 1) == 1){ //odd number
//                tmpProb = MathHelper.getDigits(tmpProb);
//                tmpProb = BigDecimal.ONE.subtract(tmpProb);
//            }else{ //even number
//                tmpProb = MathHelper.getDigits(tmpProb);
//                tmpProb = BigDecimal.ZERO.add(tmpProb);
//            }
//        // if the probability is greater than ONE, we go to the right with odd numbers and to the left with even numbers
//        } else if (tmpProb.compareTo(BigDecimal.ONE) >= 0) {
//            if((tmpProb.intValue() & 1) == 1){ //odd number
//                tmpProb = MathHelper.getDigits(tmpProb);
//                tmpProb = BigDecimal.ZERO.add(tmpProb);
//            }else{ //even number
//                tmpProb = MathHelper.getDigits(tmpProb);
//                tmpProb = BigDecimal.ONE.subtract(tmpProb);
//            }
//        }  else { //if we don't have to manipulate the offset result save the last comparison
//            return tmpProb;
//        }

        //check whether we are between ONE\ZERO and the borders, i.e., outside the borders
        if (tmpProb.compareTo(m_minBorder) <= 0) {
            return m_minBorder;
        } else if (tmpProb.compareTo(m_maxBorder) >= 0) {
            return m_maxBorder;
        } else{
            return tmpProb;
        }
    }


    private class OptiFctValue{
        BigDecimal m_fctVal;
        BigDecimal m_globalMinFctVal;
        BigDecimal[] m_globalMinProbs;

        private OptiFctValue(){/* do not use...*/ }

        public OptiFctValue(BigDecimal _val, BigDecimal[] _probs){
            this.m_fctVal = _val;
            this.m_globalMinFctVal = _val;
            this.m_globalMinProbs = _probs.clone();
        }

        public boolean isNewValLowerAndUpdate(BigDecimal _val, BigDecimal[] _ps) {
            if (this.m_fctVal.compareTo(_val) > 0) {
                setFctVal(_val);
                if (m_globalMinFctVal.compareTo(_val) > 0) {
                    updateGlobFctVal(_val, _ps);
                }
                return true;
            } else {
                return false;
            }
        }

        public void setFctVal(BigDecimal _val){
            m_fctVal = _val;
        }

        public void updateGlobFctVal(BigDecimal _val, BigDecimal[] _probs){
            m_globalMinFctVal = _val;
            this.m_globalMinProbs = _probs.clone();
        }

        public BigDecimal getFctVal(){
            return this.m_fctVal;
        }

        public void setProbs(BigDecimal[] _probArray){
            for (int k=0; k < _probArray.length; k++){
                _probArray[k] = m_globalMinProbs[k];
            }
        }

        public String toString(){
            String ret = "global min fct val: " + m_globalMinFctVal.setScale(512).stripTrailingZeros() + " - ";
            for (BigDecimal t_prob : m_globalMinProbs) {
                ret = ret + (t_prob.setScale(64, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
            }
            ret = ret + "\n";
            return ret;
        }
    }

}
