package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.res.optimizer.SimAnnAdamC;
import de.ovgu.cse.montecarlosimulator.res.optimizer.SimulatedAnealing;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.CSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.saml.*;
import org.eclipse.jdt.internal.launching.StandardVMRunner;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;

/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS {
    private SamlSystem activeSamlSystem;
    private int cnt;
    ConcurrentHashMap<String, Integer> pathsMap = new ConcurrentHashMap<>();
    HashMap<String, BigDecimal> pathsProps = new HashMap<>();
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
    public List<List<List<SimulationResult>>> mcs(String _filePath, StringBuilder debug, ISamplePathGenerator generator,
                                      final int _pathLength, final List<Integer> _noSamplesPerRun, final CILevel _ciLevel,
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
    public List<List<List<SimulationResult>>> mcs(String _filePath, StringBuilder _debug, ISamplePathGenerator _generator,
                                      final int _pathLength, final List<Integer> _noSamplesPerRun, final CILevel _ciLevel,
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

        _t.startDCCA();
        _t.endDCCA();

// generate the counter example sampling paths
        _t.startPath();
        List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);

        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new
        // BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));
        _t.endPath();
        StringBuilder mathString1 = new StringBuilder();
        StringBuilder mathString2 = new StringBuilder();
        List<BigDecimal> rp = r.getProbabilities();
        BigDecimal[] originProbs = new BigDecimal[rp.size()];
        for (int i=0; i < rp.size(); i++){
            originProbs[i] =rp.get(i);
            System.out.print(rp.get(i).doubleValue() + " ");

        }

        System.out.println();
        for(int[] path : pt){
            int idx = 0;
            mathString1.append("2*("+ path[idx] + "*(ln(" + originProbs[idx] + "))");
            mathString2.append("("+ path[idx] + "*(ln(x" + idx + "))");
            idx++;
            for (; idx < path.length; idx++){
                mathString1.append("+"+ path[idx] + "*(ln(" + originProbs[idx] + "))");
                mathString2.append("+"+path[idx] + "*(ln(x" + idx + "))");

            }
            mathString1.append(")");
            mathString2.append(")");
//            pathWeight
//            mathString1.replace(mathString1.length() - 2, mathString1.length()-1, )
            System.out.print("e^(" + mathString1.toString() + " - " + mathString2.toString() + ") = " + pathWeight.divide(BigDecimal.TEN, MathContext.DECIMAL128).setScale(32, RoundingMode.HALF_DOWN) + System.lineSeparator());
            mathString1.delete(0, mathString1.length());
            mathString2.delete(0, mathString2.length());
            ////            pathsMap.put(pathString.toString(), 0);
////            pathsProps.put(pathString.toString(), PathHelper.calcPathWeight(path, rp));
//           // System.out.println(";");
        }

        GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(originProbs, pt, relPathWeigth);

//execute the optimization
        _t.startOpti();
        List<List<List<SimulationResult>>> simulationResults = new LinkedList<>();

//        AdaMax opti = new AdaMax(new BigDecimal("0.02"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                                 new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                                 r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, _v);

        SimulatedAnealing preOpti = new SimulatedAnealing(pathWeight, new BigDecimal(Double.toString(_minSamplingProb)), rp,
                                                          r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0], gvfd);

        BigDecimal[] pNew = originProbs.clone();
//        preOpti.optimize(pNew, 500);
//
//
//        Adam opti = new Adam(new BigDecimal("0.002"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, new BigDecimal("10e-15"), _v);

//        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath, Modifier.Names.MCSCTC,"/tmp/PathSampler4271224049379999558.c", true);
        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath, Modifier.Names.MCSCTC,"/tmp/PathSampler5434739117969959434.c", true);

        SimAnnAdamC opti = new SimAnnAdamC("0.02", "0.9", "0.999",
                Double.toString(_minSamplingProb), r.getCorrelations(), pt, "10e-32", _v);
        opti.optimize(pNew, 50000);
        _t.endOpti();

// start MonteCarlo simulation
        List<BigDecimal> pp = new ArrayList<>();

        System.out.println("Final Probs: ");

        for (BigDecimal p : pNew) {
            pp.add(p);
            System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");
        }
        System.out.print("\n");
        for (int c = 1; c <= _noRuns; c++) {
            if (_v) {
                System.out.println("***Run " + c) ;
            }
            _t.startSim();
            List<List<SimulationResult>> result = new LinkedList<>();
            List<SimulationResult> result2 = new LinkedList<>();

            CSamplingAdapter path = new CSamplingAdapter(pp);
            result2.add(path.run(_pathLength, _noSamplesPerRun.get(0)));
            result.add(result2);
            //List<List<SimulationResult>> result = simulatePar(_noSamplesPerRun, _pathLength, _ciLevel, pp, stub, _noThreads);
            simulationResults.add(result);
            _t.endSim();
        }

        for (String pa : pathsMap.keySet()){
            System.out.println(pa + " - " + pathsMap.get(pa) + " : " + pathsProps.get(pa));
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
    public synchronized List<List<SimulationResult>> simulatePar(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl,
                                        List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                        int _simThreads) {

        List<List<SamplingEvaluator>> samplingEval = new LinkedList<>();
        int diffBatchSizes = _noSamplesPerRun.size();
        List<List<SimulationResult>> simResults = new LinkedList<>();

        // init all the lists of lists
        for (int i=0; i < diffBatchSizes; i++){
            samplingEval.add(new LinkedList<SamplingEvaluator>());
            samplingEval.get(i).add(new SamplingEvaluator(_sampled));
            simResults.add(new LinkedList<>());
        }

        List<Callable<SamplingResult>> tasks = new ArrayList<Callable<SamplingResult>>();
//        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
//        _sampled.toArray(tmp);
        int sampleNum = _noSamplesPerRun.get(diffBatchSizes-1);
        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        _sampled.toArray(tmp);
        for (int i = 0; i < sampleNum; i++) {
            Callable<SamplingResult> c = () -> {
//                ISampler path = new FFB(tmp);//_modelContructor.getPathSamplerClass(_sampled);
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                SamplingResult ret = path.run(_lPath);
//                if(ret.getProb().compareTo(BigDecimal.ZERO) > 0) {
//                    String ps = path.getTRPath();
////                    System.out.println(ps);
//                    if (pathsMap.containsKey(ps)) {
//                        pathsMap.put(ps, pathsMap.get(ps) + 1);
//                    }
//                }
//                if(ret.getProb().compareTo(BigDecimal.ZERO) > 0) {
//                    String ps = ((FFB) path).getPathString();
//                    if (pathsMap.containsKey(ps)) {
//                        pathsMap.put(ps, pathsMap.get(ps) + 1);
//                    }
//                }
                return ret;
            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);
        int sno = 1;
        int[] ptrSEval = new int[samplingEval.size()]; // zeros as init entries a guaranteed by Java spec
        Integer[] batchSamSize = new Integer[_noSamplesPerRun.size()];
        _noSamplesPerRun.toArray(batchSamSize);
        try {
            List<Future<SamplingResult>> results = exec.invokeAll(tasks);
            for (Future<SamplingResult> fr : results) {
                try {
                    //check if the number of elements for the smallest batch is reached. Therefore, it is important that
                    //that the smallest batch size is a factor of the others
                    if(sno % batchSamSize[0] == 0){
                        samplingEval.get(0).add(new SamplingEvaluator(_sampled));
                        simResults.get(0).add(samplingEval.get(0).get(ptrSEval[0]).getSimResult(_ciLvl));
                        ptrSEval[0]++;
                        for (int i = 1; i < diffBatchSizes-1; i++){
                            if(sno % batchSamSize[i] == 0){
                                simResults.get(i).add(samplingEval.get(i).get(ptrSEval[i]).getSimResult(_ciLvl));
                                samplingEval.get(i).add(new SamplingEvaluator(_sampled));
                                ptrSEval[i]++;
                            }
                        }
                    }
                    for(int i=0; i < diffBatchSizes; i++){
                        samplingEval.get(i).get(ptrSEval[i]).addResult(fr.get());
                    }
                    sno++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            }
            simResults.get(diffBatchSizes-1).add(samplingEval.get(diffBatchSizes-1).get(ptrSEval[diffBatchSizes-1]).getSimResult(_ciLvl));
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return simResults;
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
    BigDecimal[] setupProbs(ProbabilisticAssignmentRetriever r) {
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
        BigDecimal[] returnArray = new BigDecimal[ret.size()];
        ret.toArray(returnArray);
        return returnArray;
    }

    void writToFile(String _filePath, Appendable _out) throws IOException {
        Path outPath = Paths.get(_filePath);
        if(Files.notExists(outPath)){
            outPath = Files.createFile(outPath);
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile()));

        try {
            writer.write(_out.toString());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NullPointerException e){
            e.printStackTrace();
        }finally {
            writer.close();
        }
    }
}

