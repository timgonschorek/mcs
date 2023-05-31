package de.ovgu.cse.montecarlosimulator.res.optimizer;

import com.google.gson.internal.bind.SqlDateTypeAdapter;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;

public class ZeroVarianceApproximation {
    static class Node {
        private BigDecimal ProbabilitiesNextState;
        private long nextState = 0;
        private long currentState = 0;


        public Node(final BigDecimal probabilitiesNextState, long nesxtState, long currentState) {
            ProbabilitiesNextState = probabilitiesNextState;
            this.nextState = nesxtState;
            this.currentState = currentState;
        }

    }

    private ArrayList<Node> originalProbabilities;

    public static BigDecimal vCap;

    public ZeroVarianceApproximation(ArrayList<Node> originalProbabilities) {
        this.originalProbabilities = originalProbabilities;
    }

    public  BigDecimal vCapCalculation(ArrayList<Node> Probabilities) {

        BigDecimal vCapSum = BigDecimal.ZERO;
        for (int i = 0; i <= Probabilities.size() -1; i++) {
            if(i == Probabilities.size()-1){
                vCapSum = vCapSum.add(Probabilities.get(i).ProbabilitiesNextState.multiply(BigDecimal.ONE));
            }else {
                vCapSum = vCapSum.add(Probabilities.get(i).ProbabilitiesNextState.multiply(Probabilities.get(i+1).ProbabilitiesNextState));
            }
        }
        return vCapSum;
    }

    public static BigDecimal calculateQProbability(BigDecimal probYYDash , BigDecimal probabVYdash){

        BigDecimal probabiltyQ = probYYDash.multiply(probabVYdash);
        probabiltyQ = probabiltyQ.divide(vCap, RoundingMode.HALF_EVEN);
        return probabiltyQ;
    }
    public static ArrayList<BigDecimal> calculateAllProbabilities(ArrayList<Node> Probabilities){

        ArrayList<BigDecimal> newProbabilityQ = new ArrayList<>();

        for (int i = 0; i <= Probabilities.size() -1; i++) {
            if(i == Probabilities.size()-1){
                newProbabilityQ.add(calculateQProbability(Probabilities.get(i).ProbabilitiesNextState,BigDecimal.ONE));
            }else {
                newProbabilityQ.add(calculateQProbability(Probabilities.get(i).ProbabilitiesNextState, Probabilities.get(i+1).ProbabilitiesNextState));
            }

        }

             return newProbabilityQ;
    }

    public static void main(String[] args) {

        // considering only shortest path for vCap calculation.
        ArrayList<Node> nodeArrayListShortest = new ArrayList<>();
        nodeArrayListShortest.add(new Node(new BigDecimal(BigInteger.ZERO), 3, 0));

        nodeArrayListShortest.add(new Node(new BigDecimal("1e-3"), 4, 3));

        nodeArrayListShortest.add(new Node(new BigDecimal("0.999899"), 5, 4));

        nodeArrayListShortest.add(new Node(new BigDecimal("0.999999"), 6, 5));

        nodeArrayListShortest.add(new Node(new BigDecimal("1e-5"), 7, 6));
//////////////////////////
        ArrayList<Node> NodeListAll = new ArrayList<>();
        NodeListAll.add(new Node(new BigDecimal("1e-4"), 0, 0));
        NodeListAll.add(new Node(new BigDecimal("1e-3"), 1, 0));
        NodeListAll.add(new Node(new BigDecimal("0.9989"), 3, 0));
        //1
        NodeListAll.add(new Node(new BigDecimal("1e-3"), 0, 1));
        NodeListAll.add(new Node(new BigDecimal("1e-4"), 1, 1));
        NodeListAll.add(new Node(new BigDecimal("0.9989"), 2, 1));
       //2
        NodeListAll.add(new Node(new BigDecimal("1e-6"), 1, 2));
        NodeListAll.add(new Node(new BigDecimal("1e-4"), 2, 2));
        NodeListAll.add(new Node(new BigDecimal("0.999899"), 3, 2));
        //3
        NodeListAll.add(new Node(new BigDecimal("1e-6"), 0, 3));
        NodeListAll.add(new Node(new BigDecimal("0.998899"), 2, 3));
        NodeListAll.add(new Node(new BigDecimal("1e-4"), 3, 3));
        NodeListAll.add(new Node(new BigDecimal("1e-3"), 4, 3));
        //4
        NodeListAll.add(new Node(new BigDecimal("1e-6"), 3, 4));
        NodeListAll.add(new Node(new BigDecimal("1e-4"), 4, 4));
        NodeListAll.add(new Node(new BigDecimal("0.999899"), 5, 4));
        //5
        NodeListAll.add(new Node(new BigDecimal("1e-6"), 4, 5));
        NodeListAll.add(new Node(new BigDecimal("0.999999"), 6, 5));
        //6
        NodeListAll.add(new Node(new BigDecimal("0.99999"), 5, 6));
        NodeListAll.add(new Node(new BigDecimal("1e-5"), 7, 6));
        //7
        NodeListAll.add(new Node(new BigDecimal("1e-5"), 6, 7));
        NodeListAll.add(new Node(new BigDecimal("0.99999"), 7, 7));
        ZeroVarianceApproximation zeroVarianceApproximation = new ZeroVarianceApproximation(nodeArrayListShortest);
        
        ZeroVarianceApproximation.vCap = zeroVarianceApproximation.vCapCalculation(zeroVarianceApproximation.originalProbabilities);

        System.out.println(calculateAllProbabilities(NodeListAll));


    }


}
