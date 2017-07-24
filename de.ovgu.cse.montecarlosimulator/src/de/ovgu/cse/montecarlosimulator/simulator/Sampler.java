package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import de.ovgu.cse.montecarlosimulator.calculation.Calculator;
import de.ovgu.cse.montecarlosimulator.calculation.Path;
import de.ovgu.cse.montecarlosimulator.calculation.exceptions.AlreadyStoppedException;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.Types;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Finally;
import de.ovgu.cse.vecs.saml.saml.Globally;
import de.ovgu.cse.vecs.saml.saml.Hazard;
import de.ovgu.cse.vecs.saml.saml.Not;
import de.ovgu.cse.vecs.saml.saml.Or;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

public class Sampler {
	final SamlSystem system;
	final int pathLength;
	final int runs;
	final BigDecimal confidenceQuality;
	final List<Spec> specs;
	final Map<ProbabilisticAssignment, Integer> probAssignToPt;
	boolean logPaths;
	Types typeSpecs;
	PathLogging logging;

	public Sampler(SamlSystem system, int runs, int pathLength, List<Spec> specs, BigDecimal confidenceQuality,
			Map<ProbabilisticAssignment, Integer> probAssignToPt, boolean logPaths) throws ValidationException {
		this.runs = runs;
		this.specs = specs;
		this.system = system;
		this.pathLength = pathLength;
		this.confidenceQuality = confidenceQuality;
		this.logPaths = false;
		this.probAssignToPt = probAssignToPt;
		this.logging = logPaths ? new PathLogging() : null;
	}

	public Sampler(SamlSystem system, int runs, int pathLength, List<Spec> specs, BigDecimal confidenceQuality,
			boolean logPaths) throws ValidationException {
		this(system, runs, pathLength, specs, confidenceQuality, getPT(system), logPaths);
	}

	private static Map<ProbabilisticAssignment, Integer> getPT(SamlSystem system) {
		ProbabilityExtractor e = new ProbabilityExtractor();
		e.initPvectors(system);
		return e.getProbAssignToIndex();
	}

	public List<SimulationResult> getResults() {
		List<SimulationResult> results = new ArrayList<>();
		for (Spec spec : specs) {
			results.add(this.getResult(spec));
		}
		return results;
	}

	private SimulationResult getResult(Spec spec) {
		if (spec.getContent() instanceof Or) {
			Or or = (Or) spec.getContent();
			spec.setContent(or.getLeft());
		}
		long millis = System.currentTimeMillis();

		typeSpecs = SamlAstHelper.collectAllOfTypes(spec, Finally.class, Globally.class);

		Calculator calc = new Calculator(confidenceQuality);
		List<Path> paths = new ArrayList<>();

		IntStream.range(0, runs).parallel().forEach(i -> {
			SamlSimulatorConnector simulator = new SamlSimulatorConnector(system);
			simulator.reset();
			Path path = new Path();
			simulatePath(i, simulator, spec, path);
			calc.addPath(path);
			if (path.isSuccess())
				paths.add(path);

			if (i % (runs / 10) == 0) {
				SamlLogger.SIMULATOR.info("Finished round about 10% more");
			}
		});

		SimulationResult result = new SimulationResult(calc.getExpectedValue(), calc.getConfidenceInterval(),
				paths.size(), calc.getVariance(), System.currentTimeMillis() - millis,
				logging != null ? logging.toString() : "");

		try {
			calc.stop();
			if (logging != null)
				logging.stop();
		} catch (AlreadyStoppedException e) {
			e.printStackTrace();
		}
		return result;
	}

	private void simulatePath(int runIndex, SamlSimulatorConnector simulator, Spec spec, Path path) {
		List<List<Double>> allProbs = new ArrayList<>();
		for (int i = 0; i < pathLength - 1; i++) {
			try {
				handleState(runIndex, simulator, spec, path, allProbs);
				if (path.isSuccess()) {
					if (logPaths) {
						logging.addAtBeggining(runIndex,
								"1;" + path.fudgeFactor().doubleValue() + ";" + path.getModifiedProb().doubleValue()
										+ ";" + path.getOriginalProb().doubleValue() + ";");

						

					}
					
					// if (path.fudgeFactor().doubleValue() > 0.10) {
//					System.out.println(path.fudgeFactor().toPlainString() + ","
//							+ path.getOriginalProb().doubleValue() + "," + path.getModifiedProb().doubleValue());
//					allProbs.forEach(probs -> System.out.println(probs));
					// }

					// System.out.println("");

					// System.out.println(ProbAssignmentCalculator.getAllStates(simulator.getHistory()));

					return;
				}
			} catch (SimulatorException e) {
				throw new RuntimeException(e);
			}
		}

		if (!path.isSuccess()) {
			if (logPaths) {
				logging.addAtBeggining(runIndex, "0;" + path.fudgeFactor().doubleValue() + ";"
						+ path.getModifiedProb().doubleValue() + ";" + path.getOriginalProb().doubleValue() + ";");
			}
			return;
		}
	}

	private void handleState(int runIndex, SamlSimulatorConnector simulator, Spec spec, Path path,
			List<List<Double>> allProbs) throws SimulatorException {
		Decision decision = simulator.simOneStep();
		SimulatorHistoryState state = simulator.getHistory().getCurrentState();
		calculateStateProb(runIndex, path, state, decision.getProbabilisticAssignments(), simulator, allProbs);
		handleSpec(simulator.system.getAst().getSpec().get(0), path, state);
	}

	private void calculateStateProb(int runIndex, Path path, SimulatorHistoryState state,
			Set<ProbabilisticAssignment> probAssigns, SamlSimulatorConnector simulator, List<List<Double>> allProbs) {
		BigDecimal probability = BigDecimal.ONE;
		BigDecimal probabilityModified = BigDecimal.ONE;

		StringBuilder ptLogStringBuilder = new StringBuilder(";(");
		List<Double> probsInState = new ArrayList<>();
		for (ProbabilisticAssignment assign : probAssigns) {

			BigDecimal assignProb = ValueParseHelper.getProbabilityValue(assign);
			probability = probability.multiply(assignProb);
			probsInState.add(assignProb.doubleValue());
			if (assign.getModifiedProbability() != null) {
				BigDecimal assignModProb = assign.getModifiedProbability();
				probabilityModified = probabilityModified.multiply(assignModProb);
				// System.out.println("assignModProb: " +
				// assignModProb.doubleValue());
				// System.out.println("probabilityModified: "
				// +probabilityModified.doubleValue() );
				// System.out.println("assignProb: " +
				// assignProb.doubleValue());
				// System.out.println("probability: " +
				// probability.doubleValue());
				// System.out.println("");
			}
			if (logPaths) {
				System.out.println("is logging");
				ProbabilityExtractor e = new ProbabilityExtractor();
				e.initPvectors(simulator.samlSimulator.getSamlSystem());
				Map<ProbabilisticAssignment, Integer> probAssignToPt = e.getProbAssignToIndex();
				ptLogStringBuilder.append(" " + probAssignToPt.get(assign));
			}
		}

		if (logPaths) {
			logging.addToPath(runIndex,
					ptLogStringBuilder + ");" + probability.doubleValue() + ";" + probabilityModified.doubleValue());
		}

		path.addOriginalProb(probability);
		path.addModifiedProb(probabilityModified);
		probsInState.add(probability.doubleValue());
		probsInState.add(probabilityModified.doubleValue());
		if (probability.doubleValue() < 0.001) {
			//System.out.println("hi");
		}
		allProbs.add(probsInState);
		// System.out.println("Path: " + path.getOriginalProb().doubleValue() +
		// " Mod: "+ path.getModifiedProb().doubleValue());
		// System.out.println("");
	}

	private void handleSpec(Spec spec, Path path, SimulatorHistoryState state) {

		typeSpecs = SamlAstHelper.collectAllOfTypes(spec, Finally.class, Globally.class, Hazard.class);
		for (Finally fnl : typeSpecs.get(Finally.class)) {
			boolean fmlVal = ValueParseHelper.getBooleanValue(fnl.getFormula());
			if (fmlVal) {
				path.success();
				// System.out.println(state.getTrace());
			}
		}

		for (Globally glb : typeSpecs.get(Globally.class)) {
			Not not = (Not) glb.getFormula();
			boolean fmlVal = ValueParseHelper.getBooleanValue(not.getExpr());

			if (fmlVal) {
				path.success();
				//System.out.println(state.getTrace());
			}
		}

		for (Hazard haz : typeSpecs.get(Hazard.class)) {
			boolean fmlVal = ValueParseHelper.getBooleanValue(haz.getContent());
			
			//System.out.println("Fudge Factor " + path.fudgeFactor().doubleValue());
			//System.out.println(state.getTrace());

			if (fmlVal && path.fudgeFactor().doubleValue() > 0.10) {
				
				path.success();
			} else if (fmlVal && path.fudgeFactor().doubleValue() <= 1.0) {
				path.success();
				// System.out.println("Fudge Factor " +
				// path.fudgeFactor().doubleValue());
				// System.out.println(state.getTrace());
			} else if (fmlVal) {
				//System.out.println("Fudge Factor " + path.fudgeFactor().doubleValue());
				//System.out.println(state.getTrace());
				path.success();
			}
		}
	}
}
