package de.ovgu.cse.montecarlosimulator.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

/**
 * This is a static class containing static function definitions for our probabilities minimization problem. The context
 * of the word funtion here indeed refers to the function that is aimed to be minimized, i.e., the variance function for
 * a set of hazard paths and the corresponding probability vector.
 */
public class GoalVarFuncDefinition {
    /**
     * This represents a function evaluation for the variance function with
     *          funcVariance=sum_witnessPaths{(P[i]^[wintessPath[i])^2/P_sampled[i]^[wintessPath[i]}.
     *
     * @param p array containing all probabilities of the probabilistic transitions
     * @param pSampled  array containing all new probabilities for the probabilistic transitions for the sampling step
     * @param witnessPaths
     * @return
     */
    public static BigDecimal funVariance(BigDecimal[] p, BigDecimal[] pSampled, List<int[]> witnessPaths) {
        BigDecimal numerator, denominator;
        BigDecimal varSum = new BigDecimal(0);

        for (int[] witness : witnessPaths){
            numerator = BigDecimal.ONE;
            denominator = BigDecimal.ONE;
            for (int i = 0; i < p.length; i++) {
                numerator = numerator.multiply(p[i].pow(witness[i], MathContext.DECIMAL128));
                denominator = denominator.multiply(pSampled[i].pow(witness[i], MathContext.DECIMAL128));
            }
            varSum = varSum.add(numerator.pow(2).divide(denominator, MathContext.DECIMAL128));
        }
        return varSum;
    }

//    public static BigDecimal funVariance(BigDecimal[] p, BigDecimal pSampled, List<int[]> witnessPaths) {
//        BigDecimal numerator = new BigDecimal(1);
//        BigDecimal denominator = new BigDecimal(1);
//        BigDecimal varSum = new BigDecimal(0);
//
//        for (int[] witness : witnessPaths){
//            for (int i = 0; i <= p.length; i++) {
//                numerator = numerator.multiply(p[i].pow(witness[i]));
//                denominator = denominator.multiply((pSampled.multiply(p[i])).pow(witness[i]));
//            }
//            varSum = varSum.add(numerator.pow(2).divide(denominator, MathContext.DECIMAL128));
//            numerator = new BigDecimal(1);
//            denominator = new BigDecimal(1);
//        }
//
//        return varSum;
//    }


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
    public static BigDecimal[] dfunVariance(BigDecimal[] p, BigDecimal[] pSampled, List<int[]> witnessPaths, int[] p_distMap) {
        BigDecimal numerator = new BigDecimal(1);
        BigDecimal denominator = new BigDecimal(1);
        BigDecimal[] derivatives = new BigDecimal[p.length];
//        BigDecimal partialNumerator = new BigDecimal(0); // if not set should lead to division by zero

        for (int k=0; k < p.length; k++){
            derivatives[k] = new BigDecimal(0);
            for (int[] witness : witnessPaths) {
                if(witness[k] > 0) { //if prob is not on path then derivate is zero
                    int factor = 1;
                    for (int i = 0; i < p.length; i++) {
                        numerator = numerator.multiply(p[i].pow(witness[i], MathContext.DECIMAL128));
                    }
                    for (int i = 0; i < p.length; i++) {
                        if (i == k) {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i] - 1, MathContext.DECIMAL128));
                            factor = witness[i] * (-1);
//                            partialNumerator = numerator.multiply(new BigDecimal(factor));
                        } else {
                            denominator = denominator.multiply(pSampled[i].pow(witness[i], MathContext.DECIMAL128));
                        }
                    }
                    derivatives[k] = derivatives[k].add(numerator.pow(2).multiply(new BigDecimal(factor)).divide(denominator, MathContext.DECIMAL128));
                    numerator = new BigDecimal(1);
                    denominator = new BigDecimal(1);
                }
            }
        }
        //project the derivatives on the hyperplane where the sum of the probabilities belonging to the same disitrbution is one and therefor normalize the
        //derivative values such they are centered around their mean value
        int distId = 1;
        int ptr_distStart  = 0;
        BigDecimal distDValue = BigDecimal.ZERO;
        for(int i=0; i < p.length; i++){
            if(p_distMap[i] != distId){
                BigDecimal normVal = distDValue.divide(new BigDecimal( i - ptr_distStart)); //mean value of derivatives
                for(; ptr_distStart < i; ptr_distStart++){
                    derivatives[ptr_distStart] = derivatives[ptr_distStart].subtract(normVal);
                }
                distId = p_distMap[i];
                distDValue = BigDecimal.ZERO;
            }
            distDValue = distDValue.add(derivatives[i]);
//            System.out.println(distDValue.setScale(9, RoundingMode.HALF_EVEN));
        }
        return derivatives;
    }

//    public static BigDecimal[] dfunVariance(BigDecimal[] p, BigDecimal scalar, List<int[]> witnessPaths) {
//        BigDecimal numerator = new BigDecimal(1);
//        BigDecimal denominator = new BigDecimal(1);
//        BigDecimal[] derivatives = new BigDecimal[p.length];
//        BigDecimal partialNumerator = new BigDecimal(0); // if not set should lead to division by zero
//
//        for (int k=0; k < p.length; k++){
//            derivatives[k] = new BigDecimal(0);
//            for (int[] witness : witnessPaths) {
//                for (int i = 0; i < p.length; i++) {
//                    numerator = numerator.multiply(p[i].pow(witness[i]));
//                }
//                for (int i = 0; i < p.length; i++) {
//                    if (i == k) {
//                        denominator = denominator.multiply(p[i].multiply(scalar).pow(witness[i] - 1));
//                        int factor = witness[i]*(-1);
//                        partialNumerator = numerator.multiply(new BigDecimal(factor));
//                    } else {
//                        denominator = denominator.multiply(p[i].multiply(scalar).pow(witness[i]));
//                    }
//                }
//                derivatives[k] = derivatives[k].add(partialNumerator.pow(2).divide(denominator, MathContext.DECIMAL128));
//                numerator = new BigDecimal(1);
//                denominator = new BigDecimal(1);
//            }
//        }
//        return derivatives;
//    }
}
