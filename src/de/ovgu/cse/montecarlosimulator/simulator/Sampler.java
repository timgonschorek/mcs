package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.eclipse.emf.ecore.EObject;

import de.ovgu.cse.montecarlosimulator.calculation.Calculator;
import de.ovgu.cse.montecarlosimulator.calculation.Path;
import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.Finally;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment;
import de.ovgu.cse.vecs.saml.saml.Or;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.VariableQualifier;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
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
		/*SamlTranslator trans = new SamlTranslator(null);
		StringBuffer out = new StringBuffer(""); try {
		trans.translate(this.system, out); } catch
		(SamlTransformationException e) { e.printStackTrace(); }
		System.out.println(out);
		*/
		if (spec.getContent() instanceof Or) {
			Or or = (Or) spec.getContent();
			spec.setContent(or.getLeft());
		}

		Calculator calc = new Calculator(confidenceQuality);
		List<Path> paths = new ArrayList<>();
		for (int i = 0; i < runs; i++) {
			simulator.reset();
			// SamlLogger.SIMULATOR.info("RUN: " + i);
			List<VariableQualifier> decls = SamlAstHelper.collectAllOfType(spec, VariableQualifier.class);
			Declaration decl = (Declaration) decls.get(0).getElement().getRef();
			System.out.println(decl);
			Path path = new Path();
			simulatePath(spec, path);
			logPathResult(calc, path);
			if (path.isSuccess())
				paths.add(path);
			if (i % 1000 == 0) {
				SamlLogger.SIMULATOR.info("Finished " + i + " runs");
			}
		}
		SimulationResult result = new SimulationResult(calc.getExpectedValue(), calc.getConfidenceInterval(),
				paths.size());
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

	private void simulatePath(Spec spec, Path path) {
		for (int i = 0; i < pathLength; i++) {
			try {
				handleState(spec, path);
				if (path.isSuccess()) {
					return;
				}
			} catch (NoDecisionStrategyException | IncompleteDecisionException e) {
				e.printStackTrace();
			}
		}
	}

	private void handleState(Spec spec, Path path) throws NoDecisionStrategyException, IncompleteDecisionException {
		Decision decision = simulator.simOneStep();
		SimulatorHistoryState state = simulator.getHistory().getCurrentState();
		calculateStateProb(path, state);
		handleSpec(spec, path, state);
	}

	private void calculateStateProb(Path path, SimulatorHistoryState state) {
		BigDecimal probability = new BigDecimal ("1.0");
		BigDecimal probabilityModified = new BigDecimal ("1.0");
		for (Entry<Declaration, BigDecimal> decl : state.getNumericStateValues().entrySet()) {
			ProbabilisticAssignment assign = this.getProbAssign(decl.getKey(), decl.getValue());
			BigDecimal assignProb = ValueParseHelper.getNumericValue(assign.getProbability());
			probability = probability.multiply(assignProb);
			if (assign.getModifiedProbability() != null)
				probabilityModified = probabilityModified.multiply(assign.getModifiedProbability());
			
			SamlLogger.SIMULATOR.info("State: " + decl.getKey().getName() + " val: " + decl.getValue() 
					+ " prob " + assignProb);
		}
		
		path.addOriginalProb(probability);
		path.addModifiedProb(probabilityModified);
	}

	private void handleSpec(Spec spec, Path path, SimulatorHistoryState state) {
		List<Finally> finallies = SamlAstHelper.collectAllOfType(spec, Finally.class);

		for (Finally fnl : finallies) {
			if (ValueParseHelper.getBooleanValue(fnl.getFormula())) {
				path.success();
				System.out.println("Scuess");
			} else {
				List<VariableQualifier> decls = SamlAstHelper.collectAllOfType(spec, VariableQualifier.class);
				Declaration decl = (Declaration) decls.get(0).getElement().getRef();
				System.out.println(decl);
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
}
