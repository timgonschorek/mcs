package de.ovgu.cse.montecarlosimulator;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MontecarloSimulation {
	private SamlSystem samlSystem;
	private final int simulationLength;
	private final int pathLength;
	private final int maxHazardPathAmount;
	private final double confidenceQuality;
	private final boolean generatedProbRun;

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
	 */
	private MontecarloSimulation(String filePath, int simulationLength, int pathLength, boolean optimize,
			int maxHazardPathAmount, double confidenceQuality, boolean adjustedRun)
			throws IOException, InterruptedException, ExecutionException, SamlException, NoSuchMethodException,
			SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
			SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
		this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile(filePath);
		this.simulationLength = simulationLength;
		this.pathLength = pathLength;
		this.maxHazardPathAmount = maxHazardPathAmount;
		this.generatedProbRun = adjustedRun;
		this.confidenceQuality = confidenceQuality;

		if (optimize && !generatedProbRun) {
			OptimizationResult result = runOptimizer();
			reviseAST(result);
		}
	}

	private OptimizationResult runOptimizer()
			throws InterruptedException, ExecutionException, SamlException, NoSuchMethodException, SecurityException,
			IllegalAccessException, IllegalArgumentException, InvocationTargetException,
			SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, simulationLength, maxHazardPathAmount);
		List<NuSMVCounterExample> counterExample = calculator.getHazardPath();

		OptimizerConnector connector = new OptimizerConnector(counterExample, samlSystem);
		OptimizationResult result = connector.startOptimizer(1);
		return result;
	}

	public List<SimulationResult> run() throws ValidationException {
		List<Spec> specs = SamlAstHelper.collectAllOfType(samlSystem.getAst(), Spec.class);
		Sampler sampler = new Sampler(samlSystem, simulationLength, pathLength, specs, confidenceQuality);
		return sampler.getResults();
	}

	/**
	 * use setProbability function to revise old ast to ast with new
	 * probabilities
	 * 
	 * @param result
	 * @throws SamlFabricationException
	 */
	private void reviseAST(OptimizationResult result) throws SamlFabricationException {
		for (Map.Entry<ProbabilisticAssignment, Integer> entry : result.getProbassigns().entrySet()) {
			Integer i = entry.getValue();
			ProbabilisticAssignment probassign = entry.getKey();
			Double prob = result.getOptimizedProbabilities()[i];
			probassign.setModifiedProbability(BigDecimal.valueOf(prob));
		}
	}

	public static final class Builder {
		boolean generatedProbRun = false;
		final String filePath;
		int simulationLength = 10_000;
		int pathLength = 20;
		boolean optimize = true;
		int maxHazardPathSize = 10;
		double confidence = 0.975;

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

		public Builder setGeneratedProbRun() {
			this.optimize = false;
			this.generatedProbRun = true;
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

		public Builder setConfidenceQuality(double confidence) {
			this.confidence = confidence;
			return this;
		}

		/**
		 * Builds new {@link MontecarloSimulation} by pre-specified properties.
		 * 
		 * @return {@link MontecarloSimulation}
		 * @throws IncompleteDecisionException
		 * @throws NoDecisionStrategyException
		 * @throws SimulatorHistoryToShortException
		 * @throws SamlException
		 * @throws ExecutionException
		 * @throws InterruptedException
		 * @throws IOException
		 * @throws InvocationTargetException
		 * @throws IllegalArgumentException
		 * @throws IllegalAccessException
		 * @throws SecurityException
		 * @throws NoSuchMethodException
		 */
		public MontecarloSimulation build()
				throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException,
				InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException,
				SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
			return new MontecarloSimulation(filePath, simulationLength, pathLength, optimize, maxHazardPathSize,
					confidence, generatedProbRun);
		}
	}
}
