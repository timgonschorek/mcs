package de.ovgu.cse.montecarlosimulator.res.optimizer;

import org.apache.commons.math3.util.Pair;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * This is a static class containing static function definitions for our probabilities minimization problem. The context
 * of the word funtion here indeed refers to the function that is aimed to be minimized, i.e., the variance function for
 * a set of hazard paths and the corresponding probability vector.
 */
public class GoalVarFuncDefinition {
    BigDecimal[] m_precalced_numerators;
    BigDecimal[] m_relPathWeigth;

    public GoalVarFuncDefinition(BigDecimal[] _p, List<int[]> _witnessPaths, BigDecimal[] _relPathWeigth) {
        m_precalced_numerators = new BigDecimal[_witnessPaths.size()];
        m_relPathWeigth = _relPathWeigth;
        BigDecimal pSqSum = BigDecimal.ZERO;

        for (int k = 0; k < _witnessPaths.size(); k++) {
//        for (int[] witness : _witnessPaths) {
            BigDecimal numerator = BigDecimal.ONE;
            for (int i = 0; i < _p.length; i++) {
                numerator = numerator.multiply(_p[i].pow((_witnessPaths.get(k))[i]));
            }
            System.out.println("pathProb= " + numerator);
            m_precalced_numerators[k] = numerator.pow(2);
            pSqSum = pSqSum.add(m_precalced_numerators[k]);
        }
        System.out.println("pSqSum= " + pSqSum.toEngineeringString());
    }

    public List<BigDecimal> getM_precalced_numerators() {
        return Arrays.asList(m_precalced_numerators);
    }

    /**
     * This represents a function evaluation for the variance function with
     * funcVariance=sum_witnessPaths{(P[i]^[wintessPath[i])^2/P_sampled[i]^[wintessPath[i]}.
     *
     * @param p            array containing all probabilities of the probabilistic transitions
     * @param pSampled     array containing all new probabilities for the probabilistic transitions for the sampling step
     * @param witnessPaths List containing an int array representing all calculated witness paths
     * @return
     */
    public BigDecimal funVariance(BigDecimal[] p, BigDecimal[] pSampled, List<int[]> witnessPaths) {
        final AtomicReference<BigDecimal>[] varSum = new AtomicReference[]{new AtomicReference<>(BigDecimal.ZERO)};

        AtomicInteger ptrWitnessPath = new AtomicInteger();
        //for (int[] witness : witnessPaths){
        witnessPaths.parallelStream().forEach(witness -> {
            BigDecimal denominator;
            denominator = BigDecimal.ONE;
            for (int i = 0; i < p.length; i++) {
                denominator = denominator.multiply(pSampled[i].pow(witness[i]));
            }
            int ptrwp = ptrWitnessPath.getAndIncrement();
            varSum[0].set(m_precalced_numerators[(ptrwp)].divide(denominator, 64, RoundingMode.HALF_UP).add(varSum[0].get()));//.multiply(m_relPathWeigth[ptrwp]));
        });
//        System.out.println("variance: " + varSum + "\n");
        return varSum[0].get();
    }


    /**
     * This represents the gradient of the variance function
     * funcVariance=sum_witnessPaths{(P[i]^[wintessPath[i])^2/P_sampled[i]^[wintessPath[i]},
     * i.e., the partial derivatives for each p_sampled.
     *
     * @param p            array containing all probabilities of the probabilistic transitions
     * @param pSampled     array containing all new probabilities for the probabilistic transitions for the sampling step
     * @param witnessPaths
     * @return
     */
    public BigDecimal[] dfunVariance(BigDecimal[] p, BigDecimal[] pSampled, List<int[]> witnessPaths,
                                     List<Pair<Integer, Integer>> p_distMap) {

        BigDecimal[] derivatives = new BigDecimal[p.length];

        IntStream.rangeClosed(0, p.length - 1).boxed().collect(Collectors.toList()).parallelStream().forEach(k -> {
            derivatives[k] = BigDecimal.ZERO;
            int ptrWitnessPath = 0;
            BigDecimal denominator = BigDecimal.ONE;

            for (int[] witness : witnessPaths) {
                denominator = BigDecimal.ONE;//m_relPathWeigth[ptrWitnessPath];//
                if (witness[k] > 0) { //if prob is not on path then derivate is zero
                    int factor = 1;

                    for (int i = 0; i < p.length; i++) {
                        if (i == k) {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i] + 1));
                            factor = witness[i] * (-1);
                        } else {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i]));
                        }
                    }
                    derivatives[k] = derivatives[k].add(this.m_precalced_numerators[ptrWitnessPath].multiply(new BigDecimal(factor)).divide(denominator, 64, RoundingMode.HALF_UP));
                }
                ptrWitnessPath++;
            }
        });
        //project the derivatives on the hyperplane where the sum of the probabilities belonging to the same disitrbution is one and therefor normalize the
        //derivative values such they are centered around their mean value
//        p_distMap.parallelStream().forEach(pair -> {
//            BigDecimal distDValue = BigDecimal.ZERO;
//            for (int i = pair.getFirst(); i <= pair.getSecond(); i++) {
//                distDValue = distDValue.add(derivatives[i]);
//            }
//            BigDecimal normVal = distDValue.divide(new BigDecimal(pair.getSecond() - pair.getFirst() + 1), 64, RoundingMode.HALF_DOWN); //mean value of derivatives
//            for (int i = pair.getFirst(); i <= pair.getSecond(); i++) {
//                derivatives[i] = derivatives[i].subtract(normVal);
//            }
//        });

        return derivatives;
    }

    public static BigDecimal funVarianceTest(List<BigDecimal> p, List<BigDecimal> pSampled, List<int[]> witnessPaths, BigDecimal[] relPathProbwWeights) {
        BigDecimal numerator, denominator;
        BigDecimal varSum = BigDecimal.ZERO;

        int ptrWitnessPath = 0;
        for (int[] witness : witnessPaths) {
            numerator = BigDecimal.ONE;
            denominator = BigDecimal.ONE;
            for (int i = 0; i < p.size(); i++) {
                numerator = numerator.multiply(p.get(i).pow(witness[i]));
                denominator = denominator.multiply(pSampled.get(i).pow(witness[i]));
            }
//            System.out.println(denominator.setScale(20, RoundingMode.HALF_DOWN));
            if (denominator.compareTo(BigDecimal.ZERO) == 0) {
                System.out.println("Devision by Zero");
            }
            varSum = varSum.add(numerator.pow(2).divide(denominator, 256, RoundingMode.HALF_DOWN));//.multiply(_relPathProbWeights[ptrWitnessPath++]));.multiply(_relPathProbWeights[ptrWitnessPath++])
        }
//        System.out.println("variance: " + varSum + "\n");
        return varSum;
    }

}
