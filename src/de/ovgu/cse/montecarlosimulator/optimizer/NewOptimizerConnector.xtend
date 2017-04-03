package de.ovgu.cse.montecarlosimulator.optimizer

import com.google.common.collect.Multimap
import de.ovgu.cse.montecarlosimulator.hazard.HazardRepresentationDecryptor
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor
import de.ovgu.cse.vecs.saml.SamlSystem
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample
import de.ovgu.cse.vecs.saml.helper.SamlLogger
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.simulator.decision.ProbAssignmentCalculator
import java.math.BigDecimal
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedList
import java.util.List
import java.util.Arrays
import de.ovgu.cse.montecarlosimulator.OptimizerConnector

class NewOptimizerConnector {
	final package PathSamplingTransitionOptimizer ISTO = new PathSamplingTransitionOptimizer()
	List<Integer> pt
	SamlSystem system
	ProbabilityExtractor e
	HashMap<ProbabilisticAssignment, Integer> probAssignToIndex

	def static NewOptimizerConnector create(SamlSystem system) {
		var NewOptimizerConnector c = new NewOptimizerConnector()
		c.system = system
		c.e = new ProbabilityExtractor()
		c.e.initPvectors(system)
		c.probAssignToIndex = c.e.getProbAssignToIndex()
		return c
	}

	def NewOptimizerConnector withParsedPT(List<List<Integer>> pt) {
		this.pt = new ArrayList
		for (List<Integer> l : pt) {
			for (Integer value : l) {
				this.pt.add(value)
			}
		}
		return this
	}

	def NewOptimizerConnector withProbAssignments(List<List<ProbabilisticAssignment>> probAssignmentPaths) {
		this.pt = createPtByProbAssigns(probAssignmentPaths)
		return this
	}

	def HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex() {
		return probAssignToIndex
	}

	def ProbabilityExtractor getExtractor() {
		return e
	}

	/** 
	 * starts the optimizer with the needed parameters, the pm value has to be
	 * adjust, if the lowest probability is lower then this bound
	 * @return a class which contains the optimization result and the the
	 * probAssignToIndex Hashmap
	 */
	def OptimizationResult startOptimizer() {
		SamlLogger.SIMULATOR.info("####### pl ########")
		var String test = ""
		for (var int i = 0; i < e.pl().length; i++) {
			test += '''«{val _rdIndx_pl=i e.pl().get(_rdIndx_pl)}» '''
		}
		SamlLogger.SIMULATOR.info(test)
		SamlLogger.SIMULATOR.info("####### pv ########")
		test = ""
		for (var int i = 0; i < e.pv().length; i++) {
			test += '''«{val _rdIndx_pv=i e.pv().get(_rdIndx_pv)}»;'''
		}
		SamlLogger.SIMULATOR.info(test)
		SamlLogger.SIMULATOR.info("####### p ########")
		test = ""
		for (var int i = 0; i < e.p().length; i++) {
			test += '''«{val _rdIndx_p=i e.p().get(_rdIndx_p)}»;'''
		}
		SamlLogger.SIMULATOR.info(test)

		test = ""
		var StringBuilder output = new StringBuilder()
		for (Integer i : pt) {
			output.append(i)
			output.append(" ")
		}
		SamlLogger.SIMULATOR.info("####### pt ########")
		SamlLogger.SIMULATOR.info(output.toString())
		test = ""
		for (var int i = 0; i < pt.size(); i++) {
			test += '''«{val _rdIndx_p=pt.get(i) e.p().get(_rdIndx_p)}» '''
		}
		SamlLogger.SIMULATOR.info("####### pt-prob ########")
		SamlLogger.SIMULATOR.info(test)
		SamlLogger.SIMULATOR.info("###############")
		// vector with minimal values. The calculation will not
		// deliver smaller new values for the ImportanceSampling
		var BigDecimal[] pm = newArrayOfSize(e.p().length)
		for (var int i = 0; i < e.p().length; i++) {

			val _wrVal_pm = pm
			val _wrIndx_pm = i
			_wrVal_pm.set(_wrIndx_pm, new BigDecimal("0.00000000000000001"))
		// airbag
		// pm[i] = 0.00000001; // elbtunnel
		}
		// #############################
		// general dimension for the input and
		// output vectors p, pm, pl, pv and ps
		ISTO.setP(OptimizerConnector.convertDoubleArray(e.p()))
		// vector with all probabilities from the original
		// model
		ISTO.setPv(e.pv())
		ISTO.setPl(e.pl())
		ISTO.setPt(pt)

		ISTO.ExcuteCalculation()

		var List<BigDecimal> ps = ISTO.getPs()
		SamlLogger.SIMULATOR.info("new p vals")
		test = ""
		for (var int i = 0; i < ps.length; {
			i = i + 1
		}) {
			test += '''«{val _rdIndx_ps=i ps.get(_rdIndx_ps)}»;'''
		}
		SamlLogger.SIMULATOR.info(test)
		test = ""
		for (var int i = 0; i < pt.size(); i++) {
			test += '''«{val _rdIndx_ps=pt.get(i) ps.get(_rdIndx_ps)}» '''
		}
		SamlLogger.SIMULATOR.info("####### pt-prob-new-prob ########")
		SamlLogger.SIMULATOR.info(test)
		SamlLogger.SIMULATOR.info("###############")
		val fakePt = new ArrayList(1)
		fakePt.add(pt)
		return new OptimizationResult(ps, probAssignToIndex, fakePt)
	}


	def private List<List<Integer>> createPtByCounterExamples(
		List<NuSMVCounterExample> counterExamples) throws HazardNotReachableException {
		var List<List<Integer>> new_pt = new ArrayList()
		for (var int counterExampleIndex = 0; counterExampleIndex < counterExamples.size(); counterExampleIndex++) {
			var NuSMVCounterExample counterexample = counterExamples.get(counterExampleIndex)
			var SamlSystem newSystem = counterexample.getSamlSystem()
			e.initPvectors(newSystem)
			val ProbAssignmentCalculator probCalculator = new ProbAssignmentCalculator(counterexample.getHistory(),
				counterexample.getSamlSystem())
			val Multimap<Integer, ProbabilisticAssignment> hazard = probCalculator.calculate()
			val List<ProbabilisticAssignment> probs = new ArrayList(hazard.values())
			var List<Integer> pt_row = new ArrayList()
			for (var int stateIndex = 0; stateIndex < probs.size(); stateIndex++) {
				if (e.getProbAssignToIndex().get(probs.get(stateIndex)) !== null) {
					var int probabilityIndex = e.getProbAssignToIndex().get(probs.get(stateIndex))
					pt_row.add(probabilityIndex)
				}
			}
			new_pt.add(pt_row)
		}
		return new_pt
	}

	def private List<Integer> createPtByProbAssigns(List<List<ProbabilisticAssignment>> probAssignmentPaths) {
		var List<Integer> new_pt = new ArrayList()
		for (List<ProbabilisticAssignment> hazard : probAssignmentPaths) {
			for (ProbabilisticAssignment assignment : hazard) {
				new_pt.add(e.getProbAssignToIndex().get(assignment))
			}
		}
		return new_pt
	}
}
