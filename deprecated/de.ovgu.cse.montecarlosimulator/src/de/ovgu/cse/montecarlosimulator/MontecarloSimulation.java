package de.ovgu.cse.montecarlosimulator;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.GeneratedProbabilityResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.ProbabilityGenerator;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.DCCALevel;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.exceptions.uml.SamlFabricationException;
import de.ovgu.cse.vecs.saml.external.analysis.DCCAAnalyzer;
import de.ovgu.cse.vecs.saml.external.hazardpath.HazardPathCalculator;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils;
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.saml.Update;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MontecarloSimulation {
	private SamlSystem samlSystem;
	private final int simulationLength;
	private final int pathLength;
	private int maxHazardPathAmount;
	private final BigDecimal confidenceQuality;
	private final boolean generatedProbRun;
	private final boolean logPaths;
	private final DCCALevel dcca;
	private final List<List<String>> hazards;
	private final List<File> counterexamples;
	private final BigDecimal[] modifiedProbabilities;
	private boolean generatePath;
	private final String configPath;
	private Map<ProbabilisticAssignment, Integer> probAssignToIndex;
	OptimizationResult result;
	ProbabilityExtractor e;

	/**
	 * 
	 * @param filePath
	 * @throws IOException
	 * @throws SamlException
	 * @throws ExecutionException
	 * @throws InterruptedException
	 * @throws IncompleteDecisionException
	 * @throws NoDecisionStrategyException
	 * @throws SimulatorHistoryToShortException
	 * @throws InvocationTargetException
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 * @throws SecurityException
	 * @throws NoSuchMethodException
	 * @throws HazardNotReachableException
	 */
	private MontecarloSimulation(String filePath, int simulationLength, int pathLength, boolean optimize,
			int maxHazardPathAmount, BigDecimal confidenceQuality, boolean adjustedRun, boolean logPaths,
			List<List<String>> hazards, BigDecimal[] modifiedProbabilities, boolean path, List<File> counterexamples,
			String configPath, DCCALevel dcca) throws Exception {
		this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile(filePath);
		this.simulationLength = simulationLength;
		this.pathLength = pathLength;
		this.generatedProbRun = adjustedRun;
		this.confidenceQuality = confidenceQuality;
		this.logPaths = logPaths;
		this.hazards = hazards;
		this.modifiedProbabilities = modifiedProbabilities;
		this.generatePath = path;
		this.counterexamples = counterexamples;
		this.configPath = configPath;
		this.maxHazardPathAmount = maxHazardPathAmount + 1;
		this.dcca = dcca;
		e = new ProbabilityExtractor();
		e.initPvectors(samlSystem);
		probAssignToIndex = e.getProbAssignToIndex();

		SamlLogger.SIMULATOR.info("###############");

		if (optimize && !isModifiedProbabilityRun(modifiedProbabilities)) {
			result = runOptimizer();
			reviseAST(result);
		} else if (isModifiedProbabilityRun(modifiedProbabilities)) {
			long millis = System.currentTimeMillis();
			samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
			e = new ProbabilityExtractor();
			e.initPvectors(samlSystem);
			probAssignToIndex = e.getProbAssignToIndex();
			result = new OptimizationResult(modifiedProbabilities, probAssignToIndex, new ArrayList<>(),
					System.currentTimeMillis() - millis);

			reviseAST(result);
		}
	}

	private boolean isCounterexampleGiven(List<File> counterexamples) {
		return !(counterexamples == null || counterexamples.isEmpty());
	}

	private boolean isModifiedProbabilityRun(BigDecimal[] modifiedProbabilities) {
		return modifiedProbabilities != null && modifiedProbabilities.length > 0;
	}

	private OptimizationResult runOptimizer() throws InterruptedException, ExecutionException, SamlException,
			NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException,
			InvocationTargetException, SimulatorHistoryToShortException, SimulatorException,
			IncompleteDecisionException, HazardNotReachableException {
		OptimizerConnector connector;
		if (hazards == null && dcca != DCCALevel.NONE) {
			//seaching for the config contianing information about corresponding tools etc.
			final String configPath = (this.configPath == null) ? "config.xml" : this.configPath;
			DCCAAnalyzer analyzer;

			if (dcca == DCCALevel.ALL) {
				analyzer = new AllCriticalSubsetsDCCAAnalyzer(this.samlSystem,
						new NuXMVAdaptor(ConfigPathHelper.getNuxmvPath(configPath), null));
			} else {
				analyzer = new DCCAAnalyzer(this.samlSystem,
						new NuXMVAdaptor(ConfigPathHelper.getNuxmvPath(configPath), null));
			}

			analyzer.performDCCA();
			List<NuSMVCounterExample> results = analyzer.getDCCANuSMVResults().getResults().stream()
					.map(result -> (NuSMVCounterExample) result).collect(Collectors.toList());
			samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
			connector = OptimizerConnector.create(samlSystem).withCounterexamples(results);
		} else if (hazards == null) {
			samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
			final String configPath = (this.configPath == null) ? "config.xml" : this.configPath;
			HazardPathCalculator calculator = HazardPathCalculator
					.create(samlSystem, ConfigPathHelper.getNuxmvPath(configPath)).withPathLength(pathLength)
					.withMaximumHazards(maxHazardPathAmount);
			//get the counter example
			List<NuSMVCounterExample> counterExamples;
			if (isCounterexampleGiven(counterexamples)) {
				counterExamples = calculator.getHazardPaths(counterexamples);
			} else {
				counterExamples = calculator.getHazardPaths();
			}
			//initialisert das System und
			connector = OptimizerConnector.create(samlSystem).withCounterexamples(counterExamples);
		} else {
			samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
			maxHazardPathAmount = hazards.size();
			connector = OptimizerConnector.create(samlSystem).withUnparsedPT(hazards);
		}


		OptimizationResult result = connector.startOptimizer();
		e = new ProbabilityExtractor();
		e.initPvectors(samlSystem);
		SamlLogger.SIMULATOR.info("####### p ########");
		String test = "";
		for (int i = 0; i < e.p().length; ++i) {
			test += e.p()[i] + ";";
		}

		SamlLogger.SIMULATOR.info(test);

		SamlLogger.SIMULATOR.info("####### probassign to index ########");
		SamlTranslator translator = new SamlTranslator(samlSystem);
		Map<Integer, ProbabilisticAssignment> assigns = new TreeMap<>();
		for (Entry<ProbabilisticAssignment, Integer> entry : e.getProbAssignToIndex().entrySet()) {
			assigns.put(entry.getValue(), entry.getKey());
		}

		for (Entry<Integer, ProbabilisticAssignment> key : assigns.entrySet()) {
			StringBuilder outAssignemtn = new StringBuilder();
			try {
				translator.translate(key.getValue(), outAssignemtn);
			} catch (SamlTransformationException e1) {
				throw new RuntimeException(e1);
			}
			Update updateForAssignment = SamlAstHelper.getParentOfType(key.getValue(), Update.class);
			StringBuilder outUpdate = new StringBuilder();
			try {
				translator.translate(updateForAssignment.getCondition(), outUpdate);
			} catch (SamlTransformationException e1) {
				throw new RuntimeException(e1);
			}
			System.out.println(key.getKey() + " " + outUpdate + "   " + outAssignemtn);
		}
		return result;
	}

	public ExperimentResults run() throws ValidationException, SamlFabricationException {
		if (generatedProbRun) {
			return ExperimentResults.create(generateRun(), result.getTime());
		} else {
			Sampler sampler = makeSampler();
			return ExperimentResults.create(sampler.getResults(), result != null ? result.getTime() : 0);
		}
	}

	public OptimizationResult getOptimizationResult() {
		return this.result;
	}

	private List<SimulationResult> generateRun() throws SamlFabricationException, ValidationException {
		ProbabilityExtractor ex = new ProbabilityExtractor();
		ex.initPvectors(samlSystem);
		ProbabilityGenerator gen = new ProbabilityGenerator(ex.pv(), null, new BigDecimal("0.1"), null);
		GeneratedProbabilityResult result = gen.calculateResult();
		List<SimulationResult> results = new ArrayList<>();

		int i = 0;
		for (BigDecimal[] probs : result.getProbabilities()) {
			reviseAST(ex.getProbAssignToIndex(), probs);
			Sampler sampler = makeSampler();
			List<SimulationResult> simRes = sampler.getResults();
			for (SimulationResult simr : simRes) {
				i++;
				SamlLogger.SIMULATOR.info(simr + System.lineSeparator() + "result nr: " + i);
			}
			results.addAll(simRes);
		}

		return results;
	}

	private Sampler makeSampler() throws ValidationException {
		List<Spec> specs = SamlAstHelper.collectAllOfType(samlSystem.getAst(), Spec.class);
		return new Sampler(samlSystem, simulationLength, pathLength, specs, confidenceQuality, this.probAssignToIndex,
				logPaths);
	}

	/**
	 * use setProbability function to revise old ast to ast with new
	 * probabilities
	 * 
	 * @param result
	 * @throws SamlFabricationException
	 */
	public static void reviseAST(OptimizationResult result) throws SamlFabricationException {
		reviseAST(result.getProbassigns(), result.getOptimizedProbabilities());
	}

	/**
	 * use setProbability function to revise old ast to ast with new
	 * probabilities
	 * 
	 * @param result
	 * @throws SamlFabricationException
	 */
	private static void reviseAST(Map<ProbabilisticAssignment, Integer> probassigns, BigDecimal[] probs)
			throws SamlFabricationException {
		for (Map.Entry<ProbabilisticAssignment, Integer> entry : probassigns.entrySet()) {
			Integer i = entry.getValue();
			ProbabilisticAssignment probassign = entry.getKey();
			BigDecimal prob = probs[i];
			probassign.setModifiedProbability(prob);
		}
	}

	public static final class Builder {
		boolean path = false;
		boolean generatedProbRun = false;
		boolean pathLogging = false;
		final String filePath;
		String configPath;
		int simulationLength = 10_000;
		int pathLength = 50;
		boolean optimize = true;
		int maxHazardPathSize = 30;
		BigDecimal confidence = new BigDecimal("0.975");
		List<List<String>> hazards;
		BigDecimal[] modifiedProbabilities;
		private List<File> counterexamples;
		private DCCALevel dcca = DCCALevel.NONE;

		public Builder(String filePath) {
			this.filePath = filePath;
		}

		/**
		 * Sets total number of simulation runs. Default value is set to 10.000.
		 * 
		 * @param simulationLength
		 */
		public Builder setSimulationLength(int simulationLength) {
			this.simulationLength = simulationLength;
			return this;
		}

		/**
		 * Sets maximum length of hazard path. Default value is set to 20.
		 * 
		 * @param pathLength
		 *            related path length
		 */
		public Builder setPathLength(int pathLength) {
			this.pathLength = pathLength;
			return this;
		}

		public Builder setOptimize(boolean optimize) {
			this.optimize = optimize;
			return this;
		}

		public Builder setGeneratedProbRun(boolean enableGen) {
			this.generatedProbRun = enableGen;
			return this;
		}

		/**
		 * Sets maximum number of hazard paths. Default value is set to 10.
		 * 
		 * @param maxHazardPathAmount
		 *            related size
		 */
		public Builder setMaxHazardPathAmount(int maxHazardPathAmount) {
			this.maxHazardPathSize = maxHazardPathAmount;
			return this;
		}

		public Builder setConfidenceQuality(BigDecimal confidence) {
			this.confidence = confidence;
			return this;
		}

		public Builder setPathLogging(boolean paths) {
			this.pathLogging = paths;
			return this;
		}

		public Builder setHazardPaths(List<List<String>> hazards) {
			this.hazards = hazards;
			return this;
		}

		public Builder setIntegerHazardPaths(List<List<Integer>> hazards) {
			this.hazards = hazards.stream().map(h -> h.stream().map(s -> s.toString()).collect(Collectors.toList()))
					.collect(Collectors.toList());
			return this;
		}

		public Builder setHazardFile(File hazards) {
			this.hazards = SamlFileImportHelper.collectHazards(hazards);
			return this;
		}

		public Builder setModifiedProbabilities(BigDecimal[] modifiedProbabilities) {
			this.modifiedProbabilities = modifiedProbabilities;
			return this;
		}

		public Builder setGeneratePath(boolean path) {
			this.path = path;
			return this;
		}

		public Builder setCounterexamples(List<File> paths) {
			this.counterexamples = paths;
			return this;
		}

		public Builder setDCCALevel(DCCALevel level) {
			this.dcca = level;
			return this;
		}

		/**
		 * @param path
		 *            path to config.xml
		 * @return
		 */
		public Builder setConfigPath(String path) {
			this.configPath = path;
			return this;
		}

		/**
		 * Builds new {@link MontecarloSimulation} by pre-specified properties.
		 * 
		 * @return {@link MontecarloSimulation}
		 * @throws Exception
		 * @throws NoDecisionStrategyException
		 */
		public MontecarloSimulation build() throws Exception {
			return new MontecarloSimulation(filePath, simulationLength, pathLength, optimize, maxHazardPathSize,
					confidence, generatedProbRun, pathLogging, hazards, modifiedProbabilities, path, counterexamples,
					configPath, dcca);
		}

	}
}
