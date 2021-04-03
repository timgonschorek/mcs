//package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;
////import java.math.BigDecimal;
//import java.math.MathContext;
//import java.util.Random;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.HashMap;
//import org.apache.commons.lang.ArrayUtils;
//import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
//import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
//import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;
//import de.ovgu.cse.montecarlosimulator.scheduler.NdetChoiceProblImpl;
//import de.ovgu.cse.montecarlosimulator.scheduler.example_ba_scheduler;
//import de.ovgu.cse.montecarlosimulator.scheduler.INdetChoice;
//
//public class example_ba_gen implements ISampler {
//final private int idx_main__state = 0;
//final private int idx_other__state = 1;
//	private int [][] m_stateVal = new int [2][1001];
//
//	private String path = ""; 
//int getVarVal (int varPtr){
//	return this.m_stateVal[varPtr][m_stateValPtr];
//}
//
////void setVarVal(int varPtr, int val){
//	this.m_stateVal[varPtr][this.m_stateValPtr + 1] = val;
//}
//void setVarValInit(int varPtr, int val){
//	this.m_stateVal[varPtr][0] = val;
//}
//
////	public int[][] getPath(){
//		return this.m_stateVal;
//	}
//	private int m_stateValPtr = 0;
//	private Random dice = new Random();
//	private BigDecimal path_prob = BigDecimal.ONE;
//	private BigDecimal path_prob_ratio = BigDecimal.ONE;
//	private BigDecimal path_Varprob_ratio = BigDecimal.ONE;
//	private IOracle oracle;
//	private INdetChoice choice;	
//	private double m_haz = 0;
//	private void addProbRation(BigDecimal prob){
//		//path_prob_ratio = prob.multiply(path_prob_ratio, MathContext.DECIMAL128);
//}
//	private void addVarProbRation(BigDecimal prob){
////		path_Varprob_ratio = prob.multiply(path_Varprob_ratio, MathContext.DECIMAL128);
//	}
//	private void addProb(BigDecimal prob){
//		this.path_prob = this.path_prob.multiply(prob);
//	}
//void update__main(){
//if((getVarVal(idx_main__state) == 0)){
//switch (choice.getForId(0 ) ){
//case 0:{
//		BigDecimal turn = new BigDecimal(dice.nextDouble());
//if(sampled_p_main__pt0.compareTo(turn) >= 1 ){
//setVarVal(idx_main__state, getVarVal(idx_main__state));
//addProbRation(L_p_main__pt0);
//addVarProbRation(vL_p_main__pt0);
//addProb(p_main__pt0);
//
//}else if(sampled_p_main__pt1.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128)) >= 1 ){
//setVarVal(idx_main__state, 1);
//addProbRation(L_p_main__pt1);
//addVarProbRation(vL_p_main__pt1);
//addProb(p_main__pt1);
//
//}else {
//throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//break;}
//case 1:{
//setVarVal(idx_main__state, 2);
//break;}
//default: System.out.println("impossible choice");
//break;
//};}
//
//if((getVarVal(idx_main__state) == 1)){
//switch (choice.getForId(0 ) ){
//case 0:{
//setVarVal(idx_main__state, getVarVal(idx_main__state));
//break;}
//case 1:{
//setVarVal(idx_main__state, 2);
//break;}
//default: System.out.println("impossible choice");
//break;
//};}
//
//if((getVarVal(idx_main__state) == 2)){
//setVarVal(idx_main__state, getVarVal(idx_main__state));
//}
//
//}
//
//void update__other(){
//if(((getVarVal(idx_other__state) == 0) && (getVarVal(idx_main__state) == 2))){
//setVarVal(idx_other__state, 2);
//}
//
//if(((getVarVal(idx_other__state) == 0) && (getVarVal(idx_main__state) == 1))){
//setVarVal(idx_other__state, 1);
//}
//
//if(((getVarVal(idx_other__state) == 0) && (getVarVal(idx_main__state) == 0))){
//setVarVal(idx_other__state, getVarVal(idx_other__state));
//}
//
//if((getVarVal(idx_other__state) == 1)){
//switch (choice.getForId(1 )) {
//case 0:{
//setVarVal(idx_other__state, 1);
//break;}
//case 1:{
//setVarVal(idx_other__state, 2);
//break;}
//default: System.out.println("impossible choice");
//break;
//};}
//
//if((getVarVal(idx_other__state) == 2)){
//		BigDecimal turn = new BigDecimal(dice.nextDouble());
//if(sampled_p_other__pt0.compareTo(turn) >= 1 ){
//setVarVal(idx_other__state, getVarVal(idx_other__state));
//addProbRation(L_p_other__pt0);
//addVarProbRation(vL_p_other__pt0);
//addProb(p_other__pt0);
//
//}else if(sampled_p_other__pt1.compareTo(turn.subtract(sampled_p_other__pt0, MathContext.DECIMAL128)) >= 1 ){
//setVarVal(idx_other__state, 1);
//addProbRation(L_p_other__pt1);
//addVarProbRation(vL_p_other__pt1);
//addProb(p_other__pt1);
//
//}else {
//throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//}
//
//}
//
//void update(){
//String currentState = new String(m_stateVal[0][m_stateValPtr] + ";" + m_stateVal[1][m_stateValPtr]);
//this.path += currentState + " -> ";
//this.choice = this.oracle.getChoiceForState(currentState);
//if (this.choice == null) {
//	System.out.println("Null choice in state "+ currentState);
//}
//this.choice.makeChoice();
//update__main();
//update__other();
//
//
////}
////final BigDecimal p_main__pt0= new BigDecimal("0.9");
//BigDecimal sampled_p_main__pt0 = BigDecimal.ZERO;
//BigDecimal L_p_main__pt0;
//BigDecimal vL_p_main__pt0;
//final BigDecimal p_main__pt1= new BigDecimal("0.1");
//BigDecimal sampled_p_main__pt1 = BigDecimal.ZERO;
//BigDecimal L_p_main__pt1;
//BigDecimal vL_p_main__pt1;
//final BigDecimal p_other__pt0= new BigDecimal("0.5");
//BigDecimal sampled_p_other__pt0 = BigDecimal.ZERO;
//BigDecimal L_p_other__pt0;
//BigDecimal vL_p_other__pt0;
//final BigDecimal p_other__pt1= new BigDecimal("0.5");
//BigDecimal sampled_p_other__pt1 = BigDecimal.ZERO;
//BigDecimal L_p_other__pt1;
//BigDecimal vL_p_other__pt1;
//public example_ba_gen(){
//this.sampled_p_main__pt0 = this.p_main__pt0;
////this.L_p_main__pt0 = p_main__pt0.divide(sampled_p_main__pt0, MathContext.DECIMAL128);
////this.vL_p_main__pt0 = p_main__pt0.pow(2).divide(sampled_p_main__pt0, MathContext.DECIMAL128);
//this.sampled_p_main__pt1 = this.p_main__pt1;
////this.L_p_main__pt1 = p_main__pt1.divide(sampled_p_main__pt1, MathContext.DECIMAL128);
////this.vL_p_main__pt1 = p_main__pt1.pow(2).divide(sampled_p_main__pt1, MathContext.DECIMAL128);
//this.sampled_p_other__pt0 = this.p_other__pt0;
////this.L_p_other__pt0 = p_other__pt0.divide(sampled_p_other__pt0, MathContext.DECIMAL128);
////this.vL_p_other__pt0 = p_other__pt0.pow(2).divide(sampled_p_other__pt0, MathContext.DECIMAL128);
//this.sampled_p_other__pt1 = this.p_other__pt1;
////this.L_p_other__pt1 = p_other__pt1.divide(sampled_p_other__pt1, MathContext.DECIMAL128);
////this.vL_p_other__pt1 = p_other__pt1.pow(2).divide(sampled_p_other__pt1, MathContext.DECIMAL128);
//setVarValInit(idx_main__state, 0);
//setVarValInit(idx_other__state, 0);
//this.oracle = new example_ba_scheduler();
//this.choice = new NdetChoiceProblImpl();
//}
//	public SamplingResult run(int l){
//		int step = 0;
//		while(!verify() && step < l) {
//			update();
//			this.m_stateValPtr++;
//			step++;
//		}
//		//System.out.println(this.path);
//		if (this.m_haz == 0)
//			return new SamplingResult(path_prob_ratio, BigDecimal.ZERO, BigDecimal.ZERO);
//		else
//			return new SamplingResult(path_prob_ratio, path_Varprob_ratio, path_prob);
//		}
//
//	boolean verify(){
//		if(this.m_stateValPtr < 5 && ((getVarVal(idx_main__state) == 2) && (getVarVal(idx_other__state) == 1))){
//			this.m_haz = 1;
//			return true;
//		}else{
//			return false;
//		}
//	}
//}