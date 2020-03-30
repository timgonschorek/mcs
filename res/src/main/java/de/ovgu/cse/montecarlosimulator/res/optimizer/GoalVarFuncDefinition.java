package de.ovgu.cse.montecarlosimulator.res.optimizer;

import org.apache.commons.math3.util.Pair;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apfloat.Apfloat;
import org.apfloat.ApfloatMath;
import org.apfloat.Apint;

import static org.apfloat.ApfloatMath.pow;

/**
 * This is a static class containing static function definitions for our probabilities minimization problem. The context
 * of the word funtion here indeed refers to the function that is aimed to be minimized, i.e., the variance function for
 * a set of hazard paths and the corresponding probability vector.
 */
public class GoalVarFuncDefinition {
    List<Apfloat> m_precalced_numerators = new ArrayList<>();

    public GoalVarFuncDefinition(Apfloat[] _p, List<int[]> _witnessPaths){
        for (int[] witness : _witnessPaths) {
            Apfloat numerator = Apfloat.ONE;
            for (int i = 0; i < _p.length; i++) {
                numerator = numerator.multiply(pow(_p[i], witness[i]));
            }
            m_precalced_numerators.add(pow(numerator, 2));
        }
    }

    public List<Apfloat> getM_precalced_numerators() {
        return m_precalced_numerators;
    }

    /**
     * This represents a function evaluation for the variance function with
     *          funcVariance=sum_witnessPaths{(P[i]^[wintessPath[i])^2/P_sampled[i]^[wintessPath[i]}.
     *
     * @param p array containing all probabilities of the probabilistic transitions
     * @param pSampled  array containing all new probabilities for the probabilistic transitions for the sampling step
     * @param witnessPaths  List containing an int array representing all calculated witness paths
     * @return
     */
    public Apfloat funVariance(Apfloat[] p, Apfloat[] pSampled, List<int[]> witnessPaths) {
        final AtomicReference<Apfloat>[] varSum = new AtomicReference[]{new AtomicReference<>(Apfloat.ZERO)};

        AtomicInteger ptrWitnessPath = new AtomicInteger();
        //for (int[] witness : witnessPaths){
        witnessPaths.parallelStream().forEach( witness -> {
            Apfloat denominator;
            denominator = Apfloat.ONE;
            for (int i = 0; i < p.length; i++) {
                denominator = denominator.multiply(pow(pSampled[i], witness[i]));
            }
            varSum[0].set(pow(m_precalced_numerators.get(ptrWitnessPath.getAndIncrement()), 2).divide(denominator).add(varSum[0].get()));//.multiply(_relPathProbWeights[ptrWitnessPath++]));
        });
//        System.out.println("variance: " + varSum + "\n");
        return varSum[0].get();
    }


    /**
     * This represents the gradient of the variance function
     *      funcVariance=sum_witnessPaths{(P[i]^[wintessPath[i])^2/P_sampled[i]^[wintessPath[i]},
     * i.e., the partial derivatives for each p_sampled.
     *
     * @param p array containing all probabilities of the probabilistic transitions
     * @param pSampled  array containing all new probabilities for the probabilistic transitions for the sampling step
     * @param witnessPaths
     * @return
     */
    public Apfloat[] dfunVariance(Apfloat[] p, Apfloat[] pSampled, List<int[]> witnessPaths,
                                     List<Pair<Integer,Integer>> p_distMap) {

        Apfloat[] derivatives = new Apfloat[p.length];

        IntStream.rangeClosed(0, p.length-1).boxed().collect(Collectors.toList()).parallelStream().forEach( k -> {
            derivatives[k] = Apfloat.ZERO;
            int ptrWitnessPath = 0;
            Apfloat denominator = Apfloat.ONE;

            for (int[] witness : witnessPaths) {

                if(witness[k] > 0) { //if prob is not on path then derivate is zero
                    int factor = 1;

                    for (int i = 0; i < p.length; i++) {
                        if (i == k) {
                            denominator = denominator.multiply(ApfloatMath.pow(pSampled[i], witness[i] + 1));
                            factor = witness[i] * (-1);
                        } else {
                            denominator = denominator.multiply(pow(pSampled[i], witness[i]));
                        }
                    }
                    derivatives[k] = derivatives[k].add(this.m_precalced_numerators.get(ptrWitnessPath++).multiply(new Apfloat(factor, 64)).divide(denominator));//.multiply(_relPathProbWeights[ptrWitnessPath]));.multiply(_relPathProbWeights[ptrWitnessPath])
                    denominator = Apfloat.ONE;//_relPathProbWeights[ptrWitnessPath++];//BigDecimal.ONE;
                }
            }
        });
        //project the derivatives on the hyperplane where the sum of the probabilities belonging to the same disitrbution is one and therefor normalize the
        //derivative values such they are centered around their mean value
        p_distMap.parallelStream().forEach( pair -> {
            Apfloat distDValue = Apfloat.ZERO;
            for(int i=pair.getFirst(); i <= pair.getSecond(); i++) {
                distDValue = distDValue.add(derivatives[i]);
            }
            Apfloat normVal = distDValue.divide(new Apint(pair.getSecond() - pair.getFirst() +1)); //mean value of derivatives
            for(int i=pair.getFirst(); i <= pair.getSecond(); i++){
                derivatives[i] = derivatives[i].subtract(normVal);
            }
        });

        return derivatives;
    }

    public static BigDecimal funVarianceTest(List<BigDecimal> p, List<BigDecimal> pSampled, List<int[]> witnessPaths) {
        BigDecimal numerator, denominator;
        BigDecimal varSum = BigDecimal.ZERO;

        int ptrWitnessPath = 0;
        for (int[] witness : witnessPaths){
            numerator = BigDecimal.ONE;
            denominator = BigDecimal.ONE;
            for (int i = 0; i < p.size(); i++) {
                numerator = numerator.multiply(p.get(i).pow(witness[i], MathContext.DECIMAL64));
                denominator = denominator.multiply(pSampled.get(i).pow(witness[i], MathContext.DECIMAL64));
            }
//            System.out.println(denominator.setScale(20, RoundingMode.HALF_DOWN));
            if(denominator.compareTo(BigDecimal.ZERO) == 0){
                System.out.println("Devision by Zero");
            }
            varSum = varSum.add(numerator.pow(2).divide(denominator, MathContext.DECIMAL64));//.multiply(_relPathProbWeights[ptrWitnessPath++]));.multiply(_relPathProbWeights[ptrWitnessPath++])
        }
//        System.out.println("variance: " + varSum + "\n");
        return varSum;
    }

}
