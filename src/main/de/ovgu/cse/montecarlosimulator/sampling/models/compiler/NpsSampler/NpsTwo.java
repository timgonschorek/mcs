package de.ovgu.cse.montecarlosimulator.sampling.models.compiler.NpsSampler;

import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.ISimulatorModel;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

public class NpsTwo implements ISimulatorModel {
    public NpsTwo(BigDecimal[] pt){

        this.sampled_p_tr1_fail__pt0 = pt[0];
        this.sampled_p_tr1_fail__pt1 = pt[1];
        this.sampled_p_tr2_fail__pt2 = pt[2];
        this.sampled_p_tr2_fail__pt3 = pt[3];
        this.sampled_p_cb1_fail__pt4 = pt[4];
        this.sampled_p_cb1_fail__pt5 = pt[5];

        this.L_p_tr1_fail__pt0 = p_tr1_fail__pt0.divide(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128);
        this.L_p_tr1_fail__pt1 = p_tr1_fail__pt1.divide(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128);
        this.L_p_tr2_fail__pt2 = p_tr2_fail__pt2.divide(sampled_p_tr2_fail__pt2, MathContext.DECIMAL128);
        this.L_p_tr2_fail__pt3 = p_tr2_fail__pt3.divide(sampled_p_tr2_fail__pt3, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt4 = p_cb1_fail__pt4.divide(sampled_p_cb1_fail__pt4, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt5 = p_cb1_fail__pt5.divide(sampled_p_cb1_fail__pt5, MathContext.DECIMAL128);

        this.vL_p_tr1_fail__pt0 = p_tr1_fail__pt0.pow(2).divide(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128);
        this.vL_p_tr1_fail__pt1 = p_tr1_fail__pt1.pow(2).divide(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128);
        this.vL_p_tr2_fail__pt2 = p_tr2_fail__pt2.pow(2).divide(sampled_p_tr2_fail__pt2, MathContext.DECIMAL128);
        this.vL_p_tr2_fail__pt3 = p_tr2_fail__pt3.pow(2).divide(sampled_p_tr2_fail__pt3, MathContext.DECIMAL128);
        this.vL_p_cb1_fail__pt4 = p_cb1_fail__pt4.pow(2).divide(sampled_p_cb1_fail__pt4, MathContext.DECIMAL128);
        this.vL_p_cb1_fail__pt5 = p_cb1_fail__pt5.pow(2).divide(sampled_p_cb1_fail__pt5, MathContext.DECIMAL128);

        setVarValInit(idx_tr1_fail_fail__state, -1);
        setVarValInit(idx_tr1_fail_fail__state, -1);
        setVarValInit(idx_tr2_fail_fail__state, -1);
        setVarValInit(idx_tr2_fail_fail__state, -1);
        setVarValInit(idx_cb1_fail_fail__state, -1);
        setVarValInit(idx_cb1_fail_fail__state, -1);
        setVarValInit(idx___INITCOMP___state, 1);
        setVarValInit(idx_tr1_Tr1, 1);
        setVarValInit(idx_tr2_Tr2, 0);
        setVarValInit(idx_dbb1_obs, 0);
        setVarValInit(idx_cb1_CB1, 1);
        setVarValInit(idx_cb2_CB2, 0);
        setVarValInit(idx_diesel_st, 0);
        setVarValInit(idx_dba1_obs, 0);
        setVarValInit(idx_tr1_fail_fail__state, -1);
        setVarValInit(idx_tr2_fail_fail__state, -1);
        setVarValInit(idx_cb1_fail_fail__state, -1);

    }
    public int getLengthOfPath(){
        return this.m_stateValPtr;
    }
    public int[][] getPath(){
        return this.m_stateVal;
    }
    private int [][] m_stateVal = new int [11][101];
    private int m_stateValPtr = 0;
    private Random dice = new Random();

    private BigDecimal path_prob = new BigDecimal("1");
    private BigDecimal path_prob_ratio = new BigDecimal(1);
    private BigDecimal path_Varprob_ratio = new BigDecimal(1);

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

    public BigDecimal getPath_prob(){
        return this.path_prob;
    }

    final private int idx___INITCOMP___state = 0;
    final private int idx_tr1_Tr1 = 1;
    final private int idx_tr2_Tr2 = 2;
    final private int idx_dbb1_obs = 3;
    final private int idx_cb1_CB1 = 4;
    final private int idx_cb2_CB2 = 5;
    final private int idx_diesel_st = 6;
    final private int idx_dba1_obs = 7;
    final private int idx_tr1_fail_fail__state = 8;
    final private int idx_tr2_fail_fail__state = 9;
    final private int idx_cb1_fail_fail__state = 10;

    private int get___INITCOMP___state(){ return m_stateVal[idx___INITCOMP___state][m_stateValPtr]; }
    private int get_tr1_Tr1(){ return m_stateVal[idx_tr1_Tr1][m_stateValPtr]; }
    private int get_tr2_Tr2(){ return m_stateVal[idx_tr2_Tr2][m_stateValPtr]; }
    private int get_dbb1_obs(){ return m_stateVal[idx_dbb1_obs][m_stateValPtr]; }
    private int get_cb1_CB1(){ return m_stateVal[idx_cb1_CB1][m_stateValPtr]; }
    private int get_cb2_CB2(){ return m_stateVal[idx_cb2_CB2][m_stateValPtr]; }
    private int get_diesel_st(){ return m_stateVal[idx_diesel_st][m_stateValPtr]; }
    private int get_dba1_obs(){ return m_stateVal[idx_dba1_obs][m_stateValPtr]; }
    private int get_tr1_fail_fail__state(){ return m_stateVal[idx_tr1_fail_fail__state][m_stateValPtr]; }
    private int get_tr2_fail_fail__state(){ return m_stateVal[idx_tr2_fail_fail__state][m_stateValPtr]; }
    private int get_cb1_fail_fail__state(){ return m_stateVal[idx_cb1_fail_fail__state][m_stateValPtr]; }

    final BigDecimal p_tr1_f = new BigDecimal("0.000001");
    final BigDecimal p_tr1_r = new BigDecimal("0.000001");
    final BigDecimal p_cb_f = new BigDecimal("0.000001");
    final BigDecimal p_cb_r = new BigDecimal("1").divide(new BigDecimal("5"));
    final BigDecimal p_d_f = new BigDecimal("0.5");
    final BigDecimal p_d_r = new BigDecimal("1").divide(new BigDecimal("200"));
    final BigDecimal dt = new BigDecimal("1");

    final BigDecimal p_tr1_fail__pt0 = p_tr1_f.multiply(dt);
    BigDecimal sampled_p_tr1_fail__pt0 = new BigDecimal(0);
    BigDecimal L_p_tr1_fail__pt0;
    BigDecimal vL_p_tr1_fail__pt0;

    final BigDecimal p_tr1_fail__pt1 = new BigDecimal("1").subtract(p_tr1_f).multiply(dt);
    BigDecimal sampled_p_tr1_fail__pt1 = new BigDecimal(0);
    BigDecimal L_p_tr1_fail__pt1;
    BigDecimal vL_p_tr1_fail__pt1;

    final BigDecimal p_tr2_fail__pt2 = p_tr1_f.multiply(dt);
    BigDecimal sampled_p_tr2_fail__pt2 = new BigDecimal(0);
    BigDecimal L_p_tr2_fail__pt2;
    BigDecimal vL_p_tr2_fail__pt2;

    final BigDecimal p_tr2_fail__pt3 = new BigDecimal("1").subtract(p_tr1_f).multiply(dt);
    BigDecimal sampled_p_tr2_fail__pt3 = new BigDecimal(0);
    BigDecimal L_p_tr2_fail__pt3;
    BigDecimal vL_p_tr2_fail__pt3;

    final BigDecimal p_cb1_fail__pt4 = p_cb_f.multiply(dt);
    BigDecimal sampled_p_cb1_fail__pt4 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt4;
    BigDecimal vL_p_cb1_fail__pt4;

    final BigDecimal p_cb1_fail__pt5 = new BigDecimal(1).subtract(p_cb_f).multiply(dt);
    BigDecimal sampled_p_cb1_fail__pt5 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt5;
    BigDecimal vL_p_cb1_fail__pt5;

    boolean formula__dbb1__COMP__power;
    boolean formula__dbb1__COMP__fail;
    boolean formula__diesel__COMP__on;
    boolean formula__dba1__COMP__power;
    boolean formula__tr1_fail__COMP__tr1_fail__fails;
    boolean formula__tr2_fail__COMP__tr2_fail__fails;
    boolean formula__cb1_fail__COMP__cb1_fail__fails;

    int getVarVal (int varPtr){
        return this.m_stateVal[varPtr][m_stateValPtr];
    }

    void setVarVal(int varPtr, int val){
        this.m_stateVal[varPtr][this.m_stateValPtr + 1] = val;
    }
    void setVarValInit(int varPtr, int val){
        this.m_stateVal[varPtr][0] = val;
    }

    public SamplingResult run(int l ){
        int step = 0;
        while(!verify() && step < l) {
            update();
            this.m_stateValPtr++;
            step++;
        }

        if (this.m_haz == 0)
            return new SamplingResult(new BigDecimal("0"), new BigDecimal("0"), new BigDecimal("0"));
        else
            return new SamplingResult(path_prob_ratio, path_Varprob_ratio, path_prob);
    }
    boolean verify(){
//        System.out.println(this.m_stateValPtr);
//        try {
//            System.out.println(get_dba1_obs().toString());
//        }catch (NullPointerException e){
//            System.out.println("cought!");
//        }
        if((get_dba1_obs() == 6)){
            this.m_haz = 1;
            return true;
        }else{
            return false;
        }
    }

    void update(){
        formula__dbb1__COMP__power = (get_tr1_Tr1() == 1) || (get_tr2_Tr2() == 1);
        formula__dbb1__COMP__fail = (get_dbb1_obs() == 3);
        formula__diesel__COMP__on = (get_diesel_st() == 1);
        formula__dba1__COMP__power = formula__dbb1__COMP__power && (get_cb1_CB1() == 1) || formula__diesel__COMP__on && (get_cb2_CB2() == 1);
        formula__tr1_fail__COMP__tr1_fail__fails = (get_tr1_fail_fail__state() == 1);
        formula__tr2_fail__COMP__tr2_fail__fails = (get_tr2_fail_fail__state() == 1);
        formula__cb1_fail__COMP__cb1_fail__fails = (get_cb1_fail_fail__state() == 1);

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
    }

    private void update____INITCOMP__(){
        if(true){
            setVarVal(idx___INITCOMP___state, 0);
        }
    }

    private void update__tr1(){
        if((get___INITCOMP___state() == 0) && formula__tr1_fail__COMP__tr1_fail__fails){
            setVarVal(idx_tr1_Tr1, 0);
        }
        if((get___INITCOMP___state() == 0) && !formula__tr1_fail__COMP__tr1_fail__fails && (get_tr2_Tr2() == 1)){
            setVarVal(idx_tr1_Tr1, 2);
        }
        if((get___INITCOMP___state() == 0) && !formula__tr1_fail__COMP__tr1_fail__fails && (get_tr2_Tr2() == 0)){
            setVarVal(idx_tr1_Tr1, 1);
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_tr1_Tr1, get_tr1_Tr1());
        }
    }

    private void update__tr2(){
        if((get___INITCOMP___state() == 0) && (get_dbb1_obs() > 0) && !formula__tr2_fail__COMP__tr2_fail__fails){
            setVarVal(idx_tr2_Tr2, 1);
        }
        if((get___INITCOMP___state() == 0) && (get_dbb1_obs() == 0 || formula__tr2_fail__COMP__tr2_fail__fails)){
            setVarVal(idx_tr2_Tr2, 0);
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_tr2_Tr2, get_tr2_Tr2());
        }
    }

    private void update__dbb1(){
        if((get___INITCOMP___state() == 0) && (formula__dbb1__COMP__power || formula__dba1__COMP__power)){
            setVarVal(idx_dbb1_obs, 0);
        }
        if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__power && !formula__dba1__COMP__power && !(get_dbb1_obs() == 3)){
            setVarVal(idx_dbb1_obs, get_dbb1_obs() + 1);
        }
        if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__power && !formula__dba1__COMP__power && (get_dbb1_obs() == 3)){
            setVarVal(idx_dbb1_obs, get_dbb1_obs());
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_dbb1_obs, get_dbb1_obs());
        }
    }

    private void update__cb1(){
        if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power && (get_cb2_CB2() == 0)){
            setVarVal(idx_cb1_CB1, 1);
        }
        if((get___INITCOMP___state() == 0) && formula__cb1_fail__COMP__cb1_fail__fails){
            setVarVal(idx_cb1_CB1, get_cb1_CB1());
        }
        if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power && !(get_cb2_CB2() == 0)){
            setVarVal(idx_cb1_CB1, get_cb1_CB1());
        }
        if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && !formula__dbb1__COMP__power && !formula__dbb1__COMP__fail){
            setVarVal(idx_cb1_CB1, get_cb1_CB1());
        }
        if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && !formula__dbb1__COMP__power && formula__dbb1__COMP__fail){
            setVarVal(idx_cb1_CB1, 0);
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_cb1_CB1, get_cb1_CB1());
        }
    }

    private void update__cb2(){
        if((get___INITCOMP___state() == 0) && (get_cb1_CB1() == 0) && formula__diesel__COMP__on){
            setVarVal(idx_cb2_CB2, 1);
        }
        if((get___INITCOMP___state() == 0) && ((get_cb1_CB1() > 0) || !formula__diesel__COMP__on)){
            setVarVal(idx_cb2_CB2, 0);
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_cb2_CB2, get_cb2_CB2());
        }
    }

    private void update__diesel(){
        if((get___INITCOMP___state() == 0) && formula__dbb1__COMP__fail){
            setVarVal(idx_diesel_st, 1);
        }
        if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__fail && (get_dba1_obs() > 0)){
            setVarVal(idx_diesel_st, 0);
        }
        if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__fail && !(get_dba1_obs() > 0)){
            setVarVal(idx_diesel_st, get_diesel_st());
        }
        if((get___INITCOMP___state() == 1)){
            setVarVal(idx_diesel_st, get_diesel_st());
        }
    }

    private void update__dba1(){
        if((get___INITCOMP___state() == 0) && !formula__dba1__COMP__power && (get_dba1_obs() < 6)){
            setVarVal(idx_dba1_obs, get_dba1_obs()+ 1);
        }else{
            if((get___INITCOMP___state() == 0) && formula__dba1__COMP__power){
                setVarVal(idx_dba1_obs, 0);
            }else {
                if((get___INITCOMP___state() == 0) && !formula__dba1__COMP__power && (get_dba1_obs() == 6)){
                    setVarVal(idx_dba1_obs, get_dba1_obs());
                }else{
                    if((get___INITCOMP___state() == 1)){
                        setVarVal(idx_dba1_obs, get_dba1_obs());
                    }else{
                        System.out.println("Sth bad happened!");
                    }
                }
            }
        }
    }

    private void update__tr1_fail(){
        if(((get_tr1_fail_fail__state() == 0) || (get_tr1_fail_fail__state() == -1)) && true){
            BigDecimal turn =  new BigDecimal(Double.toString(dice.nextDouble()));
            if ( turn.compareTo(sampled_p_tr1_fail__pt0) == -1){
                setVarVal(idx_tr1_fail_fail__state, 1);
                addProbRation(L_p_tr1_fail__pt0);
                addVarProbRation(vL_p_tr1_fail__pt0);
                addProb(p_tr1_fail__pt0);
            }else{
                setVarVal(idx_tr1_fail_fail__state, 0);
                addProbRation(L_p_tr1_fail__pt1);
                addVarProbRation(vL_p_tr1_fail__pt1);
                addProb(p_tr1_fail__pt1);
            }
            return;
        }
        if(((get_tr1_fail_fail__state() == 0) || (get_tr1_fail_fail__state() == -1)) && !true){
            setVarVal(idx_tr1_fail_fail__state, get_tr1_fail_fail__state());
        }
        if((get_tr1_fail_fail__state() == 1)){
            setVarVal(idx_tr1_fail_fail__state, get_tr1_fail_fail__state());
        }
    }

    private void update__tr2_fail(){
        if(((get_tr2_fail_fail__state() == 0) || (get_tr2_fail_fail__state() == -1)) && (get_tr1_Tr1() > 0)){
            BigDecimal turn =  new BigDecimal(Double.toString(dice.nextDouble()));
            if ( turn.compareTo(sampled_p_tr2_fail__pt2) == -1){
                setVarVal(idx_tr2_fail_fail__state, 1);
                addProbRation(L_p_tr2_fail__pt2);
                addVarProbRation(vL_p_tr2_fail__pt2);
                addProb(p_tr2_fail__pt2);
            }else{
                setVarVal(idx_tr2_fail_fail__state, 0);
                addProbRation(L_p_tr2_fail__pt3);
                addVarProbRation(vL_p_tr2_fail__pt3);
                addProb(p_tr2_fail__pt3);
            }
            return;
        }
        if(((get_tr2_fail_fail__state() == 0) || (get_tr2_fail_fail__state() == -1)) && !(get_tr1_Tr1() > 0)){
            setVarVal(idx_tr2_fail_fail__state, get_tr2_fail_fail__state());
        }
        if((get_tr2_fail_fail__state() == 1)){
            setVarVal(idx_tr2_fail_fail__state, get_tr2_fail_fail__state());
        }
    }

    private void update__cb1_fail(){
        if(((get_cb1_fail_fail__state() == 0) || (get_cb1_fail_fail__state() == -1)) && true){
            BigDecimal turn =  new BigDecimal(Double.toString(dice.nextDouble()));
            if ( turn.compareTo(sampled_p_cb1_fail__pt4) == -1){
                setVarVal(idx_cb1_fail_fail__state, 1);
                addProbRation(L_p_cb1_fail__pt4);
                addVarProbRation(vL_p_cb1_fail__pt4);
                addProb(p_cb1_fail__pt4);
            }else{
                setVarVal(idx_cb1_fail_fail__state, 0);
                addProbRation(L_p_cb1_fail__pt5);
                addProb(p_cb1_fail__pt5);
                addVarProbRation(vL_p_cb1_fail__pt5);

            }
            return;
        }
        if(((get_cb1_fail_fail__state() == 0) || (get_cb1_fail_fail__state() == 1)) && !true){
            setVarVal(idx_cb1_fail_fail__state, get_cb1_fail_fail__state());
        }
        if((get_cb1_fail_fail__state() == 1)){
            setVarVal(idx_cb1_fail_fail__state, get_cb1_fail_fail__state());
        }
    }

}