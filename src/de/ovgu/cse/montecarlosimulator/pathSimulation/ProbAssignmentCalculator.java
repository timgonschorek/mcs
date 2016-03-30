package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.math3.util.Pair;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import de.ovgu.cse.montecarlosimulator.util.SamlUtil;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

/**
 * Little calculator that enables to simulate over all
 * {@link SimulatorHistoryState} of {@link NuSMVCounterExample} to collect used
 * {@link ProbabilisticAssignment}.
 * 
 * 
 * TODO: replace RuntimeExceptions by individual ones TODO: connect to
 * OptimizerConnector
 * 
 * @author Philipp Bergt
 * @param <X>
 *
 */
public class ProbAssignmentCalculator<X> {

	final NuSMVCounterExample counterExample;
	final Simulator simulator;
	final DecisionForwardIteration decisionStrategy = new DecisionForwardIteration();
	final Multimap<Integer, ProbabilisticAssignment> validAssignments = ArrayListMultimap.create();

	/**
	 * Constructs new {@link ProbAssignmentCalculator} by adding
	 * {@link NuSMVCounterExample}.
	 */
	public ProbAssignmentCalculator(NuSMVCounterExample counterExample) {
		this.counterExample = counterExample;
		try {
			simulator = new InterpretedSimulator(counterExample.getSamlSystem());
		} catch (ValidationException e) {
			throw new RuntimeException();
		}
		simulator.setDecisionStrategy(decisionStrategy);
	}

	/**
	 * Calculates all selected assignments.
	 * 
	 * @return assignments keyed to simulation step
	 */
	public Multimap<Integer, ProbabilisticAssignment> calculate() {
		final List<SimulatorHistoryState> hazardPath = getAllStates(counterExample.getHistory());
		// skip first state
		for (int i = 1; i < hazardPath.size(); i++) {
			try {
				SimulatorHistoryState desiredState = hazardPath.get(i);
				if (!simulateToState(desiredState)) {
					throw new RuntimeException();
				}
			} catch (NoDecisionStrategyException 
					| IncompleteDecisionException 
					| SimulatorHistoryToShortException e) {
				throw new RuntimeException();
			}
			collectSelectedAssignments(i - 1);
			decisionStrategy.clearSelectedAssignments();
		}
		return validAssignments;
	}

	/**
	 * Simulates back and forth until specified {@link SimulatorHistoryState} is
	 * found.
	 * @param <V>
	 * 
	 * @param simulator
	 * @param desiredState
	 * @return true, if desired {@link SimulatorHistoryState} was reached
	 * @throws NoDecisionStrategyException
	 * @throws IncompleteDecisionException
	 * @throws SimulatorHistoryToShortException
	 */
	private <V> boolean simulateToState(SimulatorHistoryState desiredState)
			throws NoDecisionStrategyException, IncompleteDecisionException, SimulatorHistoryToShortException {
		if (simulate(desiredState)) {
			return true;
		}
		simulator.back();
		// skip one step because of decision init
		for (int i = 1; i < getMaxAssignmentSize(simulator.getActiveUpdates().values()); i++) {
			SamlLogger.ALL.info("i: " + i + " to max: " + getMaxAssignmentSize(simulator.getActiveUpdates().values()));
			HashMap<Declaration, BigDecimal> map = desiredState.getNumericStateValues();
			if (simulate(desiredState)) {
				return true;
			}
			simulator.back();
		}
		return false;
	}

	/**
	 * Simulates one step forward to next state and checks if specified
	 * {@link SimulatorHistoryState} is reached. In addition it adapts
	 * {@link #decisionStrategy}, if it's necessary.
	 * 
	 * @param desiredState
	 * @return true, if desired {@link SimulatorHistoryState} is reached,
	 *         otherwise false
	 * @throws NoDecisionStrategyException
	 * @throws IncompleteDecisionException
	 */
	private boolean simulate(SimulatorHistoryState desiredState)
			throws NoDecisionStrategyException, IncompleteDecisionException {
		simulator.next();
		SamlLogger.ALL.info("Trace: " + simulator.getCurrentState().getTrace());
		return hasReached(desiredState);
	}

	/**
	 * Checks if {@link Simulator} has reached desired
	 * {@link SimulatorHistoryState}. If {@link Simulator} didn't reach desired
	 * {@link SimulatorHistoryState}, {@link DecisionStrategy} will be adapted.
	 * 
	 * @param simulator
	 *            used {@link Simulator}
	 * @param desiredState
	 *            {@link SimulatorHistoryState} should be reached
	 * @return true, if {@link Simulator} has reached
	 *         {@link SimulatorHistoryState}, otherwise false
	 */
	private boolean hasReached(SimulatorHistoryState desiredState) {
		final SimulatorHistoryState currentState = simulator.getHistory().getCurrentState();
		final Multimap<Component, Pair<Declaration, BigDecimal>> declarations = getDeclarationsByState(currentState);
		final Map<Component, Update> activeUpdates = simulator.getActiveUpdates();
		final DecisionForwardIteration decisionStrategy = (DecisionForwardIteration) simulator.getDecisionStrategy();
		final Map<Component, ProbabilisticAssignment> selectedAssignments = decisionStrategy.getSelectedAssignments();
		boolean hasReached = true;
		// checks component assignments and adapts selected assignments of
		// active update rules, if necessary
		for (Component component : declarations.keySet()) {
			if (!checkComponentState(declarations.get(component), desiredState.getNumericStateValues())) {
				final List<ProbabilisticAssignment> probs = SamlUtil.getFilteredProbs(activeUpdates.get(component));
				final int assignmentIndex = probs.indexOf(selectedAssignments.get(component));
				if ((probs.size() - assignmentIndex) > 1) {
					selectedAssignments.put(component, probs.get(assignmentIndex + 1));
				}
				hasReached = false;
			}
		}
		// sets updated assignments to decision strategy
		decisionStrategy.setSelectedAssignments(selectedAssignments);
		simulator.setDecisionStrategy(decisionStrategy);
		return hasReached;
	}

	/**
	 * Checks if component declarations are assigned to desired values.
	 * 
	 * @param currentValues
	 *            current component declarations and related values
	 * @param desiredValues
	 *            desired declarations and related values
	 * @return true, if component declarations are assigned correctly, otherwise
	 *         false
	 */
	private boolean checkComponentState(Collection<Pair<Declaration, BigDecimal>> currentValues,
			Map<Declaration, BigDecimal> desiredValues) {
		for (Pair<Declaration, BigDecimal> currentValue : currentValues) {
			final BigDecimal desiredValue = desiredValues.get(currentValue.getKey());
			if (desiredValue.compareTo(currentValue.getValue()) != 1) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Collects all declarations and appropriate values keyed by related
	 * components.
	 * 
	 * @param state
	 *            current {@link SimulatorHistoryState}
	 * @return all declarations keyed by components
	 */
	private Multimap<Component, Pair<Declaration, BigDecimal>> getDeclarationsByState(SimulatorHistoryState state) {
		final Multimap<Component, Pair<Declaration, BigDecimal>> all = ArrayListMultimap.create();
		for (Entry<Declaration, BigDecimal> entry : state.getNumericStateValues().entrySet()) {
			Component component = SamlUtil.getComponent(entry.getKey());
			all.put(component, new Pair<>(entry.getKey(), entry.getValue()));
		}
		return all;
	}

	/**
	 * Returns max number of assignments of update rules used currently. It's
	 * necessary to define maximum number of simulations in
	 * {@link #identifyUsedProbabilities(Simulator, SimulatorHistoryState)}
	 * until desired state is found. until
	 * 
	 * @param updates
	 *            all active update rules
	 * @return max size of {@link ProbabilisticAssignments} used currently
	 */
	private int getMaxAssignmentSize(Collection<Update> updates) {
		int max = 0;
		for (Update update : updates) {
			List<ProbabilisticAssignment> assigns = SamlAstHelper.collectAllOfType(update,
					ProbabilisticAssignment.class);
			max = Math.max(max, SamlUtil.filterAssignments(assigns).size());
		}
		return max;
	}

	/**
	 * Collects all {@link SimulatorHistoryState} of specified
	 * {@link SimulatorHistory}.
	 * 
	 * @param history
	 *            related {@link SimulatorHistory}
	 * @return {@link List} of {@link SimulatorHistoryState} ordered by time
	 *         steps - begins with init state
	 */
	private List<SimulatorHistoryState> getAllStates(SimulatorHistory history) {
		List<SimulatorHistoryState> allStates = new ArrayList<>();
		SimulatorHistoryState currentState = history.getCurrentState();
		allStates.add(currentState);
		while ((currentState = currentState.getPreviousState()) != null) {
			allStates.add(currentState);
		}
		Collections.reverse(allStates);
		return allStates;
	}

	/**
	 * Collects all selected assignments from {@link #decisionStrategy} and puts
	 * them into {@link #validAssignments}.
	 */
	private void collectSelectedAssignments(int step) {
		decisionStrategy.getSelectedAssignments().forEach((component, prob) -> validAssignments.put(step, prob));
	}

}
