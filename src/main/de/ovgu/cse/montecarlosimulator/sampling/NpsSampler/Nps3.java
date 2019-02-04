package de.ovgu.cse.montecarlosimulator.sampling.NpsSampler;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.HashMap;
import org.apache.commons.lang.ArrayUtils;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;

public class Nps3 {
    final double p_tr1_f = 0.5;
    final double p_tr1_r = 0.5;
    final double p_cb_f = 0.5;
    final double p_cb_r = 0.5;
    final double p_d_f = 0.1;
    final double p_d_r = 0.5;
    final double dt = 1;
    boolean formula__dbb1__COMP__power;
    boolean formula__dbb1__COMP__fail;
    boolean formula__diesel__COMP__on;
    boolean formula__dba1__COMP__power;
    boolean formula__tr1_fail__COMP__tr1_fail__fails;
    boolean formula__tr2_fail__COMP__tr2_fail__fails;
    boolean formula__cb1_fail__COMP__cb1_fail__fails;
    boolean formula__cb2_fail__COMP__cb2_fail__fails;
    boolean formula__diesel_fail__COMP__diesel_fail__fails;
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
    final private int idx_cb2_fail__fail__state = 11;
    final private int idx_diesel_fail__fail__state = 12;
    private int [][] m_stateVal = new int [13][1001];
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
    private BigDecimal path_prob = BigDecimal.ONE;
    private BigDecimal path_prob_ratio = BigDecimal.ONE;
    private BigDecimal path_Varprob_ratio = BigDecimal.ONE;
    private double m_haz = 0;
    private void addProbRation(BigDecimal prob){
        path_prob_ratio = prob.multiply(path_prob_ratio, MathContext.DECIMAL128);
    }
    private void addVarProbRation(BigDecimal prob){
        path_Varprob_ratio = prob.multiply(path_Varprob_ratio, MathContext.DECIMAL128);
    }
    private void addProb(BigDecimal prob){
        this.path_prob = this.path_prob.multiply(prob);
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
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__cb2_fail__COMP__cb2_fail__fails && (getVarVal(idx_cb1__CB1) == 0)) && formula__diesel__COMP__on))){
            setVarVal(idx_cb2__CB2, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__cb2_fail__COMP__cb2_fail__fails && ((getVarVal(idx_cb1__CB1) > 0) || !formula__diesel__COMP__on)))){
            setVarVal(idx_cb2__CB2, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__cb2_fail__COMP__cb2_fail__fails)){
            setVarVal(idx_cb2__CB2, getVarVal(idx_cb2__CB2));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
            setVarVal(idx_cb2__CB2, getVarVal(idx_cb2__CB2));
        }

    }

    void update__diesel(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__diesel_fail__COMP__diesel_fail__fails && formula__dbb1__COMP__fail))){
            setVarVal(idx_diesel__st, 1);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (formula__diesel_fail__COMP__diesel_fail__fails || (!formula__dbb1__COMP__fail && (getVarVal(idx_dba1__obs) > 0))))){
            setVarVal(idx_diesel__st, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__diesel_fail__COMP__diesel_fail__fails && !formula__dbb1__COMP__fail) && !(getVarVal(idx_dba1__obs) > 0)))){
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
            if(sampled_p_tr1_fail__pt0.compareTo(turn.subtract(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_tr1_fail__fail__state, 1);
                addProbRation(L_p_tr1_fail__pt0);
                addVarProbRation(vL_p_tr1_fail__pt0);
                addProb(p_tr1_fail__pt0);

            }else if(sampled_p_tr1_fail__pt1.compareTo(turn.subtract(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128).subtract(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_tr1_fail__fail__state, 0);
                addProbRation(L_p_tr1_fail__pt1);
                addVarProbRation(vL_p_tr1_fail__pt1);
                addProb(p_tr1_fail__pt1);

            }else {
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
            if(sampled_p_tr2_fail__pt0.compareTo(turn.subtract(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_tr2_fail__fail__state, 1);
                addProbRation(L_p_tr2_fail__pt0);
                addVarProbRation(vL_p_tr2_fail__pt0);
                addProb(p_tr2_fail__pt0);

            }else if(sampled_p_tr2_fail__pt1.compareTo(turn.subtract(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128).subtract(sampled_p_tr2_fail__pt1, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_tr2_fail__fail__state, 0);
                addProbRation(L_p_tr2_fail__pt1);
                addVarProbRation(vL_p_tr2_fail__pt1);
                addProb(p_tr2_fail__pt1);

            }else {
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
            if(sampled_p_cb1_fail__pt0.compareTo(turn.subtract(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_cb1_fail__fail__state, 1);
                addProbRation(L_p_cb1_fail__pt0);
                addVarProbRation(vL_p_cb1_fail__pt0);
                addProb(p_cb1_fail__pt0);

            }else if(sampled_p_cb1_fail__pt1.compareTo(turn.subtract(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128).subtract(sampled_p_cb1_fail__pt1, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_cb1_fail__fail__state, 0);
                addProbRation(L_p_cb1_fail__pt1);
                addVarProbRation(vL_p_cb1_fail__pt1);
                addProb(p_cb1_fail__pt1);

            }else {
                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_cb1_fail__fail__state) == 0) || (getVarVal(idx_cb1_fail__fail__state) == -1)) && !true)){
            setVarVal(idx_cb1_fail__fail__state, getVarVal(idx_cb1_fail__fail__state));
        }

        if((getVarVal(idx_cb1_fail__fail__state) == 1)){
            setVarVal(idx_cb1_fail__fail__state, getVarVal(idx_cb1_fail__fail__state));
        }

    }

    void update__cb2_fail(){
        if((((getVarVal(idx_cb2_fail__fail__state) == 0) || (getVarVal(idx_cb2_fail__fail__state) == -1)) && true)){
            BigDecimal turn = new BigDecimal(dice.nextDouble());
            if(sampled_p_cb2_fail__pt0.compareTo(turn.subtract(sampled_p_cb2_fail__pt0, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_cb2_fail__fail__state, 1);
                addProbRation(L_p_cb2_fail__pt0);
                addVarProbRation(vL_p_cb2_fail__pt0);
                addProb(p_cb2_fail__pt0);

            }else if(sampled_p_cb2_fail__pt1.compareTo(turn.subtract(sampled_p_cb2_fail__pt0, MathContext.DECIMAL128).subtract(sampled_p_cb2_fail__pt1, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_cb2_fail__fail__state, 0);
                addProbRation(L_p_cb2_fail__pt1);
                addVarProbRation(vL_p_cb2_fail__pt1);
                addProb(p_cb2_fail__pt1);

            }else {
                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_cb2_fail__fail__state) == 0) || (getVarVal(idx_cb2_fail__fail__state) == -1)) && !true)){
            setVarVal(idx_cb2_fail__fail__state, getVarVal(idx_cb2_fail__fail__state));
        }

        if((getVarVal(idx_cb2_fail__fail__state) == 1)){
            setVarVal(idx_cb2_fail__fail__state, getVarVal(idx_cb2_fail__fail__state));
        }

    }

    void update__diesel_fail(){
        if((((getVarVal(idx_diesel_fail__fail__state) == 0) || (getVarVal(idx_diesel_fail__fail__state) == -1)) && (getVarVal(idx_tr1__Tr1) > 0))){
            BigDecimal turn = new BigDecimal(dice.nextDouble());
            if(sampled_p_diesel_fail__pt0.compareTo(turn.subtract(sampled_p_diesel_fail__pt0, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_diesel_fail__fail__state, 1);
                addProbRation(L_p_diesel_fail__pt0);
                addVarProbRation(vL_p_diesel_fail__pt0);
                addProb(p_diesel_fail__pt0);

            }else if(sampled_p_diesel_fail__pt1.compareTo(turn.subtract(sampled_p_diesel_fail__pt0, MathContext.DECIMAL128).subtract(sampled_p_diesel_fail__pt1, MathContext.DECIMAL128)) <= 1 ){
                setVarVal(idx_diesel_fail__fail__state, 0);
                addProbRation(L_p_diesel_fail__pt1);
                addVarProbRation(vL_p_diesel_fail__pt1);
                addProb(p_diesel_fail__pt1);

            }else {
                throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_diesel_fail__fail__state) == 0) || (getVarVal(idx_diesel_fail__fail__state) == -1)) && !(getVarVal(idx_tr1__Tr1) > 0))){
            setVarVal(idx_diesel_fail__fail__state, getVarVal(idx_diesel_fail__fail__state));
        }

        if((getVarVal(idx_diesel_fail__fail__state) == 1)){
            setVarVal(idx_diesel_fail__fail__state, getVarVal(idx_diesel_fail__fail__state));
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

        formula__cb2_fail__COMP__cb2_fail__fails = (getVarVal(idx_cb2_fail__fail__state) == 1);

        formula__diesel_fail__COMP__diesel_fail__fails = (getVarVal(idx_diesel_fail__fail__state) == 1);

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
        update__cb2_fail();
        update__diesel_fail();



    }

    final BigDecimal p_tr1_fail__pt1= new BigDecimal("1").subtract(new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_tr1_fail__pt1 = BigDecimal.ZERO;
    BigDecimal L_p_tr1_fail__pt1;
    BigDecimal vL_p_tr1_fail__pt1;
    final BigDecimal p_cb1_fail__pt1= new BigDecimal("1").subtract(new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_cb1_fail__pt1 = BigDecimal.ZERO;
    BigDecimal L_p_cb1_fail__pt1;
    BigDecimal vL_p_cb1_fail__pt1;
    final BigDecimal p_diesel_fail__pt0= new BigDecimal(p_d_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
    BigDecimal sampled_p_diesel_fail__pt0 = BigDecimal.ZERO;
    BigDecimal L_p_diesel_fail__pt0;
    BigDecimal vL_p_diesel_fail__pt0;
    final BigDecimal p_cb1_fail__pt0= new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
    BigDecimal sampled_p_cb1_fail__pt0 = BigDecimal.ZERO;
    BigDecimal L_p_cb1_fail__pt0;
    BigDecimal vL_p_cb1_fail__pt0;
    final BigDecimal p_diesel_fail__pt1= new BigDecimal("1").subtract(new BigDecimal(p_d_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_diesel_fail__pt1 = BigDecimal.ZERO;
    BigDecimal L_p_diesel_fail__pt1;
    BigDecimal vL_p_diesel_fail__pt1;
    final BigDecimal p_tr1_fail__pt0= new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
    BigDecimal sampled_p_tr1_fail__pt0 = BigDecimal.ZERO;
    BigDecimal L_p_tr1_fail__pt0;
    BigDecimal vL_p_tr1_fail__pt0;
    final BigDecimal p_cb2_fail__pt1= new BigDecimal("1").subtract(new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_cb2_fail__pt1 = BigDecimal.ZERO;
    BigDecimal L_p_cb2_fail__pt1;
    BigDecimal vL_p_cb2_fail__pt1;
    final BigDecimal p_tr2_fail__pt0= new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
    BigDecimal sampled_p_tr2_fail__pt0 = BigDecimal.ZERO;
    BigDecimal L_p_tr2_fail__pt0;
    BigDecimal vL_p_tr2_fail__pt0;
    final BigDecimal p_tr2_fail__pt1= new BigDecimal("1").subtract(new BigDecimal(p_tr1_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128), MathContext.DECIMAL128);
    BigDecimal sampled_p_tr2_fail__pt1 = BigDecimal.ZERO;
    BigDecimal L_p_tr2_fail__pt1;
    BigDecimal vL_p_tr2_fail__pt1;
    final BigDecimal p_cb2_fail__pt0= new BigDecimal(p_cb_f).multiply(new BigDecimal(dt), MathContext.DECIMAL128);
    BigDecimal sampled_p_cb2_fail__pt0 = BigDecimal.ZERO;
    BigDecimal L_p_cb2_fail__pt0;
    BigDecimal vL_p_cb2_fail__pt0;
    public Nps3(BigDecimal[] pt){
//        this.sampled_p_tr1_fail__pt0 = pt[5];
//        this.sampled_p_tr1_fail__pt1 = pt[0];
//        this.sampled_p_tr2_fail__pt0 = pt[7];
//        this.sampled_p_tr2_fail__pt1 = pt[8];
//        this.sampled_p_cb1_fail__pt0 = pt[3];
//        this.sampled_p_cb1_fail__pt1 = pt[1];
//        this.sampled_p_cb2_fail__pt0 = pt[9];
//        this.sampled_p_cb2_fail__pt1 = pt[6];
//        this.sampled_p_diesel_fail__pt0 = pt[2];
//        this.sampled_p_diesel_fail__pt1 = pt[4];

        this.sampled_p_tr1_fail__pt0 = pt[0];
        this.sampled_p_tr1_fail__pt1 = pt[1];
        this.sampled_p_tr2_fail__pt0 = pt[2];
        this.sampled_p_tr2_fail__pt1 = pt[3];
        this.sampled_p_cb1_fail__pt0 = pt[4];
        this.sampled_p_cb1_fail__pt1 = pt[5];
        this.sampled_p_cb2_fail__pt0 = pt[6];
        this.sampled_p_cb2_fail__pt1 = pt[7];
        this.sampled_p_diesel_fail__pt0 = pt[8];
        this.sampled_p_diesel_fail__pt1 = pt[9];

        this.L_p_tr1_fail__pt1 = p_tr1_fail__pt1.divide(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_tr1_fail__pt1 = p_tr1_fail__pt1.pow(2).divide(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128);

        this.L_p_cb1_fail__pt1 = p_cb1_fail__pt1.divide(sampled_p_cb1_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_cb1_fail__pt1 = p_cb1_fail__pt1.pow(2).divide(sampled_p_cb1_fail__pt1, MathContext.DECIMAL128);

        this.L_p_diesel_fail__pt0 = p_diesel_fail__pt0.divide(sampled_p_diesel_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_diesel_fail__pt0 = p_diesel_fail__pt0.pow(2).divide(sampled_p_diesel_fail__pt0, MathContext.DECIMAL128);

        this.L_p_cb1_fail__pt0 = p_cb1_fail__pt0.divide(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_cb1_fail__pt0 = p_cb1_fail__pt0.pow(2).divide(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128);

        this.L_p_diesel_fail__pt1 = p_diesel_fail__pt1.divide(sampled_p_diesel_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_diesel_fail__pt1 = p_diesel_fail__pt1.pow(2).divide(sampled_p_diesel_fail__pt1, MathContext.DECIMAL128);

        this.L_p_tr1_fail__pt0 = p_tr1_fail__pt0.divide(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_tr1_fail__pt0 = p_tr1_fail__pt0.pow(2).divide(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128);

        this.L_p_cb2_fail__pt1 = p_cb2_fail__pt1.divide(sampled_p_cb2_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_cb2_fail__pt1 = p_cb2_fail__pt1.pow(2).divide(sampled_p_cb2_fail__pt1, MathContext.DECIMAL128);

        this.L_p_tr2_fail__pt0 = p_tr2_fail__pt0.divide(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_tr2_fail__pt0 = p_tr2_fail__pt0.pow(2).divide(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128);

        this.L_p_tr2_fail__pt1 = p_tr2_fail__pt1.divide(sampled_p_tr2_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_tr2_fail__pt1 = p_tr2_fail__pt1.pow(2).divide(sampled_p_tr2_fail__pt1, MathContext.DECIMAL128);

        this.L_p_cb2_fail__pt0 = p_cb2_fail__pt0.divide(sampled_p_cb2_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_cb2_fail__pt0 = p_cb2_fail__pt0.pow(2).divide(sampled_p_cb2_fail__pt0, MathContext.DECIMAL128);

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
        setVarValInit(idx_cb2_fail__fail__state, -1);
        setVarValInit(idx_diesel_fail__fail__state, -1);
    }
    public SamplingResult run(int l ){
        int step = 0;
        while(!verify() && step < l) {
            update();
            this.m_stateValPtr++;
            step++;
        }
        if (this.m_haz == 0)
            return new SamplingResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        else
            return new SamplingResult(path_prob_ratio, path_Varprob_ratio, path_prob);
    }

    boolean verify(){
        if(this.m_stateValPtr <= (100 + 1) && (getVarVal(idx_dba1__obs) == 6)){
            this.m_haz = 1;
            return true;
        }else{
            return false;
        }
    }
}
