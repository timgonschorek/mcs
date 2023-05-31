package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.Map.Entry;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;


public class EightStateModel implements ISampler {
    final private int idx_main__state = 0;
    private int [][] m_stateVal = new int [1][1001];
    int getVarVal (int varPtr){
        return this.m_stateVal[varPtr][m_stateValPtr];
    }

    void setVarVal(int varPtr, int val){
        this.m_stateVal[varPtr][this.m_stateValPtr + 1] = val;
    }
    void setVarValInit(int varPtr, int val){
        this.m_stateVal[varPtr][0] = val;
    }

    public int[][] getPath(){
        return this.m_stateVal;
    }
    private int m_stateValPtr = 0;
    private Random dice = new Random();
    private BigDecimal pathProbRatio = BigDecimal.ONE;
    private BigDecimal pathVarprobRatio = BigDecimal.ONE;
    private BigDecimal pathProb = BigDecimal.ONE;
    private double m_haz = 0;
    private void chooseTransition(int transIdx) {
        m_transitionCounter[transIdx]++;
    }
    private BigDecimal pathProbRatio2 = BigDecimal.ONE;

//    private ArrayList<ArrayList<MCSTuple>> sndtm = new ArrayList<>();


    private void probComprehension() {
        BigDecimal pathProbRatioSum = BigDecimal.ONE;
        BigDecimal pathVarprobRatioSum = BigDecimal.ONE;
        BigDecimal pathProbSum = BigDecimal.ONE;

        for (int i = 0; i < m_transitionCounter.length; ++i) {
            pathProbRatioSum = pathProbRatioSum.multiply(m_probRationVals[i].pow(m_transitionCounter[i]));
            //pathVarprobRatioSum = pathVarprobRatioSum.multiply(m_varProbRationVals[i].pow(m_transitionCounter[i], MathContext.DECIMAL128), MathContext.DECIMAL128);
            //pathProbSum = pathProbSum.multiply(m_probVals[i].pow(m_transitionCounter[i], MathContext.DECIMAL128), MathContext.DECIMAL128);
        }
        pathProbRatio = pathProbRatioSum;
        pathVarprobRatio = pathVarprobRatioSum;
        pathProb = pathProbSum;
    }

    class MCSTuple{
        BigDecimal m_prob;
        BigDecimal m_oldProb;
        BigDecimal m_probRatio;
        int m_next_state;
        int id;
        MCSTuple(final BigDecimal prob_, BigDecimal oldProb_, final int nextS_, int id_){
            this.m_prob = prob_;
            this.m_oldProb = oldProb_;
            if(m_prob.equals(BigDecimal.ZERO)){
                this.m_probRatio = BigDecimal.ZERO;
            }else{
                this.m_probRatio = oldProb_.divide(prob_,RoundingMode.HALF_EVEN);
            }
            m_next_state = nextS_;
            this.id =id_;
        }
        public BigDecimal getProb(){return this.m_prob;}
        public int getNextS(){return this.m_next_state;}
        public int getId(){return this.id;}
        public BigDecimal getProbRatio(){return this.m_probRatio;}
    }
    public static void returnRddtm(ArrayList<MCSTuple> rddtm,ArrayList<ArrayList<MCSTuple>> sndtm ,int index){
        sndtm.add(index,rddtm);
        rddtm.clear();
    }
    void update__main(){
        ArrayList<ArrayList<ArrayList<MCSTuple>>> tmpMap = new ArrayList();
        ArrayList<ArrayList<MCSTuple>> sndtm = new ArrayList<>();
        BigDecimal zerodecimal = BigDecimal.ZERO;

        ArrayList<MCSTuple> rddtm0 = new ArrayList<>();
            //0
        rddtm0.add( 0,new MCSTuple(new BigDecimal("9.98901E-05"),new BigDecimal("1e-4"),0,0));
        rddtm0.add( 1,new MCSTuple(new BigDecimal("0.0009988"), new BigDecimal("1e-3"),1,1));
        rddtm0.add( 2,new MCSTuple(new BigDecimal("0.998901309"), new BigDecimal("0.9989"),3,2)); //0.9989
        sndtm.add(0,rddtm0);

        //1
        ArrayList<MCSTuple> rddtm1 = new ArrayList<>();

        rddtm1.add(0,new MCSTuple(zerodecimal,new BigDecimal("0.000999002"),0,3));
        rddtm1.add(1,new MCSTuple(new BigDecimal("9.98901E-05"),new BigDecimal("1e-4"),1,4));
        rddtm1.add(2,new MCSTuple(new BigDecimal("0.998901108"),new BigDecimal("0.9989"),2,5)); // 0.9989

        sndtm.add(1,rddtm1);
        //2
        ArrayList<MCSTuple> rddtm2 = new ArrayList<>();

        rddtm2.add(0,new MCSTuple(new BigDecimal("9.98799E-07"),new BigDecimal("1e-6"),1,6));
        rddtm2.add(1,new MCSTuple(new BigDecimal("9.99899E-05"),new BigDecimal("1e-4"),2,7));
        rddtm2.add(2,new MCSTuple(new BigDecimal("0.999899011"),new BigDecimal("0.999899"),3,8)); // 0.999899
        sndtm.add(2,rddtm2);
        //3
        ArrayList<MCSTuple> rddtm3 = new ArrayList<>();
        rddtm3.add(0,new MCSTuple(new BigDecimal("4.99725E-07"),new BigDecimal("1e-6"),0,9));
        rddtm3.add(1,new MCSTuple(new BigDecimal("0.499674099"),new BigDecimal("0.998899"),2,10)); // 0.998899
        rddtm3.add(2,new MCSTuple(new BigDecimal("5.00275E-05"),new BigDecimal("1e-4"),3,11));
        rddtm3.add(3,new MCSTuple(new BigDecimal("0.500275374"),new BigDecimal("1e-3"),4,12));
        sndtm.add(3,rddtm3);
        //4
        ArrayList<MCSTuple> rddtm4 = new ArrayList<>();

        rddtm4.add(0,new MCSTuple(new BigDecimal("9.999E-10"),new BigDecimal("1e-6"),3,13));
        rddtm4.add(1,new MCSTuple(new BigDecimal("9.999E-05"),new BigDecimal("1e-4"),4,14));
        rddtm4.add(2,new MCSTuple(new BigDecimal("0.999900009"),new BigDecimal("0.999899"),5,15)); // 0.999899
        sndtm.add(4,rddtm4);
        //5
        ArrayList<MCSTuple> rddtm5 = new ArrayList<>();

        rddtm5.add(0,new MCSTuple(new BigDecimal("9.99898E-07"),new BigDecimal("1e-6"),4,16));
        rddtm5.add(1,new MCSTuple(new BigDecimal("0.997009474"),new BigDecimal("0.999999"),6,17));
        sndtm.add(5,rddtm5);
        //6
        ArrayList<MCSTuple> rddtm6 = new ArrayList<>();

        rddtm6.add(0,new MCSTuple(new BigDecimal("0.49999975"),new BigDecimal("0.99999"),5,18));//0.99999
        rddtm6.add(1,new MCSTuple(new BigDecimal("0.50000025"),new BigDecimal("1e-5"),7,19));
        sndtm.add(6,rddtm6);
        //7
        ArrayList<MCSTuple> rddtm7 = new ArrayList<>();

        rddtm7.add(0,new MCSTuple(new BigDecimal("1.00002E-10"),new BigDecimal("1e-5"),6,20));
        rddtm7.add(1,new MCSTuple(new BigDecimal("1"),new BigDecimal("0.99999"),7,21));//0.99999
        sndtm.add(7,rddtm7);

        tmpMap.add(idx_main__state, sndtm);
        //|var | -> val | -> probs & state

        BigDecimal turn = BigDecimal.valueOf(dice.nextDouble());
        BigDecimal pSum = BigDecimal.ZERO;
        //intention: idx_main__state has state val getVarVal(idx_main__state)
        for(MCSTuple tpl : tmpMap.get(idx_main__state).get(getVarVal(idx_main__state))){
            if (tpl.getProb().compareTo(turn) >= 1 ) {
                setVarVal(idx_main__state, tpl.getNextS());
                pathProbRatio2 = pathProbRatio2.multiply(tpl.getProbRatio());
                chooseTransition(tpl.getId());
                return;
            } else {turn = turn.subtract(tpl.getProb());
            }
        }

//        if((getVarVal(idx_main__state) == 0)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt0.compareTo(turn) >= 1 ) {
//                setVarVal(idx_main__state, 0);
//                chooseTransition(m_transitionCounterIdx_p_main__pt0);
//            } else if (sampled_p_main__pt1.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 1);
//                chooseTransition(m_transitionCounterIdx_p_main__pt1);
//            } else if (sampled_p_main__pt2.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 3);
//                chooseTransition(m_transitionCounterIdx_p_main__pt2);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 1)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt3.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 0);
//                chooseTransition(m_transitionCounterIdx_p_main__pt3);
//            } else if (sampled_p_main__pt4.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 1);
//                chooseTransition(m_transitionCounterIdx_p_main__pt4);
//            } else if (sampled_p_main__pt5.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 2);
//                chooseTransition(m_transitionCounterIdx_p_main__pt5);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 2)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt6.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 1);
//                chooseTransition(m_transitionCounterIdx_p_main__pt6);
//            } else if (sampled_p_main__pt7.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 2);
//                chooseTransition(m_transitionCounterIdx_p_main__pt7);
//            } else if (sampled_p_main__pt8.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 3);
//                chooseTransition(m_transitionCounterIdx_p_main__pt8);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 3)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt9.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 0);
//                chooseTransition(m_transitionCounterIdx_p_main__pt9);
//            } else if (sampled_p_main__pt10.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 2);
//                chooseTransition(m_transitionCounterIdx_p_main__pt10);
//            } else if (sampled_p_main__pt11.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 3);
//                chooseTransition(m_transitionCounterIdx_p_main__pt11);
//            } else if (sampled_p_main__pt12.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 4);
//                chooseTransition(m_transitionCounterIdx_p_main__pt12);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 4)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt13.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 3);
//                chooseTransition(m_transitionCounterIdx_p_main__pt13);
//            } else if (sampled_p_main__pt14.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 4);
//                chooseTransition(m_transitionCounterIdx_p_main__pt14);
//            } else if (sampled_p_main__pt15.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 5);
//                chooseTransition(m_transitionCounterIdx_p_main__pt15);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 5)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt16.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 4);
//                chooseTransition(m_transitionCounterIdx_p_main__pt16);
//            } else if (sampled_p_main__pt17.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128).subtract(sampled_p_main__pt16, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 6);
//                chooseTransition(m_transitionCounterIdx_p_main__pt17);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 6)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt18.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128).subtract(sampled_p_main__pt16, MathContext.DECIMAL128).subtract(sampled_p_main__pt17, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 5);
//                chooseTransition(m_transitionCounterIdx_p_main__pt18);
//            } else if (sampled_p_main__pt19.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128).subtract(sampled_p_main__pt16, MathContext.DECIMAL128).subtract(sampled_p_main__pt17, MathContext.DECIMAL128).subtract(sampled_p_main__pt18, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 7);
//                chooseTransition(m_transitionCounterIdx_p_main__pt19);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }
//
//        if((getVarVal(idx_main__state) == 7)){
//            BigDecimal turn = new BigDecimal(dice.nextDouble());
//            if (sampled_p_main__pt20.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128).subtract(sampled_p_main__pt16, MathContext.DECIMAL128).subtract(sampled_p_main__pt17, MathContext.DECIMAL128).subtract(sampled_p_main__pt18, MathContext.DECIMAL128).subtract(sampled_p_main__pt19, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 6);
//                chooseTransition(m_transitionCounterIdx_p_main__pt20);
//            } else if (sampled_p_main__pt21.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128).subtract(sampled_p_main__pt1, MathContext.DECIMAL128).subtract(sampled_p_main__pt2, MathContext.DECIMAL128).subtract(sampled_p_main__pt3, MathContext.DECIMAL128).subtract(sampled_p_main__pt4, MathContext.DECIMAL128).subtract(sampled_p_main__pt5, MathContext.DECIMAL128).subtract(sampled_p_main__pt6, MathContext.DECIMAL128).subtract(sampled_p_main__pt7, MathContext.DECIMAL128).subtract(sampled_p_main__pt8, MathContext.DECIMAL128).subtract(sampled_p_main__pt9, MathContext.DECIMAL128).subtract(sampled_p_main__pt10, MathContext.DECIMAL128).subtract(sampled_p_main__pt11, MathContext.DECIMAL128).subtract(sampled_p_main__pt12, MathContext.DECIMAL128).subtract(sampled_p_main__pt13, MathContext.DECIMAL128).subtract(sampled_p_main__pt14, MathContext.DECIMAL128).subtract(sampled_p_main__pt15, MathContext.DECIMAL128).subtract(sampled_p_main__pt16, MathContext.DECIMAL128).subtract(sampled_p_main__pt17, MathContext.DECIMAL128).subtract(sampled_p_main__pt18, MathContext.DECIMAL128).subtract(sampled_p_main__pt19, MathContext.DECIMAL128).subtract(sampled_p_main__pt20, MathContext.DECIMAL128)) >= 1 ) {
//                setVarVal(idx_main__state, 7);
//                chooseTransition(m_transitionCounterIdx_p_main__pt21);
//            } else {
//                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//        }

    }

    void update(){
        update__main();

        this.m_stateValPtr++;

    }
    final BigDecimal p_main__pt0 = new BigDecimal("0.0001");
    BigDecimal sampled_p_main__pt0 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt0 = 0;
    final BigDecimal p_main__pt1 = new BigDecimal("0.001");
    BigDecimal sampled_p_main__pt1 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt1 = 1;
    final BigDecimal p_main__pt2 = new BigDecimal("1").subtract(new BigDecimal("0.0001").add(new BigDecimal("0.001"), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt2 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt2 = 2;
    final BigDecimal p_main__pt3 = new BigDecimal("0.001");
    BigDecimal sampled_p_main__pt3 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt3 = 3;
    final BigDecimal p_main__pt4 = new BigDecimal("0.0001");
    BigDecimal sampled_p_main__pt4 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt4 = 4;
    final BigDecimal p_main__pt5 = new BigDecimal("1").subtract(new BigDecimal("0.0001").add(new BigDecimal("0.001"), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt5 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt5 = 5;
    final BigDecimal p_main__pt6 = new BigDecimal("0.000001");
    BigDecimal sampled_p_main__pt6 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt6 = 6;
    final BigDecimal p_main__pt7 = new BigDecimal("0.0001");
    BigDecimal sampled_p_main__pt7 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt7 = 7;
    final BigDecimal p_main__pt8 = new BigDecimal("1").subtract(new BigDecimal("0.0001").add(new BigDecimal("0.000001"), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt8 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt8 = 8;
    final BigDecimal p_main__pt9 = new BigDecimal("0.000001");
    BigDecimal sampled_p_main__pt9 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt9 = 9;
    final BigDecimal p_main__pt10 = new BigDecimal("1").subtract(new BigDecimal("0.0001").add(new BigDecimal("0.000001"), MathContext.DECIMAL128).add(new BigDecimal("0.001"), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt10 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt10 = 10;
    final BigDecimal p_main__pt11 = new BigDecimal("0.0001");
    BigDecimal sampled_p_main__pt11 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt11 = 11;
    final BigDecimal p_main__pt12 = new BigDecimal("0.001");
    BigDecimal sampled_p_main__pt12 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt12 = 12;
    final BigDecimal p_main__pt13 = new BigDecimal("0.000001");
    BigDecimal sampled_p_main__pt13 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt13 = 13;
    final BigDecimal p_main__pt14 = new BigDecimal("0.0001");
    BigDecimal sampled_p_main__pt14 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt14 = 14;
    final BigDecimal p_main__pt15 = new BigDecimal("1").subtract(new BigDecimal("0.0001").add(new BigDecimal("0.000001"), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt15 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt15 = 15;
    final BigDecimal p_main__pt16 = new BigDecimal("0.000001");
    BigDecimal sampled_p_main__pt16 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt16 = 16;
    final BigDecimal p_main__pt17 = new BigDecimal("1").subtract(new BigDecimal("0.000001"), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt17 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt17 = 17;
    final BigDecimal p_main__pt18 = new BigDecimal("1").subtract(new BigDecimal("0.00001"), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt18 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt18 = 18;
    final BigDecimal p_main__pt19 = new BigDecimal("0.00001");
    BigDecimal sampled_p_main__pt19 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt19 = 19;
    final BigDecimal p_main__pt20 = new BigDecimal("0.00001");
    BigDecimal sampled_p_main__pt20 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt20 = 20;
    final BigDecimal p_main__pt21 = new BigDecimal("1").subtract(new BigDecimal("0.00001"), MathContext.DECIMAL128);
    BigDecimal sampled_p_main__pt21 = BigDecimal.ZERO;
    final int m_transitionCounterIdx_p_main__pt21 = 21;


    private int[] m_transitionCounter = new int[22];
    private BigDecimal[] m_probRationVals = new BigDecimal[22];
    private BigDecimal[] m_varProbRationVals = new BigDecimal[22];
    private final BigDecimal[] m_probVals = {
            p_main__pt0,
            p_main__pt1,
            p_main__pt2,
            p_main__pt3,
            p_main__pt4,
            p_main__pt5,
            p_main__pt6,
            p_main__pt7,
            p_main__pt8,
            p_main__pt9,
            p_main__pt10,
            p_main__pt11,
            p_main__pt12,
            p_main__pt13,
            p_main__pt14,
            p_main__pt15,
            p_main__pt16,
            p_main__pt17,
            p_main__pt18,
            p_main__pt19,
            p_main__pt20,
            p_main__pt21
    };

    private final BigDecimal[] m_probVals2 = {
            p_main__pt0.pow(2),
            p_main__pt1.pow(2),
            p_main__pt2.pow(2),
            p_main__pt3.pow(2),
            p_main__pt4.pow(2),
            p_main__pt5.pow(2),
            p_main__pt6.pow(2),
            p_main__pt7.pow(2),
            p_main__pt8.pow(2),
            p_main__pt9.pow(2),
            p_main__pt10.pow(2),
            p_main__pt11.pow(2),
            p_main__pt12.pow(2),
            p_main__pt13.pow(2),
            p_main__pt14.pow(2),
            p_main__pt15.pow(2),
            p_main__pt16.pow(2),
            p_main__pt17.pow(2),
            p_main__pt18.pow(2),
            p_main__pt19.pow(2),
            p_main__pt20.pow(2),
            p_main__pt21.pow(2)
    };

    public EightStateModel(final BigDecimal[] pt){
        this.sampled_p_main__pt0 = pt[0];
        this.m_probRationVals[0] = m_probVals[0].divide(pt[0], MathContext.DECIMAL128);
        this.m_varProbRationVals[0] = m_probVals2[0].divide(pt[0], MathContext.DECIMAL128);
        this.sampled_p_main__pt1 = pt[1];
        this.m_probRationVals[1] = m_probVals[1].divide(pt[1], MathContext.DECIMAL128);
        this.m_varProbRationVals[1] = m_probVals2[1].divide(pt[1], MathContext.DECIMAL128);
        this.sampled_p_main__pt2 = pt[2];
        this.m_probRationVals[2] = m_probVals[2].divide(pt[2], MathContext.DECIMAL128);
        this.m_varProbRationVals[2] = m_probVals2[2].divide(pt[2], MathContext.DECIMAL128);
        this.sampled_p_main__pt3 = pt[3];
        this.m_probRationVals[3] = m_probVals[3].divide(pt[3], MathContext.DECIMAL128);
        this.m_varProbRationVals[3] = m_probVals2[3].divide(pt[3], MathContext.DECIMAL128);
        this.sampled_p_main__pt4 = pt[4];
        this.m_probRationVals[4] = m_probVals[4].divide(pt[4], MathContext.DECIMAL128);
        this.m_varProbRationVals[4] = m_probVals2[4].divide(pt[4], MathContext.DECIMAL128);
        this.sampled_p_main__pt5 = pt[5];
        this.m_probRationVals[5] = m_probVals[5].divide(pt[5], MathContext.DECIMAL128);
        this.m_varProbRationVals[5] = m_probVals2[5].divide(pt[5], MathContext.DECIMAL128);
        this.sampled_p_main__pt6 = pt[6];
        this.m_probRationVals[6] = m_probVals[6].divide(pt[6], MathContext.DECIMAL128);
        this.m_varProbRationVals[6] = m_probVals2[6].divide(pt[6], MathContext.DECIMAL128);
        this.sampled_p_main__pt7 = pt[7];
        this.m_probRationVals[7] = m_probVals[7].divide(pt[7], MathContext.DECIMAL128);
        this.m_varProbRationVals[7] = m_probVals2[7].divide(pt[7], MathContext.DECIMAL128);
        this.sampled_p_main__pt8 = pt[8];
        this.m_probRationVals[8] = m_probVals[8].divide(pt[8], MathContext.DECIMAL128);
        this.m_varProbRationVals[8] = m_probVals2[8].divide(pt[8], MathContext.DECIMAL128);
        this.sampled_p_main__pt9 = pt[9];
        this.m_probRationVals[9] = m_probVals[9].divide(pt[9], MathContext.DECIMAL128);
        this.m_varProbRationVals[9] = m_probVals2[9].divide(pt[9], MathContext.DECIMAL128);
        this.sampled_p_main__pt10 = pt[10];
        this.m_probRationVals[10] = m_probVals[10].divide(pt[10], MathContext.DECIMAL128);
        this.m_varProbRationVals[10] = m_probVals2[10].divide(pt[10], MathContext.DECIMAL128);
        this.sampled_p_main__pt11 = pt[11];
        this.m_probRationVals[11] = m_probVals[11].divide(pt[11], MathContext.DECIMAL128);
        this.m_varProbRationVals[11] = m_probVals2[11].divide(pt[11], MathContext.DECIMAL128);
        this.sampled_p_main__pt12 = pt[12];
        this.m_probRationVals[12] = m_probVals[12].divide(pt[12], MathContext.DECIMAL128);
        this.m_varProbRationVals[12] = m_probVals2[12].divide(pt[12], MathContext.DECIMAL128);
        this.sampled_p_main__pt13 = pt[13];
        this.m_probRationVals[13] = m_probVals[13].divide(pt[13], MathContext.DECIMAL128);
        this.m_varProbRationVals[13] = m_probVals2[13].divide(pt[13], MathContext.DECIMAL128);
        this.sampled_p_main__pt14 = pt[14];
        this.m_probRationVals[14] = m_probVals[14].divide(pt[14], MathContext.DECIMAL128);
        this.m_varProbRationVals[14] = m_probVals2[14].divide(pt[14], MathContext.DECIMAL128);
        this.sampled_p_main__pt15 = pt[15];
        this.m_probRationVals[15] = m_probVals[15].divide(pt[15], MathContext.DECIMAL128);
        this.sampled_p_main__pt16 = pt[16];
        this.m_probRationVals[16] = m_probVals[16].divide(pt[16], MathContext.DECIMAL128);
        this.m_varProbRationVals[16] = m_probVals2[16].divide(pt[16], MathContext.DECIMAL128);
        this.sampled_p_main__pt17 = pt[17];
        this.m_probRationVals[17] = m_probVals[17].divide(pt[17], MathContext.DECIMAL128);
        this.m_varProbRationVals[17] = m_probVals2[17].divide(pt[17], MathContext.DECIMAL128);
        this.sampled_p_main__pt18 = pt[18];
        this.m_probRationVals[18] = m_probVals[18].divide(pt[18], MathContext.DECIMAL128);
        this.m_varProbRationVals[18] = m_probVals2[18].divide(pt[18], MathContext.DECIMAL128);
        this.sampled_p_main__pt19 = pt[19];
        this.m_probRationVals[19] = m_probVals[19].divide(pt[19], MathContext.DECIMAL128);
        this.m_varProbRationVals[19] = m_probVals2[19].divide(pt[19], MathContext.DECIMAL128);
        this.sampled_p_main__pt20 = pt[20];
        this.m_probRationVals[20] = m_probVals[20].divide(pt[20], MathContext.DECIMAL128);
        this.m_varProbRationVals[20] = m_probVals2[20].divide(pt[20], MathContext.DECIMAL128);
        this.sampled_p_main__pt21 = pt[21];
        this.m_probRationVals[21] = m_probVals[21].divide(pt[21], MathContext.DECIMAL128);
        this.m_varProbRationVals[21] = m_probVals2[21].divide(pt[21], MathContext.DECIMAL128);
        setVarValInit(idx_main__state, 0);
    }
    public SamplingResult run(int l) {
        int step = 0;
        while(!verify() && step < l) {
            update();
            step++;
        }
        //probComprehension();
        if (this.m_haz == 0)
            return new SamplingResult(pathProbRatio2, BigDecimal.ZERO, BigDecimal.ZERO);
        else
            return new SamplingResult(pathProbRatio2, pathVarprobRatio, pathProb);
    }

    boolean verify(){
        if(this.m_stateValPtr < 20 && (getVarVal(idx_main__state) == 7)){
            this.m_haz = 1;
            return true;
        }else{
            return false;
        }
    }
}
