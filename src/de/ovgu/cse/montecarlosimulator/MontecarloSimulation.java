package de.ovgu.cse.montecarlosimulator;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.GeneratedProbabilityResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.ProbabilityGenerator;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.exceptions.uml.SamlFabricationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.hazardpath.HazardPathCalculator;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Spec;

/**
 * 
 * @author Ben Rabeler
 *
 */
public class MontecarloSimulation {
    private SamlSystem                samlSystem;
    private final int                 simulationLength;
    private final int                 pathLength;
    private final int                 maxHazardPathAmount;
    private final double              confidenceQuality;
    private final boolean             generatedProbRun;
    private final boolean             logPaths;
    private final List<List<Integer>> hazards;
    private final List<File>          counterexamples;
    private final Double[]            modifiedProbabilities;
    private boolean                   generatePath;
    OptimizationResult                result;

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
            int maxHazardPathAmount, double confidenceQuality, boolean adjustedRun, boolean logPaths,
            List<List<Integer>> hazards, Double[] modifiedProbabilities, boolean path, List<File> counterexamples)
            throws IOException, InterruptedException, ExecutionException, SamlException, NoSuchMethodException,
            SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException,
            SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException,
            HazardNotReachableException {
        this.samlSystem = SamlFileImportHelper.getSamlSystemFromFile(filePath);
        this.simulationLength = simulationLength;
        this.pathLength = pathLength;
        this.maxHazardPathAmount = maxHazardPathAmount;
        this.generatedProbRun = adjustedRun;
        this.confidenceQuality = confidenceQuality;
        this.logPaths = logPaths;
        this.hazards = hazards;
        this.modifiedProbabilities = modifiedProbabilities;
        this.generatePath = path;
        this.counterexamples = counterexamples;

        samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);

        if (optimize && !isModifiedProbabilityRun(modifiedProbabilities)) {
            result = runOptimizer();
            reviseAST(result);
        } else if (isModifiedProbabilityRun(modifiedProbabilities)) {
            ProbabilityExtractor e = new ProbabilityExtractor();
            e.initPvectors(samlSystem);
            HashMap<ProbabilisticAssignment, Integer> probAssignToIndex = e.getProbAssignToIndex();
            result = new OptimizationResult(modifiedProbabilities, probAssignToIndex, new ArrayList<>());
            reviseAST(result);
        }
    }

    private boolean isCounterexampleGiven(List<File> counterexamples) {
        return !counterexamples.isEmpty();
    }

    private boolean isModifiedProbabilityRun(Double[] modifiedProbabilities) {
        return modifiedProbabilities != null && modifiedProbabilities.length > 0;
    }

    private OptimizationResult runOptimizer() throws InterruptedException, ExecutionException, SamlException,
            NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException,
            InvocationTargetException, SimulatorHistoryToShortException, NoDecisionStrategyException,
            IncompleteDecisionException, HazardNotReachableException {
        OptimizerConnector connector;
        if (hazards == null) {
            HazardPathCalculator calculator = HazardPathCalculator
                    .create(samlSystem, ConfigPathHelper.getNuxmvPath("config.xml"))
                    .withPathLength(pathLength)
                    .withMaximumHazards(maxHazardPathAmount);
            List<NuSMVCounterExample> counterExamples;
            if (isCounterexampleGiven(counterexamples)) {
                counterExamples = calculator.getHazardPaths(counterexamples);
            } else {
                counterExamples = calculator.getHazardPaths();
            }
            connector = new OptimizerConnector(counterExamples, samlSystem);
        } else {
            connector = new OptimizerConnector(samlSystem, hazards);
        }
        OptimizationResult result = connector.startOptimizer();
        return result;
    }

    public List<SimulationResult> run() throws ValidationException, SamlFabricationException {
        if (generatedProbRun) {
            return generateRun();
        } else {
            Sampler sampler = makeSampler();
            return sampler.getResults();
        }
    }

    public OptimizationResult getOptimizationResult() {
        return this.result;
    }

    private List<SimulationResult> generateRun() throws SamlFabricationException, ValidationException {
        ProbabilityExtractor ex = new ProbabilityExtractor();
        ex.initPvectors(samlSystem);
        ProbabilityGenerator gen = new ProbabilityGenerator(ex.pv(), null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();
        List<SimulationResult> results = new ArrayList<>();

        int i = 0;
        for (Double[] probs : result.getProbabilities()) {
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
        return new Sampler(samlSystem, simulationLength, pathLength, specs, confidenceQuality, logPaths);
    }

    /**
     * use setProbability function to revise old ast to ast with new
     * probabilities
     * 
     * @param result
     * @throws SamlFabricationException
     */
    private void reviseAST(OptimizationResult result) throws SamlFabricationException {
        reviseAST(result.getProbassigns(), result.getOptimizedProbabilities());
    }

    /**
     * use setProbability function to revise old ast to ast with new
     * probabilities
     * 
     * @param result
     * @throws SamlFabricationException
     */
    private void reviseAST(Map<ProbabilisticAssignment, Integer> probassigns, Double[] probs)
            throws SamlFabricationException {
        for (Map.Entry<ProbabilisticAssignment, Integer> entry : probassigns.entrySet()) {
            Integer i = entry.getValue();
            ProbabilisticAssignment probassign = entry.getKey();
            Double prob = probs[i];
            probassign.setModifiedProbability(BigDecimal.valueOf(prob));
        }
    }

    public static final class Builder {
        boolean             path              = false;
        boolean             generatedProbRun  = false;
        boolean             pathLogging       = false;
        final String        filePath;
        int                 simulationLength  = 10_000;
        int                 pathLength        = 50;
        boolean             optimize          = true;
        int                 maxHazardPathSize = 10;
        double              confidence        = 0.975;
        List<List<Integer>> hazards;
        Double[]            modifiedProbabilities;
        private List<File>  counterexamples;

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

        public Builder setConfidenceQuality(double confidence) {
            this.confidence = confidence;
            return this;
        }

        public Builder setPathLogging(boolean paths) {
            this.pathLogging = paths;
            return this;
        }

        public Builder setHazardPaths(List<List<Integer>> hazards) {
            this.hazards = hazards;
            return this;
        }

        public Builder setModifiedProbabilities(Double[] modifiedProbabilities) {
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
         * @throws HazardNotReachableException
         */
        public MontecarloSimulation build() throws NoSuchMethodException, SecurityException, IllegalAccessException,
                IllegalArgumentException, InvocationTargetException, IOException, InterruptedException,
                ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException,
                IncompleteDecisionException, HazardNotReachableException {
            return new MontecarloSimulation(filePath, simulationLength, pathLength, optimize, maxHazardPathSize,
                    confidence, generatedProbRun, pathLogging, hazards, modifiedProbabilities, path, counterexamples);
        }

    }
}
