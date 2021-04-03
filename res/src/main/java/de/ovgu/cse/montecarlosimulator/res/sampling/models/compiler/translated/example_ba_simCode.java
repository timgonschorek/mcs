//package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;
////import java.math.BigDecimal;
//import java.math.BigInteger;
//import java.math.MathContext;
//import java.math.RoundingMode;
//import java.util.Random;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//import java.util.HashMap;
//import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
//import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
//import de.ovgu.cse.montecarlosimulator.scheduler.INdetChoice;
//import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;
//
//public class example_ba_simCode implements ISampler {
//final private int idx_main__state = 0;
//final private int idx_other__state = 1;
//	private int [][] m_stateVal = new int [2][1001];
//	private INdetChoice choice;
//	private IOracle oracle;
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
//	private BigDecimal pathProbRatio = BigDecimal.ONE;
//	private BigDecimal pathVarprobRatio = BigDecimal.ONE;
//	private BigDecimal pathProb = BigDecimal.ONE;
//	private double m_haz = 0;
//	private void chooseTransition(int transIdx) {
//		m_transitionCounter[transIdx]++;
//	}
//
//	private void probComprehension() {
//		/*BigDecimal pathProbRatioSum = BigDecimal.ONE;
//		BigDecimal pathVarprobRatioSum = BigDecimal.ONE;
//		BigDecimal pathProbSum = BigDecimal.ONE;
//		for (int i = 0; i < m_transitionCounter.length; ++i) {
//			pathProbRatioSum = pathProbRatioSum.multiply(m_probRationVals[i].pow(m_transitionCounter[i], MathContext.DECIMAL128), MathContext.DECIMAL128);
//			//pathVarprobRatioSum = pathVarprobRatioSum.multiply(m_varProbRationVals[i].pow(m_transitionCounter[i], MathContext.DECIMAL128), MathContext.DECIMAL128);
//			//pathProbSum = pathProbSum.multiply(m_probVals[i].pow(m_transitionCounter[i], MathContext.DECIMAL128), MathContext.DECIMAL128);
//		}
//		pathProbRatio = pathProbRatioSum;
//		pathVarprobRatio = pathVarprobRatioSum;
//		pathProb = pathProbSum;*/
//	}
//
//void update__main(){
//if((getVarVal(idx_main__state) == 0)){
//switch (choice.getForId(0)) {
//case 0:{
//		BigDecimal turn = new BigDecimal(dice.nextDouble());
//if (sampled_p_main__pt0.compareTo(turn) >= 1 ) {
//setVarVal(idx_main__state, getVarVal(idx_main__state));
//chooseTransition(m_transitionCounterIdx_p_main__pt0);
//} else if (sampled_p_main__pt1.compareTo(turn.subtract(sampled_p_main__pt0, MathContext.DECIMAL128)) >= 1 ) {
//setVarVal(idx_main__state, 1);
//chooseTransition(m_transitionCounterIdx_p_main__pt1);
//} else {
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
//switch (choice.getForId(0)) {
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
//switch (choice.getForId(1)) {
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
//if (sampled_p_other__pt0.compareTo(turn) >= 1 ) {
//setVarVal(idx_other__state, getVarVal(idx_other__state));
//chooseTransition(m_transitionCounterIdx_p_other__pt0);
//} else if (sampled_p_other__pt1.compareTo(turn.subtract(sampled_p_other__pt0, MathContext.DECIMAL128)) >= 1 ) {
//setVarVal(idx_other__state, 1);
//chooseTransition(m_transitionCounterIdx_p_other__pt1);
//} else {
//throw new RuntimeException("Something bad happened with the proabilistic assignments!");}
//}
//
//}
//
//void update(){
//	String currentState = m_stateVal[0][m_stateValPtr] + ";" + m_stateVal[1][m_stateValPtr];
//	//oracle.addCurrentState(currentState);
//	choice = oracle.getChoiceForState(currentState);
//	if (choice != null) {
//		choice.makeChoice();
//	}
//update__main();
//update__other();
//
//			this.m_stateValPtr++;
//
////}
////final BigDecimal p_main__pt0 = new BigDecimal("0.9");
//BigDecimal sampled_p_main__pt0 = BigDecimal.ZERO;
//final int m_transitionCounterIdx_p_main__pt0 = 0;
//final BigDecimal p_main__pt1 = new BigDecimal("0.1");
//BigDecimal sampled_p_main__pt1 = BigDecimal.ZERO;
//final int m_transitionCounterIdx_p_main__pt1 = 1;
//final BigDecimal p_other__pt0 = new BigDecimal("0.5");
//BigDecimal sampled_p_other__pt0 = BigDecimal.ZERO;
//final int m_transitionCounterIdx_p_other__pt0 = 2;
//final BigDecimal p_other__pt1 = new BigDecimal("0.5");
//BigDecimal sampled_p_other__pt1 = BigDecimal.ZERO;
//final int m_transitionCounterIdx_p_other__pt1 = 3;
//
//
//private int[] m_transitionCounter = new int[4];
//private BigDecimal[] m_probRationVals = new BigDecimal[4];
//private BigDecimal[] m_varProbRationVals = new BigDecimal[4];
//private final BigDecimal[] m_probVals = {
//	p_main__pt0,
//	p_main__pt1,
//	p_other__pt0,
//	p_other__pt1
//};
//
//private final BigDecimal[] m_probVals2 = {
//	p_main__pt0.pow(2),
//	p_main__pt1.pow(2),
//	p_other__pt0.pow(2),
//	p_other__pt1.pow(2)
//};
//
//public example_ba_simCode (IOracle _oracle){
//this.sampled_p_main__pt0 = this.p_main__pt0;
////this.m_probRationVals[0] = m_probVals[0].divide(pt[0], MathContext.DECIMAL128);
////this.m_varProbRationVals[0] = m_probVals2[0].divide(pt[0], MathContext.DECIMAL128);
//this.sampled_p_main__pt1 = this.p_main__pt1;
////this.m_probRationVals[1] = m_probVals[1].divide(pt[1], MathContext.DECIMAL128);
////this.m_varProbRationVals[1] = m_probVals2[1].divide(pt[1], MathContext.DECIMAL128);
//this.sampled_p_other__pt0 = this.p_other__pt0;
////this.m_probRationVals[2] = m_probVals[2].divide(pt[2], MathContext.DECIMAL128);
////this.m_varProbRationVals[2] = m_probVals2[2].divide(pt[2], MathContext.DECIMAL128);
//this.sampled_p_other__pt1 = this.p_other__pt1;
////this.m_probRationVals[3] = m_probVals[3].divide(pt[3], MathContext.DECIMAL128);
////this.m_varProbRationVals[3] = m_probVals2[3].divide(pt[3], MathContext.DECIMAL128);*/
//setVarValInit(idx_main__state, 0);
//setVarValInit(idx_other__state, 0);
//
//this.oracle = _oracle;
//}
//	public SamplingResult run(int l) {
//		int step = 0;
//		while(!verify() && step < l) {
//			update();
//			step++;
//		}
//		probComprehension();
//		if (this.m_haz == 0)
//			return new SamplingResult(pathProbRatio, BigDecimal.ZERO, BigDecimal.ZERO);
//		else
//			return new SamplingResult(pathProbRatio, pathVarprobRatio, pathProb);
//		}
//
//	boolean verify(){
//		if(this.m_stateValPtr <= 5 && ((getVarVal(idx_main__state) == 2) && (getVarVal(idx_other__state) == 1))){
//			this.m_haz = 1;
//			return true;
//		}else{
//			return false;
//		}
//	}
//}