package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.Map.Entry;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;

public class NPS3SingleRand implements ISampler {
final double p_tr1_f = 0.001;
final double p_tr1_r = 0.005;
final double p_cb_f = 0.001;
final double p_cb_r = ((double)(1) / (double)(5));
final double p_d_f = 0.005;
final double p_d_r = ((double)(1) / (double)(200));
final double dt = 1;
boolean formula__dbb1__COMP__power;
boolean formula__dbb1__COMP__fail;
boolean formula__diesel__COMP__on;
boolean formula__dba1__COMP__power;
boolean formula__tr1_fail__COMP__tr1_fail__fails;
boolean formula__tr2_fail__COMP__tr2_fail__fails;
boolean formula__cb1_fail__COMP__cb1_fail__fails;
final private int idx___INITCOMP____state = 0;
final private int idx_tr1__Tr1 = 1;
final private int idx_tr2__Tr2 = 2;
final private int idx_dbb1__obs = 3;
final private int idx_cb1__CB1 = 4;
final private int idx_cb2__CB2 = 5;
final private int idx_diesel__st = 6;
final private int idx_dba1__obs = 7;
final private int idx_tr1_fail__fail__state = 8;
final private int idx_tr2_fail__fail__state = 9;
final private int idx_cb1_fail__fail__state = 10;
private int [][] m_stateVal = new int [10001][11];
        int getVarVal (int varPtr){
        return this.m_stateVal[m_stateValPtr][varPtr];
        }

        void setVarVal(int varPtr, int val){
        this.m_stateVal[this.m_stateValPtr + 1][varPtr] = val;
        }
        void setVarValInit(int varPtr, int val){
        this.m_stateVal[0][varPtr] = val;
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

        void update____INITCOMP__(){
        if(true){
        setVarVal(idx___INITCOMP____state, 0);
        }

        }

        void update__tr1(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__tr1_fail__COMP__tr1_fail__fails)){
        setVarVal(idx_tr1__Tr1, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__tr1_fail__COMP__tr1_fail__fails && (getVarVal(idx_tr2__Tr2) == 1)))){
        setVarVal(idx_tr1__Tr1, 2);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__tr1_fail__COMP__tr1_fail__fails && (getVarVal(idx_tr2__Tr2) == 0)))){
        setVarVal(idx_tr1__Tr1, 1);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_tr1__Tr1, getVarVal(idx_tr1__Tr1));
        }

        }

        void update__tr2(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_dbb1__obs) > 0) && !formula__tr2_fail__COMP__tr2_fail__fails))){
        setVarVal(idx_tr2__Tr2, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_dbb1__obs) == 0) || formula__tr2_fail__COMP__tr2_fail__fails))){
        setVarVal(idx_tr2__Tr2, 0);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_tr2__Tr2, getVarVal(idx_tr2__Tr2));
        }

        }

        void update__dbb1(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && (formula__dbb1__COMP__power || formula__dba1__COMP__power))){
        setVarVal(idx_dbb1__obs, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__dbb1__COMP__power && !formula__dba1__COMP__power) && !(getVarVal(idx_dbb1__obs) == 3)))){
        setVarVal(idx_dbb1__obs, (getVarVal(idx_dbb1__obs) + 1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__dbb1__COMP__power && !formula__dba1__COMP__power) && (getVarVal(idx_dbb1__obs) == 3)))){
        setVarVal(idx_dbb1__obs, getVarVal(idx_dbb1__obs));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_dbb1__obs, getVarVal(idx_dbb1__obs));
        }

        }

        void update__cb1(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power) && (getVarVal(idx_cb2__CB2) == 0)))){
        setVarVal(idx_cb1__CB1, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__cb1_fail__COMP__cb1_fail__fails)){
        setVarVal(idx_cb1__CB1, getVarVal(idx_cb1__CB1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power) && !(getVarVal(idx_cb2__CB2) == 0)))){
        setVarVal(idx_cb1__CB1, getVarVal(idx_cb1__CB1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__cb1_fail__COMP__cb1_fail__fails && (!formula__dbb1__COMP__power && !formula__dbb1__COMP__fail)))){
        setVarVal(idx_cb1__CB1, getVarVal(idx_cb1__CB1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__cb1_fail__COMP__cb1_fail__fails && !formula__dbb1__COMP__power) && formula__dbb1__COMP__fail))){
        setVarVal(idx_cb1__CB1, 0);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_cb1__CB1, getVarVal(idx_cb1__CB1));
        }

        }

        void update__cb2(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_cb1__CB1) == 0) && formula__diesel__COMP__on))){
        setVarVal(idx_cb2__CB2, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_cb1__CB1) > 0) || !formula__diesel__COMP__on))){
        setVarVal(idx_cb2__CB2, 0);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_cb2__CB2, getVarVal(idx_cb2__CB2));
        }

        }

        void update__diesel(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__dbb1__COMP__fail)){
        setVarVal(idx_diesel__st, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__dbb1__COMP__fail && (getVarVal(idx_dba1__obs) > 0)))){
        setVarVal(idx_diesel__st, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__dbb1__COMP__fail && !(getVarVal(idx_dba1__obs) > 0)))){
        setVarVal(idx_diesel__st, getVarVal(idx_diesel__st));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_diesel__st, getVarVal(idx_diesel__st));
        }

        }

        void update__dba1(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__dba1__COMP__power && (getVarVal(idx_dba1__obs) < 6)))){
        setVarVal(idx_dba1__obs, (getVarVal(idx_dba1__obs) + 1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__dba1__COMP__power)){
        setVarVal(idx_dba1__obs, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__dba1__COMP__power && (getVarVal(idx_dba1__obs) == 6)))){
        setVarVal(idx_dba1__obs, getVarVal(idx_dba1__obs));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_dba1__obs, getVarVal(idx_dba1__obs));
        }

        }

        void update__tr1_fail(){
        if((((getVarVal(idx_tr1_fail__fail__state) == 0) || (getVarVal(idx_tr1_fail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if (sampled_p_tr1_fail__pt0.compareTo(turn) >= 1 ) {
        setVarVal(idx_tr1_fail__fail__state, 1);
        chooseTransition(m_transitionCounterIdx_p_tr1_fail__pt0);
                probUpdates ++;
        } else if (sampled_p_tr1_fail__pt1.compareTo(turn.subtract(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128)) >= 1 ) {
        setVarVal(idx_tr1_fail__fail__state, 0);
        chooseTransition(m_transitionCounterIdx_p_tr1_fail__pt1);
                probUpdates ++;
        } else {
        throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_tr1_fail__fail__state) == 0) || (getVarVal(idx_tr1_fail__fail__state) == -1)) && !true)){
        setVarVal(idx_tr1_fail__fail__state, getVarVal(idx_tr1_fail__fail__state));
        }

        if((getVarVal(idx_tr1_fail__fail__state) == 1)){
        setVarVal(idx_tr1_fail__fail__state, getVarVal(idx_tr1_fail__fail__state));
        }

        }

        void update__tr2_fail(){
        if((((getVarVal(idx_tr2_fail__fail__state) == 0) || (getVarVal(idx_tr2_fail__fail__state) == -1)) && (getVarVal(idx_tr1__Tr1) > 0))){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if (sampled_p_tr2_fail__pt0.compareTo(turn) >= 1 ) {
        setVarVal(idx_tr2_fail__fail__state, 1);
        chooseTransition(m_transitionCounterIdx_p_tr2_fail__pt0);
                probUpdates ++;
        } else if (sampled_p_tr2_fail__pt1.compareTo(turn.subtract(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128)) >= 1 ) {
        setVarVal(idx_tr2_fail__fail__state, 0);
        chooseTransition(m_transitionCounterIdx_p_tr2_fail__pt1);
                probUpdates ++;
        } else {
        throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_tr2_fail__fail__state) == 0) || (getVarVal(idx_tr2_fail__fail__state) == -1)) && !(getVarVal(idx_tr1__Tr1) > 0))){
        setVarVal(idx_tr2_fail__fail__state, getVarVal(idx_tr2_fail__fail__state));
        }

        if((getVarVal(idx_tr2_fail__fail__state) == 1)){
        setVarVal(idx_tr2_fail__fail__state, getVarVal(idx_tr2_fail__fail__state));
        }

        }

        void update__cb1_fail(){
        if((((getVarVal(idx_cb1_fail__fail__state) == 0) || (getVarVal(idx_cb1_fail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if (sampled_p_cb1_fail__pt0.compareTo(turn) >= 1 ) {
        setVarVal(idx_cb1_fail__fail__state, 1);
        chooseTransition(m_transitionCounterIdx_p_cb1_fail__pt0);
                probUpdates++;
        } else if (sampled_p_cb1_fail__pt1.compareTo(turn.subtract(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128)) >= 1 ) {
        setVarVal(idx_cb1_fail__fail__state, 0);
        chooseTransition(m_transitionCounterIdx_p_cb1_fail__pt1);
                probUpdates++;
        } else {
        throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_cb1_fail__fail__state) == 0) || (getVarVal(idx_cb1_fail__fail__state) == -1)) && !true)){
        setVarVal(idx_cb1_fail__fail__state, getVarVal(idx_cb1_fail__fail__state));
        }

        if((getVarVal(idx_cb1_fail__fail__state) == 1)){
        setVarVal(idx_cb1_fail__fail__state, getVarVal(idx_cb1_fail__fail__state));
        }

        }

        void update(){
        formula__dbb1__COMP__power = ((getVarVal(idx_tr1__Tr1) == 1) || (getVarVal(idx_tr2__Tr2) == 1));

        formula__dbb1__COMP__fail = (getVarVal(idx_dbb1__obs) == 3);

        formula__diesel__COMP__on = (getVarVal(idx_diesel__st) == 1);

        formula__dba1__COMP__power = ((formula__dbb1__COMP__power && (getVarVal(idx_cb1__CB1) == 1)) || (formula__diesel__COMP__on && (getVarVal(idx_cb2__CB2) == 1)));

        formula__tr1_fail__COMP__tr1_fail__fails = (getVarVal(idx_tr1_fail__fail__state) == 1);

        formula__tr2_fail__COMP__tr2_fail__fails = (getVarVal(idx_tr2_fail__fail__state) == 1);

        formula__cb1_fail__COMP__cb1_fail__fails = (getVarVal(idx_cb1_fail__fail__state) == 1);

        update____INITCOMP__();
        update__tr1();
        update__tr2();
        update__dbb1();
        update__cb1();
        update__cb2();
        update__diesel();
        update__dba1();
        update__tr1_fail();
        update__tr2_fail();
        update__cb1_fail();

        this.m_stateValPtr++;
        formula__dbb1__COMP__power = ((getVarVal(idx_tr1__Tr1) == 1) || (getVarVal(idx_tr2__Tr2) == 1));

        formula__dbb1__COMP__fail = (getVarVal(idx_dbb1__obs) == 3);

        formula__diesel__COMP__on = (getVarVal(idx_diesel__st) == 1);

        formula__dba1__COMP__power = ((formula__dbb1__COMP__power && (getVarVal(idx_cb1__CB1) == 1)) || (formula__diesel__COMP__on && (getVarVal(idx_cb2__CB2) == 1)));

        formula__tr1_fail__COMP__tr1_fail__fails = (getVarVal(idx_tr1_fail__fail__state) == 1);

        formula__tr2_fail__COMP__tr2_fail__fails = (getVarVal(idx_tr2_fail__fail__state) == 1);

        formula__cb1_fail__COMP__cb1_fail__fails = (getVarVal(idx_cb1_fail__fail__state) == 1);


        }
final BigDecimal p_tr1_fail__pt0 = new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
        BigDecimal sampled_p_tr1_fail__pt0 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_tr1_fail__pt0 = 0;
final BigDecimal p_tr1_fail__pt1 = new BigDecimal("1").subtract(new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
        BigDecimal sampled_p_tr1_fail__pt1 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_tr1_fail__pt1 = 1;
final BigDecimal p_tr2_fail__pt0 = new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
        BigDecimal sampled_p_tr2_fail__pt0 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_tr2_fail__pt0 = 2;
final BigDecimal p_tr2_fail__pt1 = new BigDecimal("1").subtract(new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
        BigDecimal sampled_p_tr2_fail__pt1 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_tr2_fail__pt1 = 3;
final BigDecimal p_cb1_fail__pt0 = new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
        BigDecimal sampled_p_cb1_fail__pt0 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_cb1_fail__pt0 = 4;
final BigDecimal p_cb1_fail__pt1 = new BigDecimal("1").subtract(new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
        BigDecimal sampled_p_cb1_fail__pt1 = BigDecimal.ZERO;
final int m_transitionCounterIdx_p_cb1_fail__pt1 = 5;


private int[] m_transitionCounter = new int[6];
private BigDecimal[] m_probRationVals = new BigDecimal[6];
private BigDecimal[] m_varProbRationVals = new BigDecimal[6];
private final BigDecimal[] m_probVals = {
        p_tr1_fail__pt0,
        p_tr1_fail__pt1,
        p_tr2_fail__pt0,
        p_tr2_fail__pt1,
        p_cb1_fail__pt0,
        p_cb1_fail__pt1
        };

private final BigDecimal[] m_probVals2 = {
        p_tr1_fail__pt0.pow(2),
        p_tr1_fail__pt1.pow(2),
        p_tr2_fail__pt0.pow(2),
        p_tr2_fail__pt1.pow(2),
        p_cb1_fail__pt0.pow(2),
        p_cb1_fail__pt1.pow(2)
        };

public NPS3SingleRand(final BigDecimal[] pt){
        this.sampled_p_tr1_fail__pt0 = pt[0];
        this.m_probRationVals[0] = m_probVals[0].divide(pt[0], MathContext.DECIMAL128);
        this.m_varProbRationVals[0] = m_probVals2[0].divide(pt[0], MathContext.DECIMAL128);
        this.sampled_p_tr1_fail__pt1 = pt[1];
        this.m_probRationVals[1] = m_probVals[1].divide(pt[1], MathContext.DECIMAL128);
        this.m_varProbRationVals[1] = m_probVals2[1].divide(pt[1], MathContext.DECIMAL128);
        this.sampled_p_tr2_fail__pt0 = pt[2];
        this.m_probRationVals[2] = m_probVals[2].divide(pt[2], MathContext.DECIMAL128);
        this.m_varProbRationVals[2] = m_probVals2[2].divide(pt[2], MathContext.DECIMAL128);
        this.sampled_p_tr2_fail__pt1 = pt[3];
        this.m_probRationVals[3] = m_probVals[3].divide(pt[3], MathContext.DECIMAL128);
        this.m_varProbRationVals[3] = m_probVals2[3].divide(pt[3], MathContext.DECIMAL128);
        this.sampled_p_cb1_fail__pt0 = pt[4];
        this.m_probRationVals[4] = m_probVals[4].divide(pt[4], MathContext.DECIMAL128);
        this.m_varProbRationVals[4] = m_probVals2[4].divide(pt[4], MathContext.DECIMAL128);
        this.sampled_p_cb1_fail__pt1 = pt[5];
        this.m_probRationVals[5] = m_probVals[5].divide(pt[5], MathContext.DECIMAL128);
        this.m_varProbRationVals[5] = m_probVals2[5].divide(pt[5], MathContext.DECIMAL128);
        setVarValInit(idx___INITCOMP____state, 1);
        setVarValInit(idx_tr1__Tr1, 1);
        setVarValInit(idx_tr2__Tr2, 0);
        setVarValInit(idx_dbb1__obs, 0);
        setVarValInit(idx_cb1__CB1, 1);
        setVarValInit(idx_cb2__CB2, 0);
        setVarValInit(idx_diesel__st, 0);
        setVarValInit(idx_dba1__obs, 0);
        setVarValInit(idx_tr1_fail__fail__state, -1);
        setVarValInit(idx_tr2_fail__fail__state, -1);
        setVarValInit(idx_cb1_fail__fail__state, -1);
        }
        int power = 1, lam = 1;
        int idx_tortoise = 0;

        public boolean cycle(){

                if(m_stateValPtr == 0)
                        return false;

                if (!Arrays.equals(m_stateVal[idx_tortoise], m_stateVal[m_stateValPtr + 1])) {

                        return false;
                }else {
                        System.out.println("Cyclce DETETCTED !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
                        return true;
                }
        }

        private boolean detCycle(){
                if(m_stateValPtr < 2 || power != lam)
                        return false;
                if (probUpdates == 0) {
                        if (power == lam){
                                power *= 2;
                                lam = 0;
                                lam ++;
                        } else{
                                lam++;
                                return false;
                        }
                        if (Arrays.deepEquals(new Object[]{m_stateVal[m_stateValPtr - 1]}, new Object[]{m_stateVal[m_stateValPtr]})) {
                                return true;
                        }
                }
                return false;
        }
        int probUpdates = 0;
public SamplingResult run(int l) {
        int step = 0;
        while(!verify() && step < l && !detCycle()) {
                probUpdates = 0;
                update();
                step++;
        }
        probComprehension();
        System.out.println(step);
        if (this.m_haz == 0)
                return new SamplingResult(pathProbRatio, BigDecimal.ZERO, BigDecimal.ZERO);
        else
                return new SamplingResult(pathProbRatio, pathVarprobRatio, pathProb);
}

        boolean verify(){
                if(this.m_stateValPtr < (50 + 1) && (getVarVal(idx_dba1__obs) == 6)){
                        this.m_haz = 1;
                        return true;
                }else{
                        return false;
                }
        }
}
