package de.ovgu.cse.montecarlosimulator.pathSimulation;


import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;

import com.google.common.collect.Multimap;

import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.montecarlosimulator.util.SamlUtil;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class OptimizerConnector {

	final ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
	final List<NuSMVCounterExample> counterExamples;
	SamlSystem system;


	private ProbabilityExtractor e;

	private HashMap<Component, Integer> choice = new HashMap<>();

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

	public HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex() {
		return probAssignToIndex;
	}

	public ProbabilityExtractor getExtractor() {
		return e;
	}

	/**
	 * starts the optimizer with the needed parameters, the pm value has to be
	 * adjust, if the lowest probability is lower then this bound
	 * 
	 * @return a class which contains the optimization result and the the
	 *         probAssignToIndex Hashmap
	 */
	public OptimizationResult startOptimizer() {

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
			test += e.p()[i] + ";";
		}

		SamlLogger.SIMULATOR.info(test);

		List<List<Integer>> new_pt = new ArrayList<>();
		for (int counterExampleIndex = 0; counterExampleIndex < counterExamples.size(); counterExampleIndex++) {
			SamlSystem newSystem = counterExamples.get(counterExampleIndex).getSamlSystem();
			e.initPvectors(newSystem);
			final ProbAssignmentCalculator probCalculator = new ProbAssignmentCalculator(counterExamples.get(counterExampleIndex));
			final Multimap<Integer, ProbabilisticAssignment> hazard = probCalculator.calculate();
			final List<ProbabilisticAssignment> probs = new ArrayList<>(hazard.values());
			List<Integer> pt_row = new ArrayList<>();
			for (int stateIndex = 0; stateIndex < probs.size(); stateIndex++) {
				if (e.getProbAssignToIndex().get(probs.get(stateIndex)) != null)
					pt_row.add(e.getProbAssignToIndex().get(probs.get(stateIndex)));
			}
			new_pt.add(pt_row);
		}

		// refill algorithm, to remove when loop detecting is working
		int max = 0;
		for (List<Integer> row : new_pt) {
			if (row.size() > max) {
				max = row.size();
			}
		}
		for (List<Integer> row : new_pt) {
			int rowSize = row.size();
			for (int i = 0; i < max; i++) {
				if (i >= rowSize) {
					row.add(row.get(i - 1));
				}
			}
		}

		test = "";
		for (int i = 0; i < counterExamples.size(); i++) {
			for (int j = 0; j < new_pt.get(i).size(); j++) {
				test += new_pt.get(i).get(j) + " ";
			}
			test += System.lineSeparator();
		}
		SamlLogger.SIMULATOR.info("####### pt ########");
		SamlLogger.SIMULATOR.info(test);

		test = "";
		for (int i = 0; i < counterExamples.size(); i++) {
			for (int j = 0; j < new_pt.get(i).size(); j++) {
				test += e.p()[new_pt.get(i).get(j)] + " ";
			}
			test += System.lineSeparator();
		}
		SamlLogger.SIMULATOR.info("####### pt-prob ########");
		SamlLogger.SIMULATOR.info(test);
		SamlLogger.SIMULATOR.info("###############");

		// vector with minimal values. The calculation will not
		// deliver smaller new values for the ImportanceSampling

		double[] pm = new double[e.p().length];
		for (int i = 0; i < e.p().length; i++) {
			pm[i] = 0.00000001;
		}

		// #############################
		ISTO.Init(e.p().length); // general dimension for the input and
									// output vectors p, pm, pl, pv and ps

		ISTO.setP(e.p()); // vector with all probabilities from the original
							// model
		ISTO.setPv(e.pv());
		ISTO.setPl(e.pl());
		ISTO.setPm(pm);

		ISTO.setPt(new_pt);
		ISTO.setMaxiter(22);
		ISTO.setepsF(1e-200);
		ISTO.checkinput();
		ISTO.ExcuteCalculation();

		SamlLogger.SIMULATOR.info(ISTO.getLog());
		Double[] ps = getDoubleArray(ISTO.getPs());

		SamlLogger.SIMULATOR.info("new p vals");
		test = "";
		for (int i = 0; i < ps.length; ++i) {
			test += ps[i] + ";";
		}
		SamlLogger.SIMULATOR.info(test);
		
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

	/**
	 * The simulator starts at the last position, to get the trace it goes
	 * backwards through the states (sim.back(1)) It is checked, if there is a
	 * doublicated first state, if yes it is removed.
	 * 
	 * @param sim
	 * @return trace of hazard path
	 */
	private List<SimulatorHistoryState> getTrace(InterpretedSimulator sim) {

		List<SimulatorHistoryState> trace = new ArrayList<SimulatorHistoryState>();
		int hazardLength = sim.getHistory().getKnownStates().size();

		SimulatorHistoryState tempState = null;

		for (int i = hazardLength - 1; i >= 0; --i) {
			trace.add(sim.getCurrentState());

			if (i == 1) {
				tempState = sim.getCurrentState();
			}

			if (i == 0) {
				break;
			}

			try {
				sim.back();
			} catch (SimulatorHistoryToShortException e) {
				SamlLogger.OPTIMIZE.error("Impossible to step back!");
				e.printStackTrace();
			}
		}

		Collections.reverse(trace);

		// init choice with the Components and the default choiceValue
		Set<Component> itComp = sim.getActiveUpdates().keySet();

		for (Component c : itComp) {
			choice.put(c, 0);
		}

		// check if the first 2 states are identical -> if yes one is removed
		// and the original simulator
		// goes back one step less
		if (compareStates(trace.get(0), tempState)) {
			trace.remove(0);
		}
		choice.clear();
		return trace;
	}

	/**
	 * uses a DecisionStrategy to iterate forward through the trace to get the
	 * used probabilities
	 * {@link #compareStates(SimulatorHistoryState, SimulatorHistoryState, HashMap)}
	 * is used for the adjustment of the used NextStateAssignments in the
	 * DecisionStrategy and to compare states
	 * 
	 * @param startAt
	 * @param index
	 * @return EList of probabilisticAssignment which were used in the
	 *         hazardpath
	 */
	private List<ProbabilisticAssignment> getProbAssignsOfHazard(NuSMVCounterExample counterExample) {

		// initialize InterpretedSimulator
		InterpretedSimulator sim = null;
		try {
			sim = new InterpretedSimulator(counterExample.getSamlSystem());
		} catch (ValidationException e1) {
			e1.printStackTrace();
		}
		sim.setHistory(counterExample.getHistory());

		// get the States of the Hazard path (history did not work as expected)
		List<SimulatorHistoryState> trace = getTrace(sim);

		// System.out.println("############################");
		// for(SimulatorHistoryState simh : trace)
		// {
		// for(Entry<Declaration, BigDecimal> d :
		// simh.getNumericStateValues().entrySet())
		// {
		// System.out.println(d.getKey().getName() + " = " + d.getValue());
		// }
		// System.out.println(System.lineSeparator());
		// }
		// System.out.println("############################");

		// get the length of the hazard path
		// int hazardLength = sim.getHistory().getKnownStates().size();
		int hazardLength = trace.size();

		List<ProbabilisticAssignment> hazardProbAssigns = new ArrayList<>();

		// set decision to execute the forward iteration through the hazard path
		// and get the used probabilities
		Decision decision = new Decision();
		DecisionForForwardIteration dffI = new DecisionForForwardIteration();

		// output of the Decision class
		List<Component> actualComponents;

		// iterate through the Hazard path
		for (int i = 0; i < hazardLength - 1; ++i) {

			// init choice with the Components and the default choiceValue
			Set<Component> itComp = sim.getActiveUpdates().keySet();
			for (Component c : itComp) {
				choice.put(c, 0);
			}

			// as long as the right combination of used probAssigns is not found
			// it continues
			while (true) {
				// set the actual choice
				dffI.setChoice(choice);

				// make the decision with the actual choice
				decision = dffI.makeDecision(sim.getActiveUpdates());
				try {
					sim.doNext(decision);
				} catch (IncompleteDecisionException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				// if the reached state is not the one which is in the hazard
				// path, choice will be adapted by compareStates
				if (!compareStates(sim.getCurrentState(), trace.get(i + 1))) {

					dffI.clearComponentList();
					SamlLogger.SIMULATOR.info("####_-_failed_-_####");

					// go back, try with new choices
					try {
						sim.back(1);
					} catch (SimulatorHistoryToShortException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
				// match
				else {
					SamlLogger.SIMULATOR.info("######### passed ######### State: " + i + " -> " + "next");
					break;
				}

			}

			// get the components, which were active
			actualComponents = dffI.getActualComponent();
			for (Component actualComponent : actualComponents) {
				// get used Probability
				EObject prob = decision.getComponentAssignments(actualComponent).eContainer();

				hazardProbAssigns.add((ProbabilisticAssignment) prob);
			}

			// reset for next step
			choice.clear();

			dffI.clearComponentList();
		}
		return hazardProbAssigns;
	}

	/**
	 * compares the reached state (from simulator) and the wanted state (Hazard)
	 * and sets the wanted adaptions adaptions -> which nextStateAssignments are
	 * used to get in to the next state choice - which nextStateAssignment is
	 * choosen at the component (needed to iterate forward through the
	 * simulator)
	 * 
	 * @param state1
	 *            - actual state in the simulator
	 * @param state2
	 *            - wanted state (from the trace)
	 * @return if the declarations of a state have the same values
	 */
	private boolean compareStates(SimulatorHistoryState state1, SimulatorHistoryState state2) {
		// iterates through the components and compares the values of the
		// declarations of the component
		// SamlLogger.SIMULATOR.info("Reached State -- Wanted State");

		boolean value = true;
		Set<Component> components = choice.keySet();

		for (Component co : components) {

			// The Init component is not contained in in the state of the
			// simulator
			if (co.getName().equals("__INITCOMP__")) {
				continue;
			}
			EList<Declaration> declarations = co.getContent().getDeclaration();

			for (Declaration d : declarations) {

				if ((state1.getNumericValue(d) == null || state2.getNumericValue(d) == null)) {
					// SamlLogger.SIMULATOR.info("A Numeric Value is null.");
					// if there is no match, another NextStateAssignment has to
					// be chosen in the decision
					if (!(state1.getEnumValue(d).equals(state2.getEnumValue(d)))) {
						// output the wrong
						SamlLogger.SIMULATOR.info("Fail: " + d.getName() + ": " + state1.getEnumValue(d) + " -- "
								+ state2.getEnumValue(d));

						// chose the next one
						choice.put(co, choice.get(co) + 1);

						// if one doesn't match, the output is false
						value = false;
						break;
					}

				}
				// if there is no match, another NextStateAssignment has to be
				// chosen in the decision
				else if (!(state1.getNumericValue(d).equals(state2.getNumericValue(d)))) {
					// output the wrong
					SamlLogger.SIMULATOR.info("Fail: " + d.getName() + ": " + state1.getNumericValue(d) + " -- "
							+ state2.getNumericValue(d));

					// chose the next one
					choice.put(co, choice.get(co) + 1);

					// if one doesn't match, the output is false
					value = false;
					break;
				}
			}
		}

		return value;
	}
}
