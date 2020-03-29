package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.AdaMax;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinitionDouble;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.saml.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.*;

/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS {
    private SamlSystem activeSamlSystem;
    private int cnt;

    public MCS() {
    }

    /**
     * \brief Main sampling method coordinating all relevant steps of the monte carlo simulation.
     * <p>
     * This is the main sampling method of the MonteCarlo Rare Event Simulator. From this method, all important calls
     * are coordinated. This includes:
     *  - load of the {@code SamlSystem} from the passed file path
     *  - generation of the representative paths for the optimization
     *  - the optimization itself
     *  - the simulation of with the given set of the sampled probabilities
     *
     * TODO: kurz erklären, wie hier die Zusammenhänge sind, wann was ausgeführt wir etc.
     *
     * @param _filePath        path to the saml model
     * @param debug            return of the debug output
     * @param generator        generator method implementing the {@ref ISamplePathGenerator} interface
     * @param _pathLength      max length of each simulation run path, i.e., the number of steps simulated
     * @param _noSamplesPerRun number of samples generated per mcs simulation run
     * @param _ciLevel         ci significance level to be used the for the confidence interval computation
     * @param _noRuns          number of mcs simulation runs with _noSamplesPerRun per run
     * @param _minSamplingProb minimal probability that can be set for the optimization
     * @param _t               time used to stop the time for each particular set of the simulation
     */
    public List<SimulationResult> mcs(String _filePath, StringBuilder debug, ISamplePathGenerator generator,
                                      final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel,
                                      final int _noRuns, final double _minSamplingProb, final Timer _t) throws IOException,
            SamlException {
        return mcs(_filePath, debug, generator, _pathLength, _noSamplesPerRun, _ciLevel, _noRuns, _minSamplingProb, _t, 1, false);
    }

    /**
     * \brief Main sampling method coordinating all relevant steps of the monte carlo simulation.
     * <p>
     * This is the main sampling method of the MonteCarlo Rare Event Simulator. From this method, all important calls
     * are coordinated. This includes:
     *  - load of the {@code SamlSystem} from the passed file path
     *  - generation of the representative paths for the optimization
     *  - the optimization itself
     *  - the simulation of with the given set of sampled probabilities
     *
     * @param _filePath        path to the saml model
     * @param _debug            return of the debug output
     * @param _generator        generator method implementing the {@ref ISamplePathGenerator} interface
     * @param _pathLength      max length of each simulation run path, i.e., the number of steps simulated
     * @param _noSamplesPerRun number of samples generated per mcs simulation run
     * @param _ciLevel         ci significance level to be used the for the confidence interval computation
     * @param _noRuns          number of mcs simulation runs with _noSamplesPerRun per run
     * @param _minSamplingProb minimal probability that can be set for the optimization
     * @param _t               time used to stop the time for each particular set of the simulation
     * @param _noThreads       number of thread uesed for the simulation
     */
    public List<SimulationResult> mcs(String _filePath, StringBuilder _debug, ISamplePathGenerator _generator,
                                      final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel,
                                      final int _noRuns, final double _minSamplingProb, final Timer _t, int _noThreads, boolean _v)
            throws IOException, SamlException {

        _t.startMCS();

// translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        if (!checkForRightSpec(activeSamlSystem)) {
            throw new SamlValidationException("Wrong specification provided!");
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();

        int arraySize = r.getNumProbabilisticAss();
        List<Integer> correlations = r.getCorrelations();
        ProbabilisticAssignment[] probID = r.getProbID();
        ArrayList<BigDecimal> pNew = new ArrayList<>();
        pNew = setupProbs(r);

        _t.startDCCA();
        _t.endDCCA();
// generate the counter example sampling paths
        _t.startPath();
        List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, probID, _debug, true);

        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);
        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new
        // BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));
        _t.endPath();
        GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(r.getProbabilities(), pt);

//execute the optimization
        _t.startOpti();
        BigDecimal test = new BigDecimal("0.01");
        AdaMax opti = new AdaMax(new BigDecimal("0.002"), new BigDecimal("0.9"), new BigDecimal("0.999"),
                                  pathWeight, new BigDecimal(Double.toString(_minSamplingProb)), r.getProbabilities(),
                                  r.getCorrelations(), pt, relPathWeigth, new BigDecimal("10e-64"), gvfd, _v);
        BigDecimal[] pnew2 = new BigDecimal[pNew.size()];
        pNew.toArray(pnew2);
        opti.optimize(pnew2, 50000);
        _t.endOpti();
// start MonteCarlo simulation
        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
        List<SimulationResult> simulationResults = new LinkedList<>();
        for (int c = 1; c <= _noRuns; c++) {
            _t.startSim();
            SimulationResult result = simulatePar(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub, _noThreads);
            result.setTrainingPathProb(pathWeight);
            simulationResults.add(result);
            _t.endSim();
        }
        _t.endMCS();
        return simulationResults;
    }


    /**
     * \executes a parallel simulation
     *
     * This method is responsible for generating the simulation result. From the {@link ModelTranslatorStub} new
     * instances of the {@code ISampler} object from the {@code ModelTranslatorStub} are generated and the simulation
     * executed. For the simulation, {@code _simThreads} threads are generated for the simulation in parallel.
     *
     * @param _noSamplesPerRun
     * @param _lPath
     * @param _ciLvl
     * @param _sampled
     * @param _modelContructor
     * @param _simThreads
     * @return
     */
    public synchronized SimulationResult simulatePar(final int _noSamplesPerRun, final int _lPath, CILevel _ciLvl,
                                        List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                        int _simThreads) {

        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        //System.out.println("sample no: ");

        List<Callable<SamplingResult>> tasks = new ArrayList<Callable<SamplingResult>>();
        for (int i = 0; i < _noSamplesPerRun; i++) {
            Callable<SamplingResult> c = () -> {
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                SamplingResult ret = path.run(_lPath);
                return ret;

            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);
        int sno = 1;
        try {
            List<Future<SamplingResult>> results = exec.invokeAll(tasks);
            for (Future<SamplingResult> fr : results) {
                try {
                    //System.out.print(sno++ + "\r");
                    samplingEval.addResult(fr.get());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return samplingEval.getSimResult(_ciLvl);
    }


    /**
     * \brief Checks whether the specification is a bounded finally
     *
     * This method validates whether the first specification of the model is Bounded Finally Specification.
     *
     * @param _system   {@code SamlSystem} to be analyzed
     * @return  true if the specification is a Bounded Finally
     */
    boolean checkForRightSpec(SamlSystem _system) {
        List<Spec> specs = _system.getAst().getSpec();
        if (specs.size() > 1) {
            System.err.println("Saml model contains too many specifications!");
            return false;
        }
        if (!(specs.get(0).getContent() instanceof BoundedFinally)) {
            System.err.println("Specification of wrong type. Only bounded finally is supported!");
            return false;
        }
        return true;
    }


    /**
     * \brief generate equal distributed probability array
     *
     * This method generates an array of equally distributed probabilities. The set of probabilities belong to the same
     * probabilistic transition are derived from the correlations array from the probabilistic retriever {@ref r}.
     *
     * @param r {@code ProbabilisticAssignmentRetriever} containing the information derived from the system model
     * @return  array with equally distributed probabilities
     */
    ArrayList<BigDecimal> setupProbs(ProbabilisticAssignmentRetriever r) {
        ArrayList<BigDecimal> ret = new ArrayList<>();
        int ptr = 0, lastDistNo = r.getCorrelations().get(0), lastProIdx = 0;
        for (int i = 1; i <= r.getCorrelations().size(); i++) {
            if (i != r.getCorrelations().size() && r.getCorrelations().get(i) == lastDistNo) {
                lastDistNo = r.getCorrelations().get(i);
                continue;
            } else {
                double even = (double) 1 / (i - lastProIdx);
                for (; lastProIdx < i; lastProIdx++) {
                    ret.add(new BigDecimal(even));
                }
                if (i < r.getCorrelations().size()) {
                    lastDistNo = r.getCorrelations().get(i);
                }
            }
        }
        return ret;
    }
}

