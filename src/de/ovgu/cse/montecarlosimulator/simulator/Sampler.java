package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import de.ovgu.cse.montecarlosimulator.calculation.Calculator;
import de.ovgu.cse.montecarlosimulator.calculation.Path;
import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
import de.ovgu.cse.vecs.saml.saml.Comparison;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment;
import de.ovgu.cse.vecs.saml.saml.NumberLiteral;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.VariableQualifier;
import de.ovgu.cse.vecs.saml.saml.impl.VariableQualifierImpl;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class Sampler {
	final StateMachine system;
	final SamlSimulatorConnector simulator;
	final int pathLength;
	final int runs;
	final double confidenceQuality;
	final List<Spec> specs;

	public Sampler(SamlSystem system, int runs, int pathLength, List<Spec> specs, double confidenceQuality)
			throws ValidationException {
		simulator = new SamlSimulatorConnector(system);
		this.runs = runs;
		this.specs = specs;
		this.system = system.getAst();
		this.pathLength = pathLength;
		this.confidenceQuality = confidenceQuality;
	}

	public List<SimulationResult> getResults() {
		List<SimulationResult> results = new ArrayList<>();
		for (Spec spec : specs) {
			results.add(this.getResult(spec));
		}
		return results;
	}

	private SimulationResult getResult(Spec spec) {
		Calculator calc = new Calculator(confidenceQuality);
		List<Path> paths = new ArrayList<>();
		for (int i = 0; i < runs; i++) {
			simulator.reset();
			// SamlLogger.SIMULATOR.info("RUN: " + i);
			Path path = new Path();
			List<Comparison> comparisons = SamlAstHelper.collectAllOfType(spec.getContent(), Comparison.class);
			simulatePath(comparisons, path);
			logPathResult(calc, path);
			if (path.isSuccess())
				paths.add(path);
			if (i % 1000 == 0) {
				SamlLogger.SIMULATOR.info("Finished " + i + " runs");
			}
		}
		SimulationResult result = new SimulationResult(calc.getExpectedValue(), calc.getConfidenceInterval(), paths.size());
		try {
			calc.stop();
		} catch (AlreadyStoppedException e) {
			e.printStackTrace();
		}
		return result;
	}

	private void logPathResult(Calculator calc, Path path) {
		calc.addPath(path);
		if (path.isSuccess()) {
			// SamlLogger.SIMULATOR.info(" Path found: " +
			// path.getOriginalProb());
		} else {
			// SamlLogger.SIMULATOR.info(" Path not found: " +
			// path.getOriginalProb());
		}
	}

	private void simulatePath(List<Comparison> comparisons, Path path) {
		for (int i = 0; i < pathLength; i++) {
			SimulatorHistoryState state;
			try {
				state = simulator.getNextState();
				handleComparisons(comparisons, path, state);
			} catch (NoDecisionStrategyException | IncompleteDecisionException e) {
				e.printStackTrace();
			}
		}
	}

	private void handleComparisons(List<Comparison> comparisons, Path path, SimulatorHistoryState state) {
		//SamlTranslator trans = new SamlTranslator(null);
		/*StringBuffer out = new StringBuffer("");
		try {
			trans.translate(this.system, out);
		} catch (SamlTransformationException e) {
			e.printStackTrace();
		}*/
		for (Comparison comp : comparisons) {
			Declaration decl = getDecleration(comp);
			BigDecimal decimal = getDecimal(comp);
			BigDecimal stateValue = state.getNumericValue(decl);
			ProbabilisticAssignment assign = this.getProbAssign(decl, stateValue);
			BigDecimal prob = ValueParseHelper.getNumericValue(assign.getProbability());

			 SamlLogger.SIMULATOR.info("State: " + decl.getName() + " val: " +
					 stateValue + " prob " + prob);

			path.addOriginalProb(prob);
			path.addModifiedProb(assign.getModifiedProbability());

			if (decimal.equals(stateValue)) {
				path.success();
				break;
			}
		}
	}

	private ProbabilisticAssignment getProbAssign(Declaration decl, BigDecimal stateValue) {
		ProbabilisticAssignment assign = null;
		List<NextStateAssignment> nextStates = SamlAstHelper.collectAllOfType(system.getContent(),
				NextStateAssignment.class);

		for (NextStateAssignment nextState : nextStates) {
			if (nextState.getValue() != null 
					&& ValueParseHelper.getNumericValue(nextState.getValue()).equals(stateValue)
					&& nextState.getNewState().getRef() == decl) {
				try {
					assign = findProbAssign(nextState.eContainer().eContainer());
				} catch (SamlException e) {
					e.printStackTrace();
				}
			}
		}
		return assign;
	}

	private ProbabilisticAssignment findProbAssign(EObject eContainer) throws SamlException {
		if (eContainer instanceof ProbabilisticAssignment) {
			ProbabilisticAssignment probassign = (ProbabilisticAssignment) eContainer;
			if (probassign.getProbability() != null) {
				return probassign;
			}
		} else if (eContainer.eContainer() == null) {
			throw new SamlException();
		}
		return findProbAssign(eContainer.eContainer());
	}

	private Declaration getDecleration(Comparison comp) {
		if (comp.getLeft() instanceof VariableQualifier) {
			return (Declaration) ((VariableQualifier) comp.getLeft()).getElement().getRef();
		} else if (comp.getRight() instanceof VariableQualifier) {
			return (Declaration) ((VariableQualifier) comp.getRight()).getElement().getRef();
		}
		return null;
	}

	private BigDecimal getDecimal(Comparison comp) {
		if (comp.getLeft() instanceof VariableQualifier) {
			return ((NumberLiteral) comp.getRight()).getNumericValue();
		} else if (comp.getRight() instanceof VariableQualifier) {
			return ((NumberLiteral) comp.getLeft()).getNumericValue();
		}
		return null;
	}
}
