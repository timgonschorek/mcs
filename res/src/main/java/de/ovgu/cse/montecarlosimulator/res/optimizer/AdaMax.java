package de.ovgu.cse.montecarlosimulator.res.optimizer;

import org.apache.commons.lang3.time.StopWatch;
import org.apache.commons.math3.util.Pair;
import org.apfloat.Apfloat;
import org.apfloat.ApfloatMath;
import org.eclipse.xtext.common.types.access.binary.BinaryClass;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.apache.commons.math3.util.FastMath.abs;

public class AdaMax implements IOptimizer {
    /*** AdaMax params */
    Apfloat m_alpha, m_beta1, m_beta1Pow, m_beta2;

    /*** problem specific values */
    Apfloat m_minBorder, m_maxBorder;
    Apfloat[] m_originProb;
    List<Integer> m_dist;
    List<int[]> m_witnessPaths;
    Apfloat[] m_relPathProbWeights;
    Apfloat m_convergenceEpsilon;
    GoalVarFuncDefinition m_goalVarFuncDefinition;
    boolean m_verbosity;

    public AdaMax(Apfloat _alpha, Apfloat _beta1, Apfloat _beta2, Apfloat _minBorder,
                  Apfloat[] _originProb, List<Integer> _dist, List<int[]> _witnessPaths,
                  Apfloat _convergenceEpsilon, GoalVarFuncDefinition _gvfd, boolean _v){
        this.m_alpha =_alpha;
        this.m_beta1 =  _beta1;
        this.m_beta1Pow = Apfloat.ONE;
        this.m_beta2 = _beta2;

        this.m_minBorder = _minBorder;
        this.m_maxBorder = Apfloat.ONE.subtract(m_minBorder);
        this.m_originProb = _originProb;
        this.m_dist = _dist;
        this.m_witnessPaths = _witnessPaths;
        this.m_convergenceEpsilon = _convergenceEpsilon;
        this.m_goalVarFuncDefinition = _gvfd;
        this.m_verbosity = _v;
    }
@Override
//    public BigDecimal optimize(List<BigDecimal> _pNew, int _maxItCnt) {
    public Apfloat optimize(Apfloat[] _pNew, int _maxItCnt) {
        int t = 0;
        int size = _pNew.length;
//        ArrayList<BigDecimal> m = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        Apfloat[] m = new Apfloat[_pNew.length];
        Collections.nCopies(_pNew.length, Apfloat.ZERO).toArray(m);
//        ArrayList<BigDecimal> u = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        Apfloat[] u =  new Apfloat[_pNew.length];
        Collections.nCopies(_pNew.length, Apfloat.ZERO).toArray(u);
        Apfloat[] g = new Apfloat[size];
        Apfloat oneMinBeta1 = Apfloat.ONE.subtract(m_beta1);
//        ArrayList<BigDecimal> updateVal = new ArrayList<>(Collections.nCopies(_pNew.size(), BigDecimal.ZERO));
        Apfloat[] updateVal = new Apfloat[_pNew.length];
        Collections.nCopies(_pNew.length, Apfloat.ZERO).toArray(updateVal);
        Apfloat alphaDivBeta1Pow;
        Apfloat lstFunValue;

        List<Pair<Integer,Integer>> distrib_cnt = new LinkedList<>();
        int distId = m_dist.get(0);
        int  lastPtrDist = 0;
        for (int i=1; i < m_dist.size(); i++) {
            if (m_dist.get(i) != distId) {
                distrib_cnt.add(Pair.create(Integer.valueOf(lastPtrDist), Integer.valueOf(i-1)));
                distId = m_dist.get(i);
                lastPtrDist = i;
            }
        }
        distrib_cnt.add(Pair.create(Integer.valueOf(lastPtrDist), Integer.valueOf(m_dist.size()-1)));

//        double lstFunValue;
        Apfloat newFunValue = m_goalVarFuncDefinition.funVariance(m_originProb, _pNew, m_witnessPaths);
//        double newFunValue = m_goalVarFuncDefinition.funVariance(m_originProb, _pNew, m_witnessPaths, m_relPathProbWeights);
        LinkedList<Apfloat> lastRndNo = new LinkedList<>();
        StopWatch watch = new StopWatch();
        watch.start();
        long stoptime = watch.getTime(TimeUnit.MILLISECONDS);
        do{
            lstFunValue = newFunValue;
            t++;
            m_beta1Pow = m_beta1Pow.multiply(m_beta1);
            alphaDivBeta1Pow = m_alpha.divide(Apfloat.ONE.subtract(m_beta1Pow));
            g = m_goalVarFuncDefinition.dfunVariance(m_originProb, _pNew, m_witnessPaths, distrib_cnt);

            Apfloat[] finalG = g;
            Apfloat finalAlphaDivBeta1Pow = alphaDivBeta1Pow;

            distrib_cnt.parallelStream().forEach(pair -> {
                Apfloat updateSum = Apfloat.ZERO;
                Apfloat mLst;
                Apfloat maxCandidate;
                Apfloat gAbs;
                //update m
                for (int distPtr = pair.getFirst(); distPtr <= pair.getSecond(); distPtr++) {

                    mLst = m[distPtr];
                    m[distPtr] = m_beta1.multiply(mLst).add(oneMinBeta1.multiply(finalG[distPtr]));

                    //update u
                    maxCandidate = m_beta2.multiply(u[distPtr]);
                    gAbs = ApfloatMath.abs(finalG[distPtr]);
                    u[distPtr] = (maxCandidate.compareTo(gAbs) > 0 ? maxCandidate : gAbs);
                    if (u[distPtr].compareTo(Apfloat.ZERO) != 0) {
                        updateVal[distPtr] = calcNormProbOffset(finalAlphaDivBeta1Pow.multiply(m[distPtr].divide(u[distPtr])).negate(), _pNew[distPtr]);
                    } else {
                        updateVal[distPtr] = Apfloat.ZERO;
                    }
                    updateSum = updateSum.add(updateVal[distPtr]);
                    // search for a change in the distribution id so we cover one distribution
                }
                // found end of a distribution
                for (int distPtr = pair.getFirst(); distPtr <= pair.getSecond(); distPtr++) { //normalize all transition probabilities of the particular distribution
                    if(updateSum.compareTo(Apfloat.ZERO) != 0) {
                        _pNew[distPtr] = updateVal[distPtr].divide(updateSum);
                    }
                }
            });
            newFunValue = m_goalVarFuncDefinition.funVariance(m_originProb, _pNew, m_witnessPaths);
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
//                    System.out.println(newFunValue.setScale(64, RoundingMode.HALF_DOWN).stripTrailingZeros().toEngineeringString() + "\n");
                    System.out.println(String.format("%d ms", watch.getTime(TimeUnit.MILLISECONDS) - stoptime));
                    System.out.println(newFunValue+ "\n");
                    stoptime = watch.getTime(TimeUnit.MILLISECONDS);
                }
            }
//        }while (abs(lstFunValue - newFunValue) > 0.000000000000000000000000000000001d && (--_maxItCnt) >= 0);
        }while (ApfloatMath.abs(lstFunValue.subtract(newFunValue)).compareTo(m_convergenceEpsilon) > 0 && (--_maxItCnt) >= 0);

        return newFunValue;
    }

    private Apfloat calcNormProbOffset(Apfloat _offset, Apfloat _p) {
        Apfloat tmpProb = _p.add(_offset);

        // if the probability is less than ZERO, we go to the right with even numbers and to the left with odd numbers
        if (tmpProb.compareTo(Apfloat.ZERO) <= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
//                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = Apfloat.ONE.subtract(tmpProb.frac());
            }else{ //even number
//                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = tmpProb.frac();
            }
            // if the probability is greater than ONE, we go to the right with odd numbers and to the left with even numbers
        } else if (tmpProb.compareTo(Apfloat.ONE) >= 0) {
            if((tmpProb.intValue() & 1) == 1){ //odd number
//                tmpProb = tmpProb.frac();
                tmpProb = tmpProb.frac();
            }else{ //even number
//                tmpProb = MathHelper.getDigits(tmpProb);
                tmpProb = Apfloat.ONE.subtract(tmpProb.frac());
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
