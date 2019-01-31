package de.ovgu.cse.montecarlosimulator.sampling.NpsSampler;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;
import java.util.Map;
import java.util.Map.Entry;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import org.apache.commons.lang.ArrayUtils;

public class NpaThree {
        public NpaThree(BigDecimal[] pt){

            this.sampled_p_tr1_fail__pt0 = pt[0];
            this.sampled_p_tr1_fail__pt1 = pt[1];
            this.sampled_p_tr2_fail__pt0 = pt[2];
            this.sampled_p_tr2_fail__pt1 = pt[3];
            this.sampled_p_cb1_fail__pt0 = pt[4];
            this.sampled_p_cb1_fail__pt1 = pt[5];

            this.L_p_tr1_fail__pt0 = p_tr1_fail__pt0.divide(sampled_p_tr1_fail__pt0, MathContext.DECIMAL128);
            this.L_p_tr1_fail__pt1 = p_tr1_fail__pt1.divide(sampled_p_tr1_fail__pt1, MathContext.DECIMAL128);
            this.L_p_tr2_fail__pt0 = p_tr2_fail__pt0.divide(sampled_p_tr2_fail__pt0, MathContext.DECIMAL128);
            this.L_p_tr2_fail__pt1 = p_tr2_fail__pt1.divide(sampled_p_tr2_fail__pt1, MathContext.DECIMAL128);
            this.L_p_cb1_fail__pt0 = p_cb1_fail__pt0.divide(sampled_p_cb1_fail__pt0, MathContext.DECIMAL128);
            this.L_p_cb1_fail__pt1 = p_cb1_fail__pt1.divide(sampled_p_cb1_fail__pt1, MathContext.DECIMAL128);


            setVarValInit(idx_tr1_Tr1, 1);
            setVarValInit(idx_tr2_Tr2, 0);
            setVarValInit(idx_dbb1_obs, 0);
            setVarValInit(idx_dbb1_obs, 0);
            setVarValInit(idx_dbb1_obs, 0);
            setVarValInit(idx_cb1_CB1, 1);
            setVarValInit(idx_cb1_CB1, 1);
            setVarValInit(idx_cb1_CB1, 1);
            setVarValInit(idx_cb1_CB1, 1);
            setVarValInit(idx_cb2_CB2, 0);
            setVarValInit(idx_diesel_st, 0);
            setVarValInit(idx_diesel_st, 0);
            setVarValInit(idx_dba1_obs, 0);
            setVarValInit(idx_dba1_obs, 0);
            setVarValInit(idx_dba1_obs, 0);
            setVarValInit(idx_tr1_fail_fail__state, -1);
            setVarValInit(idx_tr1_fail_fail__state, -1);
            setVarValInit(idx_tr2_fail_fail__state, -1);
            setVarValInit(idx_tr2_fail_fail__state, -1);
            setVarValInit(idx_cb1_fail_fail__state, -1);
            setVarValInit(idx_cb1_fail_fail__state, -1);

        }

        private int bound = 99;
        private int [][] m_stateVal = new int [11][101];
        private int m_stateValPtr = 0;
        private Random dice = new Random();

        private BigDecimal path_prob_ratio = new BigDecimal("1");
        private double m_haz = 0;
        private void addProbRation(BigDecimal prob){
            path_prob_ratio = prob.multiply(path_prob_ratio, MathContext.DECIMAL128);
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

        final private int num_vars = 11;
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

        //if something breaks, start looking here. there may be a difference between biginteger initialised with the value and biginteger derived from bigdecimal (as the scheduler uses)
        List<List<Byte>> getStateValue(){
            List<List<Byte>> value = new ArrayList<>();
            byte[] var;
            var = new BigInteger(Integer.toString(get___INITCOMP___state())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_tr1_Tr1())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_tr2_Tr2())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_dbb1_obs())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_cb1_CB1())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_cb2_CB2())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_diesel_st())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_dba1_obs())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_tr1_fail_fail__state())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_tr2_fail_fail__state())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            var = new BigInteger(Integer.toString(get_cb1_fail_fail__state())).toByteArray();
            value.add(Arrays.asList(ArrayUtils.toObject(var)));
            return value;
        }
        final BigDecimal p_tr1_f = new BigDecimal("0.000001");
        final BigDecimal p_tr1_r = new BigDecimal("0.005");
        final BigDecimal p_cb_f = new BigDecimal("0.000001");
        final BigDecimal p_cb_r = new BigDecimal("0.2");
        final BigDecimal p_d_f = new BigDecimal("0.5");
        final BigDecimal p_d_r = new BigDecimal("0.005");
        final BigDecimal dt = new BigDecimal("1");

        final BigDecimal p_tr1_fail__pt0 = new BigDecimal("0.000001");
        BigDecimal sampled_p_tr1_fail__pt0 = new BigDecimal("0");
        BigDecimal L_p_tr1_fail__pt0;

        final BigDecimal p_tr1_fail__pt1 = new BigDecimal("0.999999");
        BigDecimal sampled_p_tr1_fail__pt1 = new BigDecimal("0");
        BigDecimal L_p_tr1_fail__pt1;

        final BigDecimal p_tr2_fail__pt0 = new BigDecimal("0.000001");
        BigDecimal sampled_p_tr2_fail__pt0 = new BigDecimal("0");
        BigDecimal L_p_tr2_fail__pt0;

        final BigDecimal p_tr2_fail__pt1 = new BigDecimal("0.999999");
        BigDecimal sampled_p_tr2_fail__pt1 = new BigDecimal("0");
        BigDecimal L_p_tr2_fail__pt1;

        final BigDecimal p_cb1_fail__pt0 = new BigDecimal("0.000001");
        BigDecimal sampled_p_cb1_fail__pt0 = new BigDecimal("0");
        BigDecimal L_p_cb1_fail__pt0;

        final BigDecimal p_cb1_fail__pt1 = new BigDecimal("0.999999");
        BigDecimal sampled_p_cb1_fail__pt1 = new BigDecimal("0");
        BigDecimal L_p_cb1_fail__pt1;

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

        public BigDecimal call( ){
            int step = 0;
            Map<List<List<Byte>>,Map<List<Integer>, Integer>> takenActions = new HashMap<>();
            while(!verify() && step < bound) {
                List<List<Byte>> state= getStateValue();
                if (!takenActions.containsKey(state)){
                    takenActions.put(state, new HashMap<List<Integer>,Integer>());
                }
                List<Integer> action = update();
                this.m_stateValPtr++;
                step++;
                if (action != null){
                    if (!takenActions.get(state).containsKey(action)){
                        takenActions.get(state).put(action,1);
                    } else {
                        takenActions.get(state).put(action,takenActions.get(state).get(action) + 1);
                    }
                }
            }

            scheduler.collectSingleSample(takenActions, this.m_haz == 0 ? false : true);
            if (this.m_haz == 0)
                return new BigDecimal("0");
            else
                return path_prob_ratio;
        }
        List<Integer> update(){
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
            return action;
        }

        void update____INITCOMP__(List<Integer> action){
            if(true){
                setVarVal(idx___INITCOMP___state, 0);
                return;
            }
        }
        void update__tr1(List<Integer> action){
            if((get___INITCOMP___state() == 0) && formula__tr1_fail__COMP__tr1_fail__fails){
                setVarVal(idx_tr1_Tr1, 0);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__tr1_fail__COMP__tr1_fail__fails && (get_tr2_Tr2() == 1)){
                setVarVal(idx_tr1_Tr1, 2);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__tr1_fail__COMP__tr1_fail__fails && (get_tr2_Tr2() == 0)){
                setVarVal(idx_tr1_Tr1, 1);
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_tr1_Tr1, get_tr1_Tr1());
                return;
            }
        }
        void update__tr2(List<Integer> action){
            if((get___INITCOMP___state() == 0) && (get_dbb1_obs() > 0) && !formula__tr2_fail__COMP__tr2_fail__fails){
                setVarVal(idx_tr2_Tr2, 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && (get_dbb1_obs() == 0) || formula__tr2_fail__COMP__tr2_fail__fails){
                setVarVal(idx_tr2_Tr2, 0);
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_tr2_Tr2, get_tr2_Tr2());
                return;
            }
        }
        void update__dbb1(List<Integer> action){
            if((get___INITCOMP___state() == 0) && formula__dbb1__COMP__power || formula__dba1__COMP__power){
                setVarVal(idx_dbb1_obs, 0);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__power && !formula__dba1__COMP__power && !(get_dbb1_obs() == 3)){
                setVarVal(idx_dbb1_obs, get_dbb1_obs() + 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__power && !formula__dba1__COMP__power && (get_dbb1_obs() == 3)){
                setVarVal(idx_dbb1_obs, get_dbb1_obs());
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_dbb1_obs, get_dbb1_obs());
                return;
            }
        }
        void update__cb1(List<Integer> action){
            if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power && (get_cb2_CB2() == 0)){
                setVarVal(idx_cb1_CB1, 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && formula__cb1_fail__COMP__cb1_fail__fails){
                setVarVal(idx_cb1_CB1, get_cb1_CB1());
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && formula__dbb1__COMP__power && !(get_cb2_CB2() == 0)){
                setVarVal(idx_cb1_CB1, get_cb1_CB1());
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && !formula__dbb1__COMP__power && !formula__dbb1__COMP__fail){
                setVarVal(idx_cb1_CB1, get_cb1_CB1());
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__cb1_fail__COMP__cb1_fail__fails && !formula__dbb1__COMP__power && formula__dbb1__COMP__fail){
                setVarVal(idx_cb1_CB1, 0);
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_cb1_CB1, get_cb1_CB1());
                return;
            }
        }
        void update__cb2(List<Integer> action){
            if((get___INITCOMP___state() == 0) && (get_cb1_CB1() == 0) && formula__diesel__COMP__on){
                setVarVal(idx_cb2_CB2, 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && (get_cb1_CB1() > 0) || !formula__diesel__COMP__on){
                setVarVal(idx_cb2_CB2, 0);
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_cb2_CB2, get_cb2_CB2());
                return;
            }
        }
        void update__diesel(List<Integer> action){
            if((get___INITCOMP___state() == 0) && formula__dbb1__COMP__fail){
                setVarVal(idx_diesel_st, 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__fail && (get_dba1_obs() > 0)){
                setVarVal(idx_diesel_st, 0);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__dbb1__COMP__fail && !(get_dba1_obs() > 0)){
                setVarVal(idx_diesel_st, get_diesel_st());
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_diesel_st, get_diesel_st());
                return;
            }
        }
        void update__dba1(List<Integer> action){
            if((get___INITCOMP___state() == 0) && !formula__dba1__COMP__power && (get_dba1_obs() < 6)){
                setVarVal(idx_dba1_obs, get_dba1_obs() + 1);
                return;
            }
            if((get___INITCOMP___state() == 0) && formula__dba1__COMP__power){
                setVarVal(idx_dba1_obs, 0);
                return;
            }
            if((get___INITCOMP___state() == 0) && !formula__dba1__COMP__power && (get_dba1_obs() == 6)){
                setVarVal(idx_dba1_obs, get_dba1_obs());
                return;
            }
            if((get___INITCOMP___state() == 1)){
                setVarVal(idx_dba1_obs, get_dba1_obs());
                return;
            }
        }
        void update__tr1_fail(List<Integer> action){
            if((get_tr1_fail_fail__state() == 0) || (get_tr1_fail_fail__state() == -1) && true){
                BigDecimal turn =  new BigDecimal(String.valueOf(dice.nextDouble()));
                if ( turn.compareTo(sampled_p_tr1_fail__pt0) == -1){
                    setVarVal(idx_tr1_fail_fail__state, 1);
                    addProbRation(L_p_tr1_fail__pt0);
                    return;
                }else{
                    setVarVal(idx_tr1_fail_fail__state, 0);
                    addProbRation(L_p_tr1_fail__pt1);
                    return;
                }
            }
            if((get_tr1_fail_fail__state() == 0) || (get_tr1_fail_fail__state() == -1) && !true){
                setVarVal(idx_tr1_fail_fail__state, get_tr1_fail_fail__state());
                return;
            }
            if((get_tr1_fail_fail__state() == 1)){
                setVarVal(idx_tr1_fail_fail__state, get_tr1_fail_fail__state());
                return;
            }
        }
        void update__tr2_fail(List<Integer> action){
            if((get_tr2_fail_fail__state() == 0) || (get_tr2_fail_fail__state() == -1) && (get_tr1_Tr1() > 0)){
                BigDecimal turn =  new BigDecimal(String.valueOf(dice.nextDouble()));
                if ( turn.compareTo(sampled_p_tr2_fail__pt0) == -1){
                    setVarVal(idx_tr2_fail_fail__state, 1);
                    addProbRation(L_p_tr2_fail__pt0);
                    return;
                }else{
                    setVarVal(idx_tr2_fail_fail__state, 0);
                    addProbRation(L_p_tr2_fail__pt1);
                    return;
                }
            }
            if((get_tr2_fail_fail__state() == 0) || (get_tr2_fail_fail__state() == -1) && !(get_tr1_Tr1() > 0)){
                setVarVal(idx_tr2_fail_fail__state, get_tr2_fail_fail__state());
                return;
            }
            if((get_tr2_fail_fail__state() == 1)){
                setVarVal(idx_tr2_fail_fail__state, get_tr2_fail_fail__state());
                return;
            }
        }
        void update__cb1_fail(List<Integer> action){
            if((get_cb1_fail_fail__state() == 0) || (get_cb1_fail_fail__state() == -1) && true){
                BigDecimal turn =  new BigDecimal(String.valueOf(dice.nextDouble()));
                if ( turn.compareTo(sampled_p_cb1_fail__pt0) == -1){
                    setVarVal(idx_cb1_fail_fail__state, 1);
                    addProbRation(L_p_cb1_fail__pt0);
                    return;
                }else{
                    setVarVal(idx_cb1_fail_fail__state, 0);
                    addProbRation(L_p_cb1_fail__pt1);
                    return;
                }
            }
            if((get_cb1_fail_fail__state() == 0) || (get_cb1_fail_fail__state() == -1) && !true){
                setVarVal(idx_cb1_fail_fail__state, get_cb1_fail_fail__state());
                return;
            }
            if((get_cb1_fail_fail__state() == 1)){
                setVarVal(idx_cb1_fail_fail__state, get_cb1_fail_fail__state());
                return;
            }
        }
    }
