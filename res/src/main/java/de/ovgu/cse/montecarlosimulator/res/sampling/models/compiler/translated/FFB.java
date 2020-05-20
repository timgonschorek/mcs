package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;

public class FFB implements ISampler {
final int ffb__COMP__pos_crossing = 900;
final int ffb__COMP__pos_sensor_passed = 950;
final double ffb__COMP__p_close_sensor_fails = (1.0 * 3.5E-8);
final double ffb__COMP__p_pass_sensor_fails = (1.0 * 3.5E-8);
final double ffb__COMP__p_brakes_fail = (1.0 * 3.5E-8);
final double ffb__COMP__p_comm_fails = (1.0 * 3.5E-8);
final double ffb__COMP__p_act_fails = (1.0 * 3.5E-8);
final int ffb__COMP__v_max = 16;
final int ffb__COMP__closing_time_delay = 11;
final int ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__IDLE = 0;
final int ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED = 1;
final int ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_ACK_RECEIVED = 2;
final int ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN = 0;
final int ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING = 1;
final int ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED = 2;
final int ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK = 3;
final int ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__IDLE = 0;
final int ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE = 1;
final int ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__CLEARED_TO_PASS = 2;
final int ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING = 3;
        double formula__ffb__COMP__max_braking_distance;
        double formula__ffb__COMP__pos_brake;
        double formula__ffb__COMP__pos_close;
        int formula__ffb__COMP__nextPos;
        boolean formula__ffb__COMP__Hazard;
        boolean formula__ffb__COMP__Communication__COMP__fails;
        boolean formula__ffb__COMP__Communication__COMP__seemsClosed;
        boolean formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseRequest;
        boolean formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseAck;
        boolean formula__ffb__COMP__Communication__COMP__Control__COMP__demand;
        boolean formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails;
        boolean formula__ffb__COMP__Barrier__COMP__shouldOpen;
        boolean formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails;
        boolean formula__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__COMP__CloseSensorFail__fails;
        boolean formula__ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__COMP__PassSensorFail__fails;
        int formula__ffb__COMP__Train__COMP__pos;
        boolean formula__ffb__COMP__Train__COMP__Control__COMP__closeAckReceived;
        boolean formula__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__COMP__BrakesFail__fails;
final private int idx___INITCOMP____state = 0;
final private int idx_ffb__COMP__Communication__state = 1;
final private int idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state = 2;
final private int idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state = 3;
final private int idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state = 4;
final private int idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state = 5;
final private int idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state = 6;
final private int idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer = 7;
final private int idx_ffb__COMP__Train__COMP__Control__state = 8;
final private int idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value = 9;
final private int idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value = 10;
final private int idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value = 11;
final private int idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state = 12;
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
    System.out.println(prob.toEngineeringString());
        path_prob_ratio = prob.multiply(path_prob_ratio, MathContext.DECIMAL128);
    System.out.println(path_prob_ratio.toEngineeringString());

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

        void update__ffb__COMP__Communication(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails)){
        setVarVal(idx_ffb__COMP__Communication__state, getVarVal(idx_ffb__COMP__Communication__state));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__IDLE)) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE)))){
        setVarVal(idx_ffb__COMP__Communication__state, ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__IDLE)) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) != ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE)))){
        setVarVal(idx_ffb__COMP__Communication__state, getVarVal(idx_ffb__COMP__Communication__state));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)) && !formula__ffb__COMP__Communication__COMP__seemsClosed))){
        setVarVal(idx_ffb__COMP__Communication__state, getVarVal(idx_ffb__COMP__Communication__state));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((!formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)) && formula__ffb__COMP__Communication__COMP__seemsClosed))){
        setVarVal(idx_ffb__COMP__Communication__state, ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_ACK_RECEIVED);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (!formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_ACK_RECEIVED)))){
        setVarVal(idx_ffb__COMP__Communication__state, getVarVal(idx_ffb__COMP__Communication__state));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Communication__state, getVarVal(idx_ffb__COMP__Communication__state));
        }

        }

        void update__ffb__COMP__Communication__COMP__Control__COMP__ControlFail(){
        if((((getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == -1)) && formula__ffb__COMP__Communication__COMP__Control__COMP__demand)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state, 1);
        addProbRation(L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0);
        addVarProbRation(vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0);
        addProb(p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0);
            System.out.println("p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0");

        }else if(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state, 0);
        addProbRation(L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1);
        addVarProbRation(vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1);
        addProb(p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1);
            System.out.println("p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1");

        }else {
            System.out.println("!!! ERROR !!!");

            throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == -1)) && !formula__ffb__COMP__Communication__COMP__Control__COMP__demand)){
        setVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state, getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state));
        }

        if((getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == 1)){
        setVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state, getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state));
        }

        }

        void update__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail(){
        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state, 1);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0");

        }else if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state, 0);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1");

        }else {
            System.out.println("!!! ERROR !!!");

            throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == -1)) && !true)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state));
        }

        if((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == 1)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state));
        }

        }

        void update__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail(){
        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state, 1);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0");

        }else if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state, 0);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1");

        }else {
            System.out.println("!!! ERROR !!!");

            throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == -1)) && !true)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state));
        }

        if((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == 1)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state));
        }

        }

        void update__ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail(){
        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state, 1);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0");

        }else if(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state, 0);
        addProbRation(L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1);
        addVarProbRation(vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1);
        addProb(p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1);
            System.out.println("p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1");

        }else {
            System.out.println("!!! ERROR !!!");

            throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == -1)) && !true)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state));
        }

        if((getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == 1)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state));
        }

        }

        void update__ffb__COMP__Barrier__COMP__Barrier__P_STATE__state(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN) && !(getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN) && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) > 0)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) == 0)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && !formula__ffb__COMP__Barrier__COMP__shouldOpen))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && formula__ffb__COMP__Barrier__COMP__shouldOpen) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && formula__ffb__COMP__Barrier__COMP__shouldOpen) && formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state));
        }

        }

        void update__ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN) && !(getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__OPEN) && (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 5);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) > 0)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) - 1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSING) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) == 0)))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 26);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && !formula__ffb__COMP__Barrier__COMP__shouldOpen))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) - 1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && formula__ffb__COMP__Barrier__COMP__shouldOpen) && !formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && formula__ffb__COMP__Barrier__COMP__shouldOpen) && formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__STUCK))){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer));
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer));
        }

        }

        void update__ffb__COMP__Train__COMP__Control(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__IDLE) && !(formula__ffb__COMP__Train__COMP__pos >= formula__ffb__COMP__pos_close)))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__IDLE);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__IDLE) && (formula__ffb__COMP__Train__COMP__pos >= formula__ffb__COMP__pos_close)))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE) && !formula__ffb__COMP__Train__COMP__Control__COMP__closeAckReceived) && !(formula__ffb__COMP__Train__COMP__pos >= formula__ffb__COMP__pos_brake)))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE) && formula__ffb__COMP__Train__COMP__Control__COMP__closeAckReceived))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__CLEARED_TO_PASS);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE) && !formula__ffb__COMP__Train__COMP__Control__COMP__closeAckReceived) && (formula__ffb__COMP__Train__COMP__pos >= formula__ffb__COMP__pos_brake)))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__CLEARED_TO_PASS))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__CLEARED_TO_PASS);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING))){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Train__COMP__Control__state, getVarVal(idx_ffb__COMP__Train__COMP__Control__state));
        }

        }

        void update__ffb__COMP__Train__COMP__Physics__COMP__Position(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value)) < 1000))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value, (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value)));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value)) >= 1000))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value, 1000);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value, getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value));
        }

        }

        void update__ffb__COMP__Train__COMP__Physics__COMP__Velocity(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value)) <= 0))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value, 0);
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && (((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value)) > 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value)) < ffb__COMP__v_max))))update__ffb__COMP__Train__COMP__Physics__COMP__Acceleration();


        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value)) >= ffb__COMP__v_max))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value, ffb__COMP__v_max);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value, getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value));
        }

        }

        void update__ffb__COMP__Train__COMP__Physics__COMP__Acceleration(){
        if(((getVarVal(idx___INITCOMP____state) == 0) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) != ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING))){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, 0);
        addProbRation(L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0);
        addVarProbRation(vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0);
        addProb(p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0);
            System.out.println("p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0");
        }else if(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, 1);
        addProbRation(L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1);
        addVarProbRation(vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1);
        addProb(p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1);
            System.out.println("p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1");

        }else {
            System.out.println("!!! ERROR !!!");
        throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING) && !formula__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__COMP__BrakesFail__fails))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, -(1));
        }

        if(((getVarVal(idx___INITCOMP____state) == 0) && ((getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__BRAKING) && formula__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__COMP__BrakesFail__fails))){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, 0);
        }

        if((getVarVal(idx___INITCOMP____state) == 1)){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value));
        }

        }

        void update__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail(){
        if((((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == -1)) && true)){
        BigDecimal turn = new BigDecimal(dice.nextDouble());
        if(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0.compareTo(turn) >= 1 ){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state, 1);
        addProbRation(L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0);
        addVarProbRation(vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0);
        addProb(p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0);
            System.out.println("p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0");

        }else if(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1.compareTo(turn.subtract(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0, MathContext.DECIMAL128)) >= 1 ){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state, 0);
        addProbRation(L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1);
        addVarProbRation(vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1);
        addProb(p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1);
            System.out.println("p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1");

        }else {
            System.out.println("!!! ERROR !!!");

            throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
        }

        if((((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == 0) || (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == -1)) && !true)){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state, getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state));
        }

        if((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == 1)){
        setVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state, getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state));
        }

        }

        void update(){
        formula__ffb__COMP__max_braking_distance = 200;

        formula__ffb__COMP__pos_brake = (ffb__COMP__pos_crossing - formula__ffb__COMP__max_braking_distance);

        formula__ffb__COMP__pos_close = (formula__ffb__COMP__pos_brake - (ffb__COMP__closing_time_delay * ffb__COMP__v_max));

        formula__ffb__COMP__nextPos = (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) + getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value));

        formula__ffb__COMP__Hazard = ((!(getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) <= ffb__COMP__pos_crossing)) && (formula__ffb__COMP__nextPos > ffb__COMP__pos_crossing));

        formula__ffb__COMP__Communication__COMP__fails = formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails;

        formula__ffb__COMP__Communication__COMP__seemsClosed = ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) || formula__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__COMP__CloseSensorFail__fails);

        formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseRequest = ((getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__IDLE) && (getVarVal(idx_ffb__COMP__Train__COMP__Control__state) == ffb__COMP__Train__COMP____ENUM__TRAIN_STATE__MUNE__WAIT_FOR_CLOSE));

        formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseAck = ((getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_REQUESTED) && ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) || formula__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__COMP__CloseSensorFail__fails));

        formula__ffb__COMP__Communication__COMP__Control__COMP__demand = (formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseRequest || formula__ffb__COMP__Communication__COMP__Control__COMP__shouldSendCloseAck);

        formula__ffb__COMP__Communication__COMP__Control__COMP__ControlFail__COMP__ControlFail__fails = (getVarVal(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state) == 1);

        formula__ffb__COMP__Barrier__COMP__shouldOpen = (((getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value) > ffb__COMP__pos_sensor_passed) || ((getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state) == ffb__COMP__Barrier__COMP____ENUM__BARRIER_STATE__MUNE__CLOSED) && (getVarVal(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer) == 0))) || formula__ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__COMP__PassSensorFail__fails);

        formula__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__COMP__ActuatorFail__fails = (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state) == 1);

        formula__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__COMP__CloseSensorFail__fails = (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state) == 1);

        formula__ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__COMP__PassSensorFail__fails = (getVarVal(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state) == 1);

        formula__ffb__COMP__Train__COMP__pos = getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value);

        formula__ffb__COMP__Train__COMP__Control__COMP__closeAckReceived = (getVarVal(idx_ffb__COMP__Communication__state) == ffb__COMP__Communication__COMP____ENUM__COMM_STATE__MUNE__CLOSE_ACK_RECEIVED);

        formula__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__COMP__BrakesFail__fails = (getVarVal(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state) == 1);

        update____INITCOMP__();
        update__ffb__COMP__Communication();
        update__ffb__COMP__Communication__COMP__Control__COMP__ControlFail();
        update__ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail();
        update__ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail();
        update__ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail();
        update__ffb__COMP__Barrier__COMP__Barrier__P_STATE__state();
        update__ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer();
        update__ffb__COMP__Train__COMP__Control();
        update__ffb__COMP__Train__COMP__Physics__COMP__Position();
        update__ffb__COMP__Train__COMP__Physics__COMP__Velocity();
        update__ffb__COMP__Train__COMP__Physics__COMP__Acceleration();
        update__ffb__COMP__Train__COMP__Physics__COMP__BrakesFail();
            System.out.println("!!! next step !!!");

        }
final BigDecimal p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0= new BigDecimal(ffb__COMP__p_comm_fails);
        BigDecimal sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0;
        BigDecimal vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0;
final BigDecimal p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1= new BigDecimal("1").subtract(new BigDecimal(ffb__COMP__p_comm_fails), MathContext.DECIMAL128);
        BigDecimal sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1;
        BigDecimal vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0= new BigDecimal(ffb__COMP__p_act_fails);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1= new BigDecimal("1").subtract(new BigDecimal(ffb__COMP__p_act_fails), MathContext.DECIMAL128);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0= new BigDecimal(ffb__COMP__p_close_sensor_fails);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1= new BigDecimal("1").subtract(new BigDecimal(ffb__COMP__p_close_sensor_fails), MathContext.DECIMAL128);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0= new BigDecimal(ffb__COMP__p_pass_sensor_fails);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0;
final BigDecimal p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1= new BigDecimal("1").subtract(new BigDecimal(ffb__COMP__p_pass_sensor_fails), MathContext.DECIMAL128);
        BigDecimal sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1;
        BigDecimal vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1;
final BigDecimal p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0= new BigDecimal("0.5");
        BigDecimal sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0;
        BigDecimal vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0;
final BigDecimal p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1= new BigDecimal("0.5");
        BigDecimal sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1;
        BigDecimal vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1;
final BigDecimal p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0= new BigDecimal(ffb__COMP__p_brakes_fail);
        BigDecimal sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0;
        BigDecimal vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0;
final BigDecimal p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1= new BigDecimal("1").subtract(new BigDecimal(ffb__COMP__p_brakes_fail), MathContext.DECIMAL128);
        BigDecimal sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1 = BigDecimal.ZERO;
        BigDecimal L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1;
        BigDecimal vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1;
public FFB(BigDecimal[] pt){
    System.out.println(p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0.toEngineeringString());
    System.out.println(p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1.toEngineeringString());
        this.sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0 = pt[0];
        this.L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0 = p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0.divide(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0 = p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0.pow(2).divide(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1 = pt[1];
        this.L_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1 = p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1.divide(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1 = p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1.pow(2).divide(sampled_p_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__pt1, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0 = pt[2];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1 = pt[3];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__pt1, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0 = pt[4];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1 = pt[5];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__pt1, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0 = pt[6];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0 = p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1 = pt[7];
        this.L_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1.divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1 = p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1.pow(2).divide(sampled_p_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__pt1, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0 = pt[8];
        this.L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0 = p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0.divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0 = p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0.pow(2).divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1 = pt[9];
        this.L_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1 = p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1.divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1 = p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1.pow(2).divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__pt1, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0 = pt[10];
        this.L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0 = p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0.divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0 = p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0.pow(2).divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt0, MathContext.DECIMAL128);
        this.sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1 = pt[11];
        this.L_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1 = p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1.divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1, MathContext.DECIMAL128);
        this.vL_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1 = p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1.pow(2).divide(sampled_p_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__pt1, MathContext.DECIMAL128);
        setVarValInit(idx___INITCOMP____state, 1);
        setVarValInit(idx_ffb__COMP__Communication__state, 0);
        setVarValInit(idx_ffb__COMP__Communication__COMP__Control__COMP__ControlFail__fail__state, -1);
        setVarValInit(idx_ffb__COMP__Barrier__COMP__Physics__COMP__ActuatorFail__fail__state, -1);
        setVarValInit(idx_ffb__COMP__Barrier__COMP__Physics__COMP__CloseSensorFail__fail__state, -1);
        setVarValInit(idx_ffb__COMP__Barrier__COMP__Physics__COMP__PassSensorFail__fail__state, -1);
        setVarValInit(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__state__state, 0);
        setVarValInit(idx_ffb__COMP__Barrier__COMP__Barrier__P_STATE__timer__timer, 0);
        setVarValInit(idx_ffb__COMP__Train__COMP__Control__state, 0);
        setVarValInit(idx_ffb__COMP__Train__COMP__Physics__COMP__Position__value, 0);
        setVarValInit(idx_ffb__COMP__Train__COMP__Physics__COMP__Velocity__value, 16);
        setVarValInit(idx_ffb__COMP__Train__COMP__Physics__COMP__Acceleration__value, 0);
        setVarValInit(idx_ffb__COMP__Train__COMP__Physics__COMP__BrakesFail__fail__state, -1);
        }
public SamplingResult run(int l){
        int step = 0;
        while(!verify() && step < l) {
        update();
        this.m_stateValPtr++;
        step++;
        }
        if (this.m_haz == 0)
        return new SamplingResult(path_prob_ratio, BigDecimal.ZERO, BigDecimal.ZERO);
        else
        return new SamplingResult(path_prob_ratio, path_Varprob_ratio, path_prob);
        }

        boolean verify(){
        if(this.m_stateValPtr <= (57 + 1) && formula__ffb__COMP__Hazard){
        this.m_haz = 1;
        return true;
        }else{
        return false;
        }
        }
        }