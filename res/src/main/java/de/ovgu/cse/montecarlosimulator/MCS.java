package de.ovgu.cse.montecarlosimulator;

import com.google.gson.Gson;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.saml.*;

import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import plasmaevaluator.*;
import plasmaevaluator.Evaluate;
import prismevaluator.*;

/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS {
    private SamlSystem activeSamlSystem;
    public BigDecimal[] originProbs ;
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

// generate the   example sampling paths
        _t.startPath();
        List<int[]> pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);

        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new
        // BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));
        _t.endPath();

        List<BigDecimal> rp = r.getProbabilities();
        originProbs = new BigDecimal[rp.size()];
        for (int i=0; i < rp.size(); i++){
            originProbs[i] =rp.get(i);
            System.out.print(rp.get(i).doubleValue() + " ");
        }


        for(int[] path : pt){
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

        //ModelTranslatorStub stub = new ModelTranslatorStub(_filePath, Modifier.Names.MCSCTC,"/tmp/PathSampler4271224049379999558.c", true);
        //ModelTranslatorStub stub = new ModelTranslatorStub(_filePath, Modifier.Names.MCSJAVATC,"", true);

//        CrossEntropy opti = new CrossEntropy(pt,originProbs);
//        opti.optimize(pNew,0);

        // cross Entropy optimisation
        //CrossEntropyNew opti1 = new CrossEntropyNew(pt,originProbs);
        //opti1.optimize(pNew,10);

        String directory = "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4";
        String windowsCommand = "cmd.exe";
        String cCommand = "/c";
        String arguments = "D:\\de\\SEM4\\6cp\\PLASMA\\fr.inria.plasmalab-1.4.4-distribution\\plasmalab-1.4.4\\plasmacli.bat launch -m demos\\NPS3\\nps_3faults.plasma_cnt.rml:rml -r demos\\NPS3\\nps_3faults_cnt.bltl:bltl -a crossentropy -A\"Total samples\"=10000 -A\"Smoothing\"=0.5 -A\"Iterations\"=20 -A\"Nb parameters\"=6 -A\"Initial values\"=true";

//        List<BigDecimal[]> plasmaResults = Evaluate.runPlasma(directory,windowsCommand,cCommand,arguments);

        List<BigDecimal[]> plasmaResultsNormalised = new ArrayList<>();

        String prism_directory ="C:\\Program Files\\prism-4.6\\bin";
        String prism_windowsCommand = "cmd.exe";
        String prism_cCommand = "/c";
        String arguments1 = "C:\\Program Files\\prism-4.6\\bin\\prism.bat";
        String arguments2 = "nps_3faults.prism";
        String arguments3 = "nps_3faults.pctl";

//        BigDecimal prismEvaluationResults = prismevaluator.Evaluate.runPrism(prism_directory,prism_windowsCommand,prism_cCommand,arguments1,arguments2,arguments3);

//        System.out.println("prism result: "+prismEvaluationResults);

//        for (int i = 0; i <plasmaResults.size()-1 ; i++) {
//            BigDecimal[] array = plasmaResults.get(i);
//            for (int j = 1; j < array.length-1 ; j++) {
//                array[j] = array[j].multiply(originProbs[j-1]);
//            }
//            BigDecimal[] normalisedArray = new BigDecimal[array.length-1];
//            System.arraycopy(array,1,normalisedArray,0,normalisedArray.length);
//            normalisedArray = CrossEntropyNew.normalise(normalisedArray);
//            plasmaResultsNormalised.add(normalisedArray);
//        }
////
////        SimAnnAdamC opti = new SimAnnAdamC("0.002", "0.9", "0.999",
////                "10e-21", r.getCorrelations(),pt, "10e-20", _v);
////        opti.optimize(pNew, 50000);
//        System.out.println("plasma normalised result: "+ Arrays.toString(plasmaResultsNormalised.get(plasmaResultsNormalised.size()-1)));
        _t.endOpti();

// start MonteCarlo simulation
        ZeroVarianceApproach zeroVarianceApproach = new ZeroVarianceApproach();

        List<BigDecimal> pp = new ArrayList<>();

        System.out.println("Final Probs: ");
        for(int id : r.getCorrelations()){
            System.out.print(id +  " - ");
        }
        zeroVarianceApproach.ProbailitiyQ = CrossEntropyNew.normalise(zeroVarianceApproach.ProbailitiyQ);

        System.out.println(); //pNew
        System.out.println("pnew" + Arrays.toString(pNew)+  "pnew");
        for (BigDecimal p : zeroVarianceApproach.ProbailitiyQ) {
            pp.add(p);
            System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");

        }
        System.out.println(pp.get(0).divide(pp.get(0).add(pp.get(1)), RoundingMode.HALF_DOWN));
        System.out.println(pp.get(1).divide(pp.get(0).add(pp.get(1)), RoundingMode.HALF_DOWN));

        System.out.print("\n");
        MCSimulator mcSimulator = new MCSimulator(_filePath, MCSimulator.SIM_OPT.java, true, true);
        // pp is the probability going into the simulation. It is is to be changed with new calculated probabilities.

        List<List<List<SimulationResult>>> simulationResults = mcSimulator.run(pp, _noRuns, _noThreads, _noSamplesPerRun, _pathLength, _ciLevel, _t, _v);

        for (String pa : pathsMap.keySet()){
            System.out.println(pa + " - " + pathsMap.get(pa) + " : " + pathsProps.get(pa));
        }
        _t.endMCS();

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

