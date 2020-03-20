package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

public class AdaMax implements IOptimizer {
    /*** AdaMax params */
    BigDecimal m_alpha, m_beta1, m_beta1Pow, m_beta2;

    /*** problem specific values */
    BigDecimal m_probWeight, m_minBorder, m_maxBorder;
    List<BigDecimal> m_originProb;
    List<Integer> m_dist;
    List<int[]> m_witnessPaths;
    BigDecimal[] m_relPathProbWeights;
    BigDecimal m_convergenceEpsilon;
    GoalVarFuncDefinition m_goalVarFuncDefinition;
    boolean m_verbosity;

    public AdaMax(BigDecimal _alpha, BigDecimal _beta1, BigDecimal _beta2, BigDecimal _probWeight, BigDecimal _minBorder,
                  List<BigDecimal> _originProb, List<Integer> _dist, List<int[]> _witnessPaths, BigDecimal[] _relPathProbWeights,
                  BigDecimal _convergenceEpsilon, GoalVarFuncDefinition _gvfd, boolean _v){
        this.m_alpha =_alpha;
        this.m_beta1 =  _beta1;
        this.m_beta1Pow = BigDecimal.ONE;
        this.m_beta2 = _beta2;

        this.m_probWeight = _probWeight;
        this.m_minBorder = _minBorder;
        this.m_maxBorder = BigDecimal.ONE.subtract(m_minBorder);
        this.m_originProb = _originProb;
        this.m_dist = _dist;
        this.m_witnessPaths = _witnessPaths;
        this.m_relPathProbWeights = _relPathProbWeights;
        this.m_convergenceEpsilon = _convergenceEpsilon;
        this.m_goalVarFuncDefinition = _gvfd;
        this.m_verbosity = _v;
    }

    @Override
    public BigDecimal optimize(List<BigDecimal> _pNew, int _maxItCnt) {
        int t = 0;
        int size = _pNew.size();
        ArrayList<BigDecimal> m = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        ArrayList<BigDecimal> u = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        BigDecimal[] g = new BigDecimal[size];
        List<BigDecimal>  pLst = new ArrayList<>(_pNew);
        BigDecimal oneMinBeta1 = BigDecimal.ONE.subtract(m_beta1);
        ArrayList<BigDecimal> updateVal = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        BigDecimal updateSum = BigDecimal.ZERO;
        BigDecimal alphaDivBeta1Pow;
        BigDecimal lstFunValue;
        BigDecimal newFunValue = m_goalVarFuncDefinition.funVariance(m_originProb, _pNew, m_witnessPaths, m_relPathProbWeights);
        LinkedList<BigDecimal> lastRndNo = new LinkedList<>();

        do{
            lstFunValue = newFunValue;
            t++;
            m_beta1Pow = m_beta1Pow.multiply(m_beta1);
            alphaDivBeta1Pow = m_alpha.divide(BigDecimal.ONE.subtract(m_beta1Pow), 32, RoundingMode.HALF_DOWN);
            g = m_goalVarFuncDefinition.dfunVariance(m_originProb, _pNew, m_witnessPaths, m_dist, m_relPathProbWeights);

            int probPtr = 0;
            for (int distPtr = 0; distPtr < size; distPtr++) {
                //update m
                BigDecimal mLst = m.get(distPtr);
                m.set(distPtr, m_beta1.multiply(mLst).add(oneMinBeta1.multiply(g[distPtr])));

                //update u
                BigDecimal maxCandidate = m_beta2.multiply(u.get(distPtr));
                BigDecimal gAbs = g[distPtr].abs();
                u.set(distPtr, maxCandidate.compareTo(gAbs) > 0 ? maxCandidate : gAbs);
                if(u.get(distPtr).compareTo(BigDecimal.ZERO) != 0) {
                    updateVal.set(distPtr, calcNormProbOffset(alphaDivBeta1Pow.multiply(m.get(distPtr).divide(u.get(distPtr), 64, RoundingMode.HALF_DOWN)).negate(), _pNew.get(distPtr)));
                }else{
                    updateVal.set(distPtr, BigDecimal.ZERO);
                }
                updateSum = updateSum.add(updateVal.get(distPtr));
                // search for a change in the distribution id so we cover one distribution
                if ((distPtr + 1 < m_dist.size()) && m_dist.get(distPtr) == m_dist.get(distPtr + 1)) {
                    continue;
                }
                // found end of a distribution
                for (; probPtr < distPtr + 1; probPtr++) {
                    //normalize all transition probabilities of the particular distribution
                    if(updateSum.compareTo(BigDecimal.ZERO) != 0) {
                        _pNew.set(probPtr, updateVal.get(probPtr).divide(updateSum, 64, RoundingMode.HALF_DOWN));
                    }
                }
                updateSum = BigDecimal.ZERO;
            }
            newFunValue = m_goalVarFuncDefinition.funVariance(m_originProb, _pNew, m_witnessPaths, m_relPathProbWeights);
//            for (BigDecimal t_prob : updateVal) {
//                System.out.print(t_prob.setScale(9, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
//            }
//            System.out.println();
//            for (BigDecimal t_prob : _pNew) {
//                System.out.print(t_prob.setScale(9, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
//            }
//            System.out.println(newFunValue.setScale(128, RoundingMode.HALF_DOWN).stripTrailingZeros().toEngineeringString() + "\n");
            if(m_verbosity) {
                if (_maxItCnt % 1000 == 0) {
                    System.out.println(_maxItCnt);
                    System.out.println(newFunValue.setScale(64, RoundingMode.HALF_DOWN).stripTrailingZeros().toEngineeringString() + "\n");
                }
            }
        }while (lstFunValue.subtract(newFunValue, MathContext.DECIMAL64).abs(MathContext.DECIMAL64).compareTo(m_convergenceEpsilon) > 0 && (--_maxItCnt) >= 0);

        return newFunValue;
    }

    private BigDecimal calcNormProbOffset(BigDecimal _offset, BigDecimal _p) {
        BigDecimal tmpProb = _p.add(_offset);

        // if the probability is less than ZERO, we go to the right with even numbers and to the left with odd numbers
        if (tmpProb.compareTo(BigDecimal.ZERO) <= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ONE.subtract(tmpProb);
            }else{ //even number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ZERO.add(tmpProb);
            }
            // if the probability is greater than ONE, we go to the right with odd numbers and to the left with even numbers
        } else if (tmpProb.compareTo(BigDecimal.ONE) >= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ZERO.add(tmpProb);
            }else{ //even number
                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = BigDecimal.ONE.subtract(tmpProb);
            }
        }  else { //if we don't have to manipulate the offset result save the last comparison
            return tmpProb;
        }

        //check whether we are between ONE\ZERO and the borders, i.e., outside the borders
        if (tmpProb.compareTo(m_minBorder) <= 0) {
            return m_minBorder;
        } else if (tmpProb.compareTo(m_maxBorder) >= 0) {
            return m_maxBorder;
        } else{
            return tmpProb;
        }
    }
}
