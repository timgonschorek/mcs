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
/**
 * This is a static class containing static function definitions for our probabilities minimization problem. The context
 * of the word funtion here indeed refers to the function that is aimed to be minimized, i.e., the variance function for
 * a set of hazard paths and the corresponding probability vector.
 */
public class GoalVarFuncDefinition {
    List<BigDecimal> m_precalced_numerators = new ArrayList<>();

    public GoalVarFuncDefinition(List<BigDecimal> _p, List<int[]> _witnessPaths){
        for (int[] witness : _witnessPaths) {
            BigDecimal numerator = BigDecimal.ONE;
            for (int i = 0; i < _p.size(); i++) {
                numerator = numerator.multiply(_p.get(i).pow(witness[i], MathContext.DECIMAL64));
            }
            m_precalced_numerators.add(numerator.pow(2));
        }
    }

    public List<BigDecimal> getM_precalced_numerators() {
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
    public BigDecimal funVariance(List<BigDecimal> p, BigDecimal[] pSampled, List<int[]> witnessPaths, BigDecimal[] _relPathProbWeights) {
        final AtomicReference<BigDecimal>[] varSum = new AtomicReference[]{new AtomicReference<>(BigDecimal.ZERO)};

        AtomicInteger ptrWitnessPath = new AtomicInteger();
        //for (int[] witness : witnessPaths){
        witnessPaths.parallelStream().forEach( witness -> {
            BigDecimal denominator;

            denominator = BigDecimal.ONE;
            for (int i = 0; i < p.size(); i++) {
//                numerator = numerator.multiply(p.get(i).pow(witness[i], MathContext.DECIMAL128));
                denominator = denominator.multiply(pSampled[i].pow(witness[i], MathContext.DECIMAL64));
            }
//            System.out.println(denominator.setScale(20, RoundingMode.HALF_DOWN));
//            if(denominator.compareTo(BigDecimal.ZERO) == 0){
//                System.out.println("Division by Zero");
//            }
//            varSum = varSum.add(numerator.pow(2).divide(denominator, MathContext.DECIMAL64).multiply(_relPathProbWeights[ptrWitnessPath++]));
            varSum[0].set(this.m_precalced_numerators.get(ptrWitnessPath.getAndIncrement()).pow(2).divide(denominator, MathContext.DECIMAL64).add(varSum[0].get()));//.multiply(_relPathProbWeights[ptrWitnessPath++]));
        //}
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
    public BigDecimal[] dfunVariance(List<BigDecimal> p, BigDecimal[] pSampled, List<int[]> witnessPaths,
                                     List<Pair<Integer,Integer>> p_distMap, BigDecimal[] _relPathProbWeights) {

//        BigDecimal denominator = BigDecimal.ONE;//_relPathProbWeights[ptrWitnessPath++];//BigDecimal.ONE;
        BigDecimal[] derivatives = new BigDecimal[p.size()];
//        BigDecimal partialNumerator = new BigDecimal(0); // if not set should lead to division by zero

        //for (int k=0; k < p.size(); k++){
        IntStream.rangeClosed(0, p.size()-1).boxed().collect(Collectors.toList()).parallelStream().forEach( k -> {
            derivatives[k] = BigDecimal.ZERO;
            int ptrWitnessPath = 0;
            BigDecimal denominator = BigDecimal.ONE;

            for (int[] witness : witnessPaths) {

                if(witness[k] > 0) { //if prob is not on path then derivate is zero
                    int factor = 1;
//                    for (int i = 0; i < p.size(); i++) {
//                        numerator = numerator.multiply(p.get(i).pow(witness[i], MathContext.DECIMAL64));
//                    }
                    for (int i = 0; i < p.size(); i++) {
                        if (i == k) {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i] + 1, MathContext.DECIMAL64));
                            factor = witness[i] * (-1);
//                            partialNumerator = numerator.multiply(new BigDecimal(factor));
                        } else {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i], MathContext.DECIMAL64));
                        }
                    }
//                    derivatives[k] = derivatives[k].add(numerator.pow(2).multiply(new BigDecimal(factor)).divide(denominator, MathContext.DECIMAL64));//.multiply(_relPathProbWeights[ptrWitnessPath]));.multiply(_relPathProbWeights[ptrWitnessPath])
                    derivatives[k] = derivatives[k].add(this.m_precalced_numerators.get(ptrWitnessPath++).multiply(new BigDecimal(factor)).divide(denominator, MathContext.DECIMAL64));//.multiply(_relPathProbWeights[ptrWitnessPath]));.multiply(_relPathProbWeights[ptrWitnessPath])
//                    numerator = BigDecimal.ONE;
                    denominator = BigDecimal.ONE;//_relPathProbWeights[ptrWitnessPath++];//BigDecimal.ONE;
                }
                //ptrWitnessPath++;
            }
        });
        //project the derivatives on the hyperplane where the sum of the probabilities belonging to the same disitrbution is one and therefor normalize the
        //derivative values such they are centered around their mean value
        int distId = 1;
        int ptr_distStart  = 0;

        p_distMap.parallelStream().forEach( pair -> {
            BigDecimal distDValue = BigDecimal.ZERO;
            for(int i=pair.getFirst(); i <= pair.getSecond(); i++) {
                distDValue = distDValue.add(derivatives[i]);
            }
            BigDecimal normVal = distDValue.divide(new BigDecimal( pair.getSecond() - pair.getFirst() +1), MathContext.DECIMAL64); //mean value of derivatives
            for(int i=pair.getFirst(); i <= pair.getSecond(); i++){
                derivatives[i] = derivatives[i].subtract(normVal);
            }
        });
//        for(int i=0; i < p.size(); i++){
////            if(p_distMap.get(i) != distId ){
//                BigDecimal normVal = distDValue.divide(new BigDecimal( i - ptr_distStart), MathContext.DECIMAL64); //mean value of derivatives
//                for(; ptr_distStart < i; ptr_distStart++){
//                    derivatives[ptr_distStart] = derivatives[ptr_distStart].subtract(normVal);
//                }
//                distId = p_distMap.get(i);
//                distDValue = BigDecimal.ZERO;
//            }
//            distDValue = distDValue.add(derivatives[i]);
////        }
//        int i = p_distMap.size();
//        BigDecimal normVal = distDValue.divide(new BigDecimal( i - ptr_distStart), MathContext.DECIMAL64); //mean value of derivatives
//        for(; ptr_distStart < i; ptr_distStart++){
//            derivatives[ptr_distStart] = derivatives[ptr_distStart].subtract(normVal);
//        }
        return derivatives;
    }

    public static BigDecimal funVarianceTest(List<BigDecimal> p, List<BigDecimal> pSampled, List<int[]> witnessPaths, BigDecimal[] _relPathProbWeights) {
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
