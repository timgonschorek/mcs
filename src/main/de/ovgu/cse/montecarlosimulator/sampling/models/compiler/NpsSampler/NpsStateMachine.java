package de.ovgu.cse.montecarlosimulator.sampling.models.compiler.NpsSampler;

import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.ISimulatorModel;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

public class NpsStateMachine {
// State Vector Definition ==>

    public NpsStateMachine(BigDecimal[] pt){

        this.sampled_p_Tr1_fail__pt1 = pt[0];
        this.sampled_p_Tr1_fail__pt2 = pt[1];
        this.sampled_p_Tr1_fail__pt3 = pt[2];
        this.sampled_p_Tr1_fail__pt4 = pt[3];
        this.sampled_p_Tr2_fail__pt5 = pt[4];
        this.sampled_p_Tr2_fail__pt6 = pt[5];
        this.sampled_p_Tr2_fail__pt7 = pt[6];
        this.sampled_p_Tr2_fail__pt8 = pt[7];
        this.sampled_p_cb1_fail__pt9 = pt[8];
        this.sampled_p_cb1_fail__pt10 = pt[9];
        this.sampled_p_cb1_fail__pt11 = pt[10];
        this.sampled_p_cb1_fail__pt12 = pt[11];
        this.sampled_p_cb2_fail__pt13 = pt[12];
        this.sampled_p_cb2_fail__pt14 = pt[13];
        this.sampled_p_cb2_fail__pt15 = pt[14];
        this.sampled_p_cb2_fail__pt16 = pt[15];
        this.sampled_p_d_fail__pt17 = pt[16];
        this.sampled_p_d_fail__pt18 = pt[17];
        this.sampled_p_d_fail__pt19 = pt[18];
        this.sampled_p_d_fail__pt20 = pt[19];

        this.L_p_Tr1_fail__pt1 = p_Tr1_fail__pt1.divide(sampled_p_Tr1_fail__pt1, MathContext.DECIMAL128);
        this.L_p_Tr1_fail__pt2 = p_Tr1_fail__pt2.divide(sampled_p_Tr1_fail__pt2, MathContext.DECIMAL128);
        this.L_p_Tr1_fail__pt3 = p_Tr1_fail__pt3.divide(sampled_p_Tr1_fail__pt3, MathContext.DECIMAL128);
        this.L_p_Tr1_fail__pt4 = p_Tr1_fail__pt4.divide(sampled_p_Tr1_fail__pt4, MathContext.DECIMAL128);
        this.L_p_Tr2_fail__pt5 = p_Tr2_fail__pt5.divide(sampled_p_Tr2_fail__pt5, MathContext.DECIMAL128);
        this.L_p_Tr2_fail__pt6 = p_Tr2_fail__pt6.divide(sampled_p_Tr2_fail__pt6, MathContext.DECIMAL128);
        this.L_p_Tr2_fail__pt7 = p_Tr2_fail__pt7.divide(sampled_p_Tr2_fail__pt7, MathContext.DECIMAL128);
        this.L_p_Tr2_fail__pt8 = p_Tr2_fail__pt8.divide(sampled_p_Tr2_fail__pt8, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt9 = p_cb1_fail__pt9.divide(sampled_p_cb1_fail__pt9, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt10 = p_cb1_fail__pt10.divide(sampled_p_cb1_fail__pt10, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt11 = p_cb1_fail__pt11.divide(sampled_p_cb1_fail__pt11, MathContext.DECIMAL128);
        this.L_p_cb1_fail__pt12 = p_cb1_fail__pt12.divide(sampled_p_cb1_fail__pt12, MathContext.DECIMAL128);
        this.L_p_cb2_fail__pt13 = p_cb2_fail__pt13.divide(sampled_p_cb2_fail__pt13, MathContext.DECIMAL128);
        this.L_p_cb2_fail__pt14 = p_cb2_fail__pt14.divide(sampled_p_cb2_fail__pt14, MathContext.DECIMAL128);

        this.L_p_cb2_fail__pt15 = p_cb2_fail__pt15.divide(sampled_p_cb2_fail__pt15, MathContext.DECIMAL128);

        this.L_p_cb2_fail__pt16 = p_cb2_fail__pt16.divide(sampled_p_cb2_fail__pt16, MathContext.DECIMAL128);

// Transitions Diesel_failure

        this.L_p_d_fail__pt17 = p_d_fail__pt17.divide(sampled_p_d_fail__pt17,MathContext.DECIMAL128);

        this.L_p_d_fail__pt18 = p_d_fail__pt18.divide(sampled_p_d_fail__pt18, MathContext.DECIMAL128);

        this.L_p_d_fail__pt19 = p_d_fail__pt19.divide(sampled_p_d_fail__pt19, MathContext.DECIMAL128);

        this.L_p_d_fail__pt20 = p_d_fail__pt20.divide(sampled_p_d_fail__pt20, MathContext.DECIMAL128);

        setVarValInit(__INITCOMP____state, 1);
        setVarValInit(idx__tr1__Tr1, 1);
        setVarValInit(idx__tr2__Tr2, 0);
        setVarValInit(idx__dbb1__obs, 0);
        setVarValInit(idx__cb1_CB1, 1);
        setVarValInit(idx__cb2__CB2 , 0);
        setVarValInit(idx__diesel__st, 0);
        setVarValInit(idx__dba1__obs, 0);
    }

    private int [][] m_stateVal = new int [13][101];
    private int m_stateValPtr = 0;
    private Random dice = new Random();

    private BigDecimal path_prob_ratio = new BigDecimal(1);
    private double m_haz = 0;
    private void addProbRation(BigDecimal prob){
        path_prob_ratio = prob.multiply(path_prob_ratio, MathContext.DECIMAL128);
    }

    // VARIABLE Pointers
    final private int __INITCOMP____state = 0;
    final private int idx__tr1__Tr1  = 1;
    final private int idx__tr2__Tr2  = 2;
    final private int idx__dbb1__obs = 3;
    final private int idx__cb1_CB1   = 4;
    final private int idx__cb2__CB2  = 5;
    final private int idx__diesel__st = 6;
    final private int idx__dba1__obs = 7;
    final private int idx__tr1_fail__fail__state = 8;
    final private int idx__tr2_fail__fail__state = 9;
    final private int idx__cb1_fail__fail__state = 10;
    final private int idx__cb2_fail__fail__state = 11;
    final private int idx__diesel_fail__fail__state = 12;

// <== State Vector Definition
    private int get__INITCOMP____state(){ return m_stateVal[__INITCOMP____state][m_stateValPtr]; }
    private int getTr1__Tr1(){ return m_stateVal[idx__tr1__Tr1][m_stateValPtr]; }
    private int getTr2__Tr2(){ return m_stateVal[idx__tr2__Tr2][m_stateValPtr]; }
    private int getdbb1__obs(){ return m_stateVal[idx__dbb1__obs][m_stateValPtr]; }
    private int getcb1_CB1(){ return m_stateVal[idx__cb1_CB1][m_stateValPtr]; }
    private int getcb2__CB2(){ return m_stateVal[idx__cb2__CB2][m_stateValPtr]; }
    private int getdiesel__st(){ return m_stateVal[idx__diesel__st][m_stateValPtr]; }
    private int getdba1__obs(){ return m_stateVal[idx__dba1__obs][m_stateValPtr]; }
    private int gettr1_fail__fail__state(){ return m_stateVal[idx__tr1_fail__fail__state][m_stateValPtr]; }
    private int gettr2_fail__fail__state(){ return m_stateVal[idx__tr2_fail__fail__state][m_stateValPtr]; }
    private int getcb1_fail__fail__state(){ return m_stateVal[idx__cb1_fail__fail__state][m_stateValPtr]; }
    private int getcb2_fail__fail__state(){ return m_stateVal[idx__cb2_fail__fail__state][m_stateValPtr]; }
    private  int getdiesel_fail__fail__state(){ return m_stateVal[idx__diesel_fail__fail__state][m_stateValPtr]; }

//    final double dt = 1/3600;
    final BigDecimal dt = new BigDecimal(1);//0.000277777);

// Transitions Tr1_fail

    final BigDecimal p_tr1_f = new BigDecimal(0.00005);

    final BigDecimal p_Tr1_fail__pt1 = p_tr1_f.multiply(dt);
    BigDecimal sampled_p_Tr1_fail__pt1 = new BigDecimal(0);
    BigDecimal L_p_Tr1_fail__pt1;

    final BigDecimal p_Tr1_fail__pt2 = new BigDecimal(1).subtract(p_tr1_f.multiply(dt));
    BigDecimal sampled_p_Tr1_fail__pt2 = new BigDecimal(0);
    BigDecimal L_p_Tr1_fail__pt2;


    final BigDecimal p_tr1_r = new BigDecimal(0.5);

    final BigDecimal p_Tr1_fail__pt3 = p_tr1_r.multiply(dt);
    BigDecimal sampled_p_Tr1_fail__pt3 = new BigDecimal(0);
    BigDecimal L_p_Tr1_fail__pt3 ;

    final BigDecimal p_Tr1_fail__pt4 =  new BigDecimal(1).subtract((p_tr1_r.multiply(dt)));
    BigDecimal sampled_p_Tr1_fail__pt4 = new BigDecimal(0);
    BigDecimal L_p_Tr1_fail__pt4 ;


    // Transitions Tr2_failure

    final BigDecimal p_tr2_f = new BigDecimal(0.000005);

    final BigDecimal p_Tr2_fail__pt5 = p_tr2_f.multiply(dt);
    BigDecimal sampled_p_Tr2_fail__pt5 = new BigDecimal(0);
    BigDecimal L_p_Tr2_fail__pt5 ;

    final BigDecimal p_Tr2_fail__pt6 =  new BigDecimal(1).subtract((p_tr2_f.multiply(dt)));
    BigDecimal sampled_p_Tr2_fail__pt6 = new BigDecimal(0);
    BigDecimal L_p_Tr2_fail__pt6 ;


    final BigDecimal p_tr2_r = new BigDecimal(0.5);

    final BigDecimal p_Tr2_fail__pt7 = p_tr2_r.multiply(dt);
    BigDecimal sampled_p_Tr2_fail__pt7 = new BigDecimal(0);
    BigDecimal L_p_Tr2_fail__pt7;

    final BigDecimal p_Tr2_fail__pt8 =  new BigDecimal(1).subtract((p_tr2_r.multiply(dt)));
    BigDecimal sampled_p_Tr2_fail__pt8 = new BigDecimal(0);
    BigDecimal L_p_Tr2_fail__pt8 ;

// Transitions CB1_failure
    final BigDecimal p_cb_f = new BigDecimal(0.00001);

    final BigDecimal p_cb1_fail__pt9 = p_cb_f.multiply(dt);
    BigDecimal sampled_p_cb1_fail__pt9 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt9;

    final BigDecimal p_cb1_fail__pt10 =  new BigDecimal(1).subtract((p_cb_f.multiply(dt)));
    BigDecimal sampled_p_cb1_fail__pt10 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt10;


    final BigDecimal p_cb_r = new BigDecimal(0.5);

    final BigDecimal p_cb1_fail__pt11 = p_cb_r.multiply(dt);
    BigDecimal sampled_p_cb1_fail__pt11 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt11;

    final BigDecimal p_cb1_fail__pt12 =  new BigDecimal(1).subtract((p_cb_r.multiply(dt)));
    BigDecimal sampled_p_cb1_fail__pt12 = new BigDecimal(0);
    BigDecimal L_p_cb1_fail__pt12 ;

// Transitions CB2_failure
    final BigDecimal p_cb2_fail__pt13 = p_cb_f.multiply(dt);
    BigDecimal sampled_p_cb2_fail__pt13 = new BigDecimal(0);
    BigDecimal L_p_cb2_fail__pt13 ;

    final BigDecimal p_cb2_fail__pt14 =  new BigDecimal(1).subtract((p_cb_f.multiply(dt)));
    BigDecimal sampled_p_cb2_fail__pt14 = new BigDecimal(0);
    BigDecimal L_p_cb2_fail__pt14;


    final BigDecimal p_cb2_fail__pt15 = p_cb_r.multiply(dt);
    BigDecimal sampled_p_cb2_fail__pt15 = new BigDecimal(0);
    BigDecimal L_p_cb2_fail__pt15 ;

    final BigDecimal p_cb2_fail__pt16 =  new BigDecimal(1).subtract((p_cb_r.multiply(dt)));
    BigDecimal sampled_p_cb2_fail__pt16 = new BigDecimal(0);
    BigDecimal L_p_cb2_fail__pt16 ;

// Transitions Diesel_failure
    final BigDecimal p_d_f = new BigDecimal(0.005);
    final BigDecimal p_d_fail__pt17 = p_d_f.multiply(dt);
    BigDecimal sampled_p_d_fail__pt17 = new BigDecimal(0);
    BigDecimal L_p_d_fail__pt17 ;

    final BigDecimal p_d_fail__pt18 =  new BigDecimal(1).subtract((p_d_f.multiply(dt)));
    BigDecimal sampled_p_d_fail__pt18 = new BigDecimal(0);
    BigDecimal L_p_d_fail__pt18;

    final BigDecimal p_d_r = new BigDecimal(0.5);
    final BigDecimal p_d_fail__pt19 = p_d_r.multiply(dt);
    BigDecimal sampled_p_d_fail__pt19 = new BigDecimal(0);
    BigDecimal L_p_d_fail__pt19 ;

    final BigDecimal p_d_fail__pt20 =  new BigDecimal(1).subtract((p_d_r.multiply(dt)));
    BigDecimal sampled_p_d_fail__pt20 = new BigDecimal(0);
    BigDecimal L_p_d_fail__pt20;


// formulas
    boolean formula__dbb1__COMP__power = getTr1__Tr1() == 1 || getTr2__Tr2() == 1;
    boolean formula__dbb1__COMP__fail  = getdbb1__obs() == 3;
    boolean formula__diesel__COMP__on = getdiesel__st() == 1;
    boolean formula__dba1__COMP__power = ((formula__dbb1__COMP__power && getcb1_CB1() == 1) || (formula__diesel__COMP__on && (getcb2__CB2() == 1)));
    boolean formula__tr1_fail__COMP__tr1_fail__fails = gettr1_fail__fail__state() == 1;
    boolean formula__tr2_fail__COMP__tr2_fail__fails = gettr2_fail__fail__state() == 1;
    boolean formula__cb1_fail__COMP__cb1_fail__fails = getcb1_fail__fail__state() == 1;
    boolean formula__cb2_fail__COMP__cb2_fail__fails = getcb2_fail__fail__state() == 1;
    boolean formula__diesel_fail__COMP__diesel_fail__fails = getdiesel_fail__fail__state() == 1;

    int getVarVal (int varPtr){
        return this.m_stateVal[varPtr][m_stateValPtr];
    }

    void setVarVal(int varPtr, int val){
        this.m_stateVal[varPtr][this.m_stateValPtr + 1] = val;
    }
    void setVarValInit(int varPtr, int val){
        this.m_stateVal[varPtr][0] = val;
    }

    public BigDecimal run(int l ){
        int step = 0;
        while(!verify() && step < l) {
            update();
            this.m_stateValPtr++;
            step++;
        }

        if (this.m_haz == 0)
            return new BigDecimal(0);
        else
            return path_prob_ratio;
    }
    boolean verify(){
        if(getdba1__obs() == 6) {
            this.m_haz = 1;
            return true;
        }else{
            return false;
        }
    }

    void update(){
        formula__dbb1__COMP__power = getTr1__Tr1() == 1 || getTr2__Tr2() == 1;
        formula__dbb1__COMP__fail  = getdbb1__obs() == 3;
        formula__diesel__COMP__on = getdiesel__st() == 1;
        formula__dba1__COMP__power = ((formula__dbb1__COMP__power && getcb1_CB1() == 1) || (formula__diesel__COMP__on && (getcb2__CB2() == 1)));
        formula__tr1_fail__COMP__tr1_fail__fails = gettr1_fail__fail__state() == 1;
        formula__tr2_fail__COMP__tr2_fail__fails = gettr2_fail__fail__state() == 1;
        formula__cb1_fail__COMP__cb1_fail__fails = getcb1_fail__fail__state() == 1;
        formula__cb2_fail__COMP__cb2_fail__fails = getcb2_fail__fail__state() == 1;
        formula__diesel_fail__COMP__diesel_fail__fails = getdiesel_fail__fail__state() == 1;

        update__INITICOMP__();
        update__tr1();
        update__tr1_fail();
        update__tr2();
        update__tr2_fail();
        update__cb1();
        update__cb1_fail();
        update__cb2();
        update__cb2_fail();
        update__dba1();
        update__dbb1();
        update__diesel();
        update__diesel_fail();
    }


    void update__INITICOMP__(){
        if(true) {
            setVarVal( __INITCOMP____state, 0);
        }
    }

    void update__tr1(){
        if(get__INITCOMP____state() == 0 && formula__tr1_fail__COMP__tr1_fail__fails) {
            setVarVal( idx__tr1__Tr1, 0);
        }
        if((get__INITCOMP____state() == 0) && (!formula__tr1_fail__COMP__tr1_fail__fails && getTr2__Tr2() == 1)) {
            setVarVal( idx__tr1__Tr1, 2);
        }
        if(get__INITCOMP____state() == 0 && (!formula__tr1_fail__COMP__tr1_fail__fails && getTr2__Tr2() == 0)) {
            setVarVal( idx__tr1__Tr1, 1);
        }

        if(get__INITCOMP____state() == 1) {
            setVarVal( idx__tr1__Tr1, getVarVal(idx__tr1__Tr1));
        }
        //return -1;

    }

    void update__tr2(){
        if(get__INITCOMP____state() == 0 && formula__tr2_fail__COMP__tr2_fail__fails) {
            setVarVal(idx__tr2__Tr2, 0);
            return;
        }
        if(get__INITCOMP____state() == 0 && (getdbb1__obs() > 0) && (!formula__tr2_fail__COMP__tr2_fail__fails)){
            setVarVal(idx__tr2__Tr2, 1);
            return;
        }
        if(get__INITCOMP____state() == 0 && (getdbb1__obs() == 0) || (formula__tr2_fail__COMP__tr2_fail__fails)){
            setVarVal(idx__tr2__Tr2, 0);
            return;
        }        //__INITCOMP__.state = 1 -> Tr2' = Tr2;

        setVarVal(idx__tr2__Tr2, getTr2__Tr2());
    }

    void update__dbb1(){
        if(get__INITCOMP____state() == 0 && (formula__dba1__COMP__power || (formula__dbb1__COMP__power))) {
            setVarVal(idx__dbb1__obs, 0);
            return;
        }

        if(get__INITCOMP____state() == 0 && (((!formula__dbb1__COMP__power) && (!formula__dba1__COMP__power)) && (!(getdbb1__obs() == 3)))){
            setVarVal(idx__dbb1__obs, getdbb1__obs() + 1);
            return;
        }

        setVarVal(idx__dbb1__obs, getdbb1__obs());

    }

    void update__cb1() {
        if (get__INITCOMP____state() == 0 && (((!formula__cb1_fail__COMP__cb1_fail__fails) && (formula__dbb1__COMP__power)) && ((getcb1_CB1() == 1) || (getcb2__CB2() == 0)))){
            setVarVal(idx__cb1_CB1, 1);
//            (get__INITCOMP____state() == 0) & ((((dbb1__COMP__power) & (!(cb2.CB2 = 0))) | ((!dbb1__COMP__power) & (!dbb1__COMP__fail))) | (cb1_fail__COMP__cb1_fail__fails)) -> CB1' = CB1;
            return;
        }
        if (get__INITCOMP____state() == 0 && (((!formula__cb1_fail__COMP__cb1_fail__fails) && (!formula__dbb1__COMP__power)) && (formula__dbb1__COMP__fail))){
            setVarVal(idx__cb1_CB1, 0);
            return;
        }
//    get__INITCOMP____state() == 1 -> CB1' = CB1;

        setVarVal(idx__cb1_CB1, getcb1_CB1());

    }


    void update__cb2(){
	    if(get__INITCOMP____state() == 0 && (((!formula__cb2_fail__COMP__cb2_fail__fails) && (getcb1_CB1() == 0)) && (formula__diesel__COMP__on))) {
            setVarVal(idx__cb2__CB2, 1);
            return;
	    }
	    if(get__INITCOMP____state() == 0 && (((!formula__cb2_fail__COMP__cb2_fail__fails)&& (getcb1_CB1() > 0)) || (!formula__diesel__COMP__on))) {
            setVarVal(idx__cb2__CB2, 0);
            return;
        }
        setVarVal(idx__cb2__CB2, getcb2__CB2());

//            (get__INITCOMP____state() == 0) & (cb2_fail__COMP__cb2_fail__fails) -> CB2' = CB2;
//    get__INITCOMP____state() == 1 -> CB2' = CB2;
    }

    void update__diesel(){
	if(get__INITCOMP____state() == 0 && ((!formula__diesel_fail__COMP__diesel_fail__fails) && (formula__dbb1__COMP__fail))) {
        setVarVal(idx__diesel__st, 1);
        return;
	}

	if(get__INITCOMP____state() == 0 && ((formula__diesel_fail__COMP__diesel_fail__fails) || ((!formula__dbb1__COMP__fail) && (getdba1__obs() > 0)))) {
        setVarVal(idx__diesel__st, 0);
        return;
	}

	setVarVal(idx__diesel__st, getdiesel__st());

//            (get__INITCOMP____state() == 0) & (((!diesel_fail__COMP__diesel_fail__fails) & (!dbb1__COMP__fail)) & (!(dba1.obs > 0))) -> st' = st;
//    get__INITCOMP____state() == 1 -> st' = st;
    }

    void update__dba1(){
	    if(get__INITCOMP____state() == 0 && ((!formula__dba1__COMP__power) && (getdba1__obs() < 6))) {
            setVarVal(idx__dba1__obs, getdba1__obs() + 1);
            return;
        }

        if(get__INITCOMP____state() == 0 && (formula__dba1__COMP__power)) {
            setVarVal(idx__dba1__obs, 0);
            return;
        }
        setVarVal(idx__dba1__obs, getdba1__obs());

        //            (get__INITCOMP____state() == 0) & ((!dba1__COMP__power) & (obs = 6)) -> obs' = obs;
        //   get__INITCOMP____state() == 1 -> obs' = obs;
    }


    void update__tr1_fail(){
	    if((gettr1_fail__fail__state() == 0) || (gettr1_fail__fail__state() == -1)) {
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_Tr1_fail__pt1) == -1){
                setVarVal(idx__tr1_fail__fail__state, 1);
                addProbRation(L_p_Tr1_fail__pt1);
            }else{
                setVarVal(idx__tr1_fail__fail__state, 0);
                addProbRation(L_p_Tr1_fail__pt2);
            }
            return;
        }
        // auf letzte Auswertung kann verzichtet werden, aus Geschwidnigkeitsgründen
	     //  p_tr1_f * dt: (fail__state' = 1) + 1 - (p_tr1_f * dt): (fail__state' = 0);
//	((fail__state = 0) | (fail__state = -1)) & (!true) -> fail__state' = fail__state;
        if(gettr1_fail__fail__state() == 1) {
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if (turn.compareTo(sampled_p_Tr1_fail__pt3) == -1) {
                setVarVal(idx__tr1_fail__fail__state, 0);
                addProbRation(L_p_Tr1_fail__pt3);
            } else {
                setVarVal(idx__tr1_fail__fail__state, 1);
                addProbRation(L_p_Tr1_fail__pt4);
            }
            return;
        }
        setVarVal(idx__tr1_fail__fail__state, gettr1_fail__fail__state());

//            -> p_tr1_r * dt: (fail__state' = 0) + 1 - (p_tr1_r * dt): (fail__state' = 1);
//	(fail__state = 1) & (!true) -> fail__state' = fail__state;
    }


    void update__tr2_fail(){
        if(gettr2_fail__fail__state() == 0 || (gettr2_fail__fail__state() == -1) && (getTr1__Tr1() > 0)){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_Tr2_fail__pt5) == -1){
                setVarVal(idx__tr2_fail__fail__state, 1);
                addProbRation(L_p_Tr2_fail__pt5);
            }else{
                setVarVal(idx__tr2_fail__fail__state, 0);
                addProbRation(L_p_Tr2_fail__pt6);
            }
            return;
        }
//        -> p_tr1_f * dt: (fail__state' = 1) + 1 - (p_tr1_f * dt): (fail__state' = 0);
//	((fail__state = 0) | (fail__state = -1)) & (!(tr1.Tr1 > 0)) -> fail__state' = fail__state;
        if(gettr2_fail__fail__state() == 1) {
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_Tr2_fail__pt7) == -1){
                setVarVal(idx__tr2_fail__fail__state, 0);
                addProbRation(L_p_Tr2_fail__pt7);
            }else{
                setVarVal(idx__tr2_fail__fail__state, 1);
                addProbRation(L_p_Tr2_fail__pt8);
            }
            return;
        }
        setVarVal(idx__tr2_fail__fail__state, gettr2_fail__fail__state());

//            -> p_tr1_r * dt: (fail__state' = 0) + 1 - (p_tr1_r * dt): (fail__state' = 1);
//	(fail__state = 1) & (!true) -> fail__state' = fail__state;
    }

    void update__cb1_fail(){
        if((getcb1_fail__fail__state() == 0) || (getcb1_fail__fail__state() == -1)){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_cb1_fail__pt9) == -1){
                setVarVal(idx__cb1_fail__fail__state, 1);
                addProbRation(L_p_cb1_fail__pt9);
            }else{
                setVarVal(idx__cb1_fail__fail__state, 0);
                addProbRation(L_p_cb1_fail__pt10);
            }
            return;
        }
    //        -> p_cb_f * dt: (fail__state' = 1) + 1 - (p_cb_f * dt): (fail__state' = 0);
    //	((fail__state = 0) | (fail__state = -1)) & (!true) -> fail__state' = fail__state;
        if (getcb1_fail__fail__state() == 1){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_cb1_fail__pt11) == -1){
                setVarVal(idx__cb1_fail__fail__state, 0);
                addProbRation(L_p_cb1_fail__pt11);
            }else{
                setVarVal(idx__cb1_fail__fail__state, 1);
                addProbRation(L_p_cb1_fail__pt12);
            }
            return;
        }
        setVarVal(idx__cb1_fail__fail__state, getcb1_fail__fail__state());

//        -> p_cb_r * dt: (fail__state' = 0) + 1 - (p_cb_r * dt): (fail__state' = 1);
//	(fail__state = 1) & (!true) -> fail__state' = fail__state;
    }

    void update__cb2_fail(){
 	    if (getcb2_fail__fail__state() == 0 || getcb2_fail__fail__state() == -1){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_cb2_fail__pt13) == -1){
                setVarVal(idx__cb2_fail__fail__state, 1);
                addProbRation(L_p_cb2_fail__pt13);
            }else{
                setVarVal(idx__cb2_fail__fail__state, 0);
                addProbRation(L_p_cb2_fail__pt14);
            }
            return;
        }
        //-> p_cb_f * dt: (fail__state' = 1) + 1 - (p_cb_f * dt): (fail__state' = 0);
//	((fail__state = 0) | (fail__state = -1)) & (!true) -> fail__state' = fail__state;
        if (getcb2_fail__fail__state() == 1){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_cb2_fail__pt15) == -1){
                setVarVal(idx__cb2_fail__fail__state, 0);
                addProbRation(L_p_cb2_fail__pt15);
            }else{
                setVarVal(idx__cb2_fail__fail__state, 1);
                addProbRation(L_p_cb2_fail__pt16);
            }
            return;
        }//  -> p_cb_r * dt: (fail__state' = 0) + 1 - (p_cb_r * dt): (fail__state' = 1);
//	(fail__state = 1) & (!true) -> fail__state' = fail__state;
        setVarVal(idx__cb2_fail__fail__state, getcb2_fail__fail__state());

    }

    void update__diesel_fail(){
 	    if((getdiesel_fail__fail__state() == 0 || getdiesel_fail__fail__state() == -1) && getTr1__Tr1() > 0){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_d_fail__pt17) == -1){
                setVarVal(idx__diesel_fail__fail__state, 1);
                addProbRation(L_p_d_fail__pt17);
            }else{
                setVarVal(idx__diesel_fail__fail__state, 0);
                addProbRation(L_p_d_fail__pt18);
            }
            return;
        }// -> p_d_f * dt: (fail__state' = 1) + 1 - (p_d_f * dt): (fail__state' = 0);
//	((fail__state = 0) | (fail__state = -1)) & (!(tr1.Tr1 > 0)) -> fail__state' = fail__state;
        if (getdiesel_fail__fail__state() == 1){
            BigDecimal turn =  new BigDecimal(dice.nextDouble());
            if ( turn.compareTo(sampled_p_d_fail__pt19) == -1){
                setVarVal(idx__diesel_fail__fail__state, 0);
                addProbRation(L_p_d_fail__pt19);
            }else{
                setVarVal(idx__diesel_fail__fail__state, 1);
                addProbRation(L_p_d_fail__pt20);
            }
            return;
        }// -> p_d_r * dt: (fail__state' = 0) + 1 - (p_d_r * dt): (fail__state' = 1);
        // 	(fail__state = 1) & (!true) -> fail__state' = fail__state;
        setVarVal(idx__diesel_fail__fail__state, getdiesel_fail__fail__state());

    }
}
//    final double p_Tr1_fail__pt1 = p_tr1_f * dt;
//    double sampled_p_Tr1_fail__pt1 = 0;
//    double L_p_Tr1_fail__pt1 = p_Tr1_fail__pt1 / sampled_p_Tr1_fail__pt1;
//
//    final double p_Tr1_fail__pt2 = 1- (p_tr1_f * dt);
//    double sampled_p_Tr1_fail__pt2 = 0;
//    double L_p_Tr1_fail__pt2 = p_Tr1_fail__pt2 / sampled_p_Tr1_fail__pt2;
//
//
//    final double p_tr1_r = 0.005;
//
//    final double p_Tr1_fail__pt3 = p_tr1_r * dt;
//    double sampled_p_Tr1_fail__pt3 = 0;
//    double L_p_Tr1_fail__pt3 = p_Tr1_fail__pt3 / sampled_p_Tr1_fail__pt3;
//
//    final double p_Tr1_fail__pt4 = 1- (p_tr1_r * dt);
//    double sampled_p_Tr1_fail__pt4 = 0;
//    double L_p_Tr1_fail__pt4 = p_Tr1_fail__pt4 / sampled_p_Tr1_fail__pt4;
//
//
//    // Transitions Tr2_failure
//
//    final double p_tr2_f = 0.000005;
//
//    final double p_Tr2_fail__pt5 = p_tr2_f * dt;
//    double sampled_p_Tr2_fail__pt5 = 0;
//    double L_p_Tr2_fail__pt5 = p_Tr2_fail__pt5 / sampled_p_Tr2_fail__pt5;
//
//    final double p_Tr2_fail__pt6 = 1- (p_tr2_f * dt);
//    double sampled_p_Tr2_fail__pt6 = 0;
//    double L_p_Tr2_fail__pt6 = p_Tr2_fail__pt6 / sampled_p_Tr2_fail__pt6;
//
//
//    final double p_tr2_r = 0.005;
//
//    final double p_Tr2_fail__pt7 = p_tr2_r * dt;
//    double sampled_p_Tr2_fail__pt7 = 0;
//    double L_p_Tr2_fail__pt7 = p_Tr2_fail__pt7 / sampled_p_Tr2_fail__pt7;
//
//    final double p_Tr2_fail__pt8 = 1- (p_tr2_r * dt);
//    double sampled_p_Tr2_fail__pt8 = 0;
//    double L_p_Tr2_fail__pt8 = p_Tr2_fail__pt8 / sampled_p_Tr2_fail__pt8;
//
//    // Transitions CB1_failure
//    final double p_cb_f = 0.000001;
//
//    final double p_cb1_fail__pt9 = p_cb_f * dt;
//    double sampled_p_cb1_fail__pt9 = 0;
//    double L_p_cb1_fail__pt9 = p_cb1_fail__pt9 / sampled_p_cb1_fail__pt9;
//
//    final double p_cb1_fail__pt10 = 1- (p_cb_f * dt);
//    double sampled_p_cb1_fail__pt10 = 0;
//    double L_p_cb1_fail__pt10 = p_cb1_fail__pt10 / sampled_p_cb1_fail__pt10;
//
//
//    final double p_cb_r = 0.2;
//
//    final double p_cb1_fail__pt11 = p_cb_r * dt;
//    double sampled_p_cb1_fail__pt11 = 0;
//    double L_p_cb1_fail__pt11 = p_cb1_fail__pt11 / sampled_p_cb1_fail__pt11;
//
//    final double p_cb1_fail__pt12 = 1- (p_cb_r * dt);
//    double sampled_p_cb1_fail__pt12 = 0;
//    double L_p_cb1_fail__pt12 = p_cb1_fail__pt12 / sampled_p_cb1_fail__pt12;
//
//    // Transitions CB2_failure
//    final double p_cb2_fail__pt13 = p_cb_f * dt;
//    double sampled_p_cb2_fail__pt13 = 0;
//    double L_p_cb2_fail__pt13 = p_cb2_fail__pt13 / sampled_p_cb2_fail__pt13;
//
//    final double p_cb2_fail__pt14 = 1- (p_cb_f * dt);
//    double sampled_p_cb2_fail__pt14 = 0;
//    double L_p_cb2_fail__pt14 = p_cb2_fail__pt14 / sampled_p_cb2_fail__pt14;
//
//
//    final double p_cb2_fail__pt15 = p_cb_r * dt;
//    double sampled_p_cb2_fail__pt15 = 0;
//    double L_p_cb2_fail__pt15 = p_cb2_fail__pt15 / sampled_p_cb2_fail__pt15;
//
//    final double p_cb2_fail__pt16 = 1- (p_cb_r * dt);
//    double sampled_p_cb2_fail__pt16 = 0;
//    double L_p_cb2_fail__pt16 = p_cb2_fail__pt16 / sampled_p_cb2_fail__pt16;
//
//    // Transitions Diesel_failure
//    final double p_d_f = 0.0005;
//    final double p_d_fail__pt17 = p_d_f * dt;
//    double sampled_p_d_fail__pt17 = 0;
//    double L_p_d_fail__pt17 = p_d_fail__pt17 / sampled_p_d_fail__pt17;
//
//    final double p_d_fail__pt18 = 1- (p_d_f * dt);
//    double sampled_p_d_fail__pt18 = 0;
//    double L_p_d_fail__pt18 = p_d_fail__pt18 / sampled_p_d_fail__pt18;
//
//    final double p_d_r = 0.005;
//    final double p_d_fail__pt19 = p_d_r * dt;
//    double sampled_p_d_fail__pt19 = 0;
//    double L_p_d_fail__pt19 = p_d_fail__pt19 / sampled_p_d_fail__pt19;
//
//    final double p_d_fail__pt20 = 1- (p_d_r * dt);
//    double sampled_p_d_fail__pt20 = 0;
//    double L_p_d_fail__pt20 = p_d_fail__pt18 / sampled_p_d_fail__pt20;
