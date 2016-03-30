package de.ovgu.cse.montecarlosimulator.pathSimulation;


import java.util.HashMap;
import java.util.List;


import com.google.common.collect.Multimap;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.montecarlosimulator.util.SamlUtil;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

public class OptimizerConnector {
	
	final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
	final List<NuSMVCounterExample> counterExamples;
	SamlSystem system;
	
	private ProbabilityExtractor e; 
	private HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;
	
	/**
	 * initialize the p vectors
	 * 
	 * @param counterExample
	 */
	public OptimizerConnector(List<NuSMVCounterExample> counterExample, SamlSystem system) {
		this.counterExamples = counterExample;
		this.system = system;
		e = new ProbabilityExtractor();
		e.initPvectors(system);
		probAssignToIndex = e.getProbAssignToIndex();
	}
	
	
	public HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex(){
		return probAssignToIndex;
	}
	
	public ProbabilityExtractor getExtractor(){
		return e;
	}
	/**
	 * starts the optimizer with the needed parameters, the pm value has to be
	 * adjust, if the lowest probability is lower then this bound
	 * 
	 * @param startAt
	 *            - if the first two states are identically (Elbtunnel Model)
	 *            startAt has to be two, else it should be one
	 * @return a class which contains the optimization result and the the
	 *         probAssignToIndex Hashmap
	 */
	public OptimizationResult startOptimizer(){

		SamlLogger.SIMULATOR.info("####### pl ########");
		String test = "";
		for (int i = 0; i < e.pl().length; ++i) {
			test += e.pl()[i] + " ";
		}
		SamlLogger.SIMULATOR.info(test);
		SamlLogger.SIMULATOR.info("####### pv ########");
		test = "";
		for (int i = 0; i < e.pv().length; ++i) {
			test += e.pv()[i] + " ";
		}
		SamlLogger.SIMULATOR.info(test);
		SamlLogger.SIMULATOR.info("####### p ########");
		test = "";
		for (int i = 0; i < e.p().length; ++i) {
			test += e.p()[i] + " ";
		}

		SamlLogger.SIMULATOR.info(test);
		test = "";
		for (int i = 0; i < e.p().length; ++i) {
			test += i + "    ";
		}
		SamlLogger.SIMULATOR.info(test);
		int maxHazard = PathHelper.getMaximumHazardPath(counterExamples);
		int[][] pt = new int[counterExamples.size()][maxHazard];
		
		for (int counterExampleIndex = 0; counterExampleIndex < counterExamples.size(); counterExampleIndex++) {
			NuSMVCounterExample counterExample = counterExamples.get(counterExampleIndex);
			ProbAssignmentCalculator calc = new ProbAssignmentCalculator(counterExample);
			Multimap<Integer, ProbabilisticAssignment> map = calc.calculate();
			int probAssignIndex = 0;
			for (ProbabilisticAssignment key : map.values()) {
				pt[counterExampleIndex][probAssignIndex] = getProbAssignIndex(counterExample.getSamlSystem(), key);
				probAssignIndex++;
			}
		}

		test = "";
		for (int i = 0; i < counterExamples.size(); i++) {
			for (int j = 0; j < maxHazard; j++) {
				test += pt[i][j] + " ";
			}
			test += System.lineSeparator();
		}
		SamlLogger.SIMULATOR.info("####### pt ########");
		SamlLogger.SIMULATOR.info(test);
		SamlLogger.SIMULATOR.info("###############");

		// vector with minimal values. The calculation will not
		// deliver smaller new values for the ImportanceSampling

		double[] pm = new double[e.p().length];
		for (int i = 0; i < e.p().length; i++) {
			pm[i] = 0.000001;
		}

		// #############################
		ISTO.Init(e.p().length); // general dimension for the input and
									// output vectors p, pm, pl, pv and ps

		ISTO.setP(e.p()); // vector with all probabilities from the original model
		ISTO.setPv(e.pv());
		ISTO.setPl(e.pl());
		ISTO.setPm(pm);

		ISTO.setPt(pt);
		ISTO.setMaxiter(22);
		ISTO.setepsF(1e-200);
		ISTO.checkinput();
		ISTO.ExcuteCalculation();

		SamlLogger.SIMULATOR.info(ISTO.getLog());
		Double[] ps = getDoubleArray(ISTO.getPs());

		return new OptimizationResult(ps, probAssignToIndex);
	}
	
	private int getProbAssignIndex(SamlSystem samlSystem, ProbabilisticAssignment assign) {
		List<ProbabilisticAssignment> probAssigns = SamlUtil.getFilteredProbs(assign);
		return probAssigns.indexOf(assign);
	}

	private Double[] getDoubleArray(double[] ps) {
		Double[] res = new Double[ps.length];
		for (int i = 0; i < ps.length; i++) {
			res[i] = ps[i];
		}
		return res;
	}
}
