package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.*;
import de.ovgu.cse.montecarlosimulator.scheduler.SeedScheduler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.saml.*;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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
    HashMap<String, Integer> pathsMap = new HashMap<>();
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
                                      final int _noRuns, final double _minSamplingProb, final Timer _t, String pretrainPathsFilePath, StringBuilder output) throws IOException,
            SamlException {
        return mcs(_filePath, debug, generator, _pathLength, _noSamplesPerRun, _ciLevel, _noRuns, _minSamplingProb, _t, 1, false, true, pretrainPathsFilePath, output);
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
                                      final int _noRuns, final double _minSamplingProb, final Timer _t, int _noThreads, boolean _preTraining, boolean _v, String pretrainPathsFilePath, StringBuilder debug)
            throws IOException, SamlException {

        _t.startMCS();
        System.out.println("Start Model Setup");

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
        System.out.println("Finished Model Setup");


        _t.startDCCA();
        _t.endDCCA();

// generate the counter example sampling paths
        _t.startPath();
        System.out.println("Start Path Computation");
        List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);


        System.out.println("Finished Path Computation");
        _t.endPath();

        List<BigDecimal> rp = r.getProbabilities();
        BigDecimal[] originProbs = new BigDecimal[rp.size()];

        for (int i=0; i < rp.size(); i++){
            originProbs[i] =rp.get(i);
            System.out.print("\"" + rp.get(i).doubleValue() + "\", ");
        }


        for(int[] path : pt){
            System.out.print("{");
            for (int beta : path){
                System.out.print(beta + ",");
//                pathString.append(beta + ";");
            }
            System.out.print("},\n");
//            pathsMap.put(pathString.toString(), 0);
//            pathsProps.put(pathString.toString(), PathHelper.calcPathWeight(path, rp));
            // System.out.println(";");
        }

        GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(originProbs, pt, relPathWeigth);

//execute the optimization
        _t.startOpti();
        System.out.println("Start Optimization");

//        AdaMax opti = new AdaMax(new BigDecimal("0.02"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                                 new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                                 r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, _v);

//        SimulatedAnealing preOpti = new SimulatedAnealing(pathWeight, new BigDecimal(Double.toString(_minSamplingProb)), rp,
//                                                          r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0], gvfd);

        BigDecimal[] pNew = originProbs.clone();
//        preOpti.optimize(pNew, 500);
//
//
//        Adam opti = new Adam(new BigDecimal("0.002"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, new BigDecimal("10e-15"), _v);

        System.out.println("Get Correlations\n");
        for (int c : r.getCorrelations()){
            System.out.print(c + ", ");
        }

        System.out.println();

//        SimAnnAdamC opti = new SimAnnAdamC("0.02", "0.9", "0.999", "10e-21", r.getCorrelations(), pt, "1e-42", _v);
        Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(),
                new BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")), gvfd);
//        System.out.println("Finished Optimization");
        _t.endOpti();

//        pNew = new BigDecimal[]{new BigDecimal("0.9898610760127584855676"),new BigDecimal("0.01013892398724151443282"),new BigDecimal("0.07544003409715304700622"),new BigDecimal("0.9245599659028469529912"),new BigDecimal("0.1295029208297458063147"),new BigDecimal("0.8704970791702541936844"),new BigDecimal("0.1308111549442193695522"),new BigDecimal("0.8691888450557806304461"),new BigDecimal("0.3140472677498070770728"),new BigDecimal("0.6859527322501929229289"),};
//        pNew = new BigDecimal[]{
//                new BigDecimal("0.0112087115003411"),
//                new BigDecimal("0.9887912884996589"),
//                new BigDecimal("0.5788542939119029"),
//                new BigDecimal("0.421145706088097"),
//                new BigDecimal("0.45375063577749447"),
//                new BigDecimal("0.5462493642225056"),
//                new BigDecimal("0.9998241487167812"),
//                new BigDecimal("0.00017585128321892887"),
//                new BigDecimal("0.7903399672694312"),
//                new BigDecimal("0.20966003273056874"),
//        };


// start MonteCarlo simulation
        List<BigDecimal> pp = new ArrayList<>();

        System.out.println("Final Probs: ");
        for (BigDecimal p : pNew) {
            pp.add(p);
            System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");
        }

        System.out.println("Start Simulation");
        _t.startSim();
        System.out.print("\n");

        SeedScheduler sched = null;
        try {
            sched = new SeedScheduler(transformed, pretrainPathsFilePath, true, true, debug);
        }catch (FileNotFoundException e){
            e.printStackTrace();
        }
        
        
        
        


        MCSimulator mcSimulator =  new MCSimulator(_filePath, MCSimulator.SIM_OPT.cpp, true, true);
        
        if (_preTraining) {
        
        //TODO: use input paths instead of generated paths
        	
        //File initialPathsFile = new File("example_ba_ndet_paths_info.json");
        //sched = sched.updateScheduler(FileUtils.readFileToString(initialPathsFile, StandardCharsets.UTF_8), true);
//        System.out.println(sched);
//        mcSimulator.trainScheduler(pp, sched, _noRuns, _noThreads, List.of(1000), _pathLength, _ciLevel, _t, _v);
//        //System.out.println(sched);
//        sched = SeedScheduler.DeterminiseSeedScheduler(sched);
//        System.out.println(sched);
        }

        List<List<List<SimulationResult>>> simulationResults = mcSimulator.run(pp, sched, _noRuns, _noThreads, _noSamplesPerRun, _pathLength, _ciLevel, _t, _v);

//        for (String pa : pathsMap.keySet()){
//            System.out.println(pa + " - " + pathsMap.get(pa) + " : " + pathsProps.get(pa));
//        }

        _t.endSim();
        System.out.println("Finished Simulation");
        _t.endMCS();

        System.out.println(simulationResults);

        return simulationResults;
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

    void writeToFile(String _filePath, Appendable _out) throws IOException {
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

