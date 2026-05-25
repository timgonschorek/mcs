package de.ovgu.cse.montecarlosimulator;

import com.google.inject.Inject;
import com.google.inject.Injector;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.*;
import de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs.CeresStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.CeresSamplingProbabilityOptimizer;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedPolicyMapBuilder;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedPolicySetup;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedSamplingPolicy;
import de.ovgu.cse.montecarlosimulator.scheduler.SeedScheduler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlStandaloneSetup;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.*;
import org.eclipse.core.runtime.URIUtil;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.nodemodel.ICompositeNode;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.resource.*;
import org.eclipse.xtext.serializer.ISerializer;
import org.w3c.dom.Node;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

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

    public List<List<List<SimulationResult>>> simulatePrecomputed(
            String filePath,
            List<BigDecimal> originalProbabilities,
            PrecomputedSamplingPolicy policy,
            int pathLength,
            List<Integer> noSamplesPerRun,
            CILevel ciLevel,
            int noRuns,
            int noThreads,
            Timer timer,
            boolean verbose) throws IOException, SamlException {
        if (originalProbabilities.size() != policy.getTransitionCount()) {
            throw new IllegalArgumentException("Original probability vector and precomputed policy have different sizes");
        }
        MCSimulator mcSimulator = new MCSimulator(filePath, MCSimulator.SIM_OPT.precomputedCpp, true, verbose, policy);
        return mcSimulator.run(originalProbabilities, null, noRuns, noThreads, noSamplesPerRun, pathLength, ciLevel, timer, verbose);
    }

    public List<List<List<SimulationResult>>> simulatePrecomputed(
            String filePath,
            PrecomputedSamplingPolicy policy,
            int pathLength,
            List<Integer> noSamplesPerRun,
            CILevel ciLevel,
            int noRuns,
            int noThreads,
            Timer timer,
            boolean verbose) throws IOException, SamlException {
        return simulatePrecomputed(filePath, policy.getDefaultProbabilities(), policy, pathLength, noSamplesPerRun,
                ciLevel, noRuns, noThreads, timer, verbose);
    }

    public PrecomputedPolicySetup precomputePolicy(
            String filePath,
            ISamplePathGenerator generator,
            int pathLength,
            BigDecimal minSamplingProbability,
            StringBuilder debug,
            boolean verbose) throws IOException, SamlException {
        SamlSystem activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        if (!checkForRightSpec(activeSamlSystem)) {
            throw new SamlValidationException("Wrong specification provided!");
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        StringBuilder effectiveDebug = debug == null ? new StringBuilder() : debug;
        List<int[]> paths = generator.getSamplePaths(activeSamlSystem, transformed, retriever.getProbID(), effectiveDebug, verbose);

        PrecomputedPolicyMapBuilder builder = new PrecomputedPolicyMapBuilder(
                retriever.getProbabilities(),
                retriever.getCorrelations(),
                minSamplingProbability,
                new CeresSamplingProbabilityOptimizer());

        PrecomputedSamplingPolicy policy;
        String pathJson = generator.getSamplePathsAsJson();
        if (pathJson != null && !pathJson.trim().isEmpty()) {
            policy = builder.buildFromPathJson(pathJson, transformed, retriever.getProbID(), pathLength);
            if (policy.getEntries().isEmpty() && paths != null && !paths.isEmpty()) {
                effectiveDebug.append("BWMC path JSON contained no concrete path steps; falling back to initial-key transition counts.")
                        .append(System.lineSeparator());
                policy = builder.buildFromResidualPaths(
                        PrecomputedPolicyMapBuilder.residualPathsForInitialKey(paths, pathLength));
            }
        } else {
            policy = builder.buildFromResidualPaths(
                    PrecomputedPolicyMapBuilder.residualPathsForInitialKey(paths, pathLength));
        }

        return new PrecomputedPolicySetup(retriever.getProbabilities(), policy);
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
                                      final int _noRuns, final double _minSamplingProb, final double epsilon_, final Timer _t) throws IOException,
            SamlException {
        return mcs(_filePath, debug, generator, _pathLength, _noSamplesPerRun, _ciLevel, _noRuns, _minSamplingProb, epsilon_, _t, 1, false, false, false, new ArrayList<>());
    }



    /**
     * \brief Main sampling method coordinating all relevant steps of the monte carlo simulation.
     * <p>
     * This is the main sampling method of the MonteCarlo Rare Event Simulator. From this method, all important calls
     * are coordinated. This includes:
     * - load of the {@code SamlSystem} from the passed file path
     * - generation of the representative paths for the optimization
     * - the optimization itself
     * - the simulation of with the given set of sampled probabilities
     *
     * @param _filePath        path to the saml model
     * @param _debug           return of the debug output
     * @param _generator       generator method implementing the {@ref ISamplePathGenerator} interface
     * @param _pathLength      max length of each simulation run path, i.e., the number of steps simulated
     * @param _noSamplesPerRun number of samples generated per mcs simulation run
     * @param _ciLevel         ci significance level to be used the for the confidence interval computation
     * @param _noRuns          number of mcs simulation runs with _noSamplesPerRun per run
     * @param _minSamplingProb minimal probability that can be set for the optimization
     * @param _t               time used to stop the time for each particular set of the simulation
     * @param _noThreads       number of thread uesed for the simulation
     * @param _v
     * @param nondet
     * @param sampleOnly_
     * @param sampleProbs_
     */
    public List<List<List<SimulationResult>>> mcs(String _filePath, StringBuilder _debug, ISamplePathGenerator _generator,
                        final int _pathLength, final List<Integer> _noSamplesPerRun, final CILevel _ciLevel,
                        final int _noRuns, final double _minSamplingProb, final double epsilon_, final Timer _t,
                        final int _noThreads, final boolean _v, final boolean nondet, final boolean sampleOnly_,
                        ArrayList sampleProbs_)
            throws IOException, SamlException {

        List<int[]> pt = null;

        _t.startMCS();
        if(_v){System.out.println("Start Model Setup");}

// translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        if (!checkForRightSpec(activeSamlSystem)) {
            throw new SamlValidationException("Wrong specification provided!");
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);
//        Resource.Factory.Registry.INSTANCE.getExtensionToFactoryMap().containsKey("saml");
//        XtextResourceSet resourceSet = (XtextResourceSet) activeSamlSystem.getXtextResource().getResourceSet();
//        IResourceFactory rsf = (IResourceFactory) Resource.Factory.Registry.INSTANCE.getExtensionToFactoryMap().get("saml");
            ISerializer serializer = transformed.getXtextResource().getSerializer();
//        String transformedString = transformed.getXtextResource().getSerializer().serialize(transformed.getAst());
//        InputStream inS = new ByteArrayInputStream(StandardCharsets.UTF_16.encode(transformedString).array());
//        URI uri = URI.createURI("memory:/" + inS.hashCode() + ".saml");
//        resourceSet.addLoadOption(XtextResource.OPTION_RESOLVE_ALL, Boolean.TRUE);
//        XtextResource resource = (XtextResource)rsf.createResource(uri);
//        transformed.setXtextResource(resource);
//        resourceSet.getResources().add(resource);
//        resource.load(inS, resourceSet.getLoadOptions());
        //transformed = SamlFileHelper.getSamlSystemFromStream(inS);

    // retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability

        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();
        int pacnt = 0;
        for (ProbabilisticAssignment pa : r.getProbID()) {
            List l = pa.eAdapters();
            EObject roadToParentcomp = pa.eContainer();
            while(!(roadToParentcomp instanceof Component)) {
                roadToParentcomp = roadToParentcomp.eContainer();
            }
            System.out.println(((Component) roadToParentcomp).getName());
            ICompositeNode n = NodeModelUtils.getNode(pa);

            if(n == null) {
                try {
                    System.out.println("[" + pacnt++ + "]: " + serializer.serialize(pa));
                }catch (Exception e){
                    //do nothing
                }
                continue;
            }
            System.out.println("[" + pacnt++ + "]: " + NodeModelUtils.getTokenText(n));
        }
        if(_v){System.out.println("Finished Model Setup");}
        _t.startDCCA();
        _t.endDCCA();
        //BigDecimal[] pNew = new BigDecimal[r.getProbabilities().size()];
        ArrayList<BigDecimal> pNew = new ArrayList<>();
        if(!sampleOnly_) {
// generate the counter example sampling paths
            _t.startPath();
            if(_v){System.out.println("Start Path Computation");}

            pt = _generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), _debug, false);

            BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
            int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
            BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);


            if(_v){System.out.println("Finished Path Computation");}
            _t.endPath();

            List<BigDecimal> rp = r.getProbabilities();

            BigDecimal[] originProbs = new BigDecimal[rp.size()];

            for (int i = 0; i < rp.size(); i++) {
                originProbs[i] = rp.get(i);
                if(_v){System.out.print("\"" + rp.get(i).doubleValue() + "\", ");}
            }

            if (_v){
                System.out.print("[");
                for(BigDecimal p : rp){
                    System.out.print("\"" + p.toString() + "\",");
                }
                System.out.print("]");

                for (int[] path : pt) {
                    System.out.print("[");
                    for (int beta : path) {
                        System.out.print(beta + ",");
                    }
                    System.out.print("],\n");
                }
            }
            if (pt.isEmpty()) {
                String noPathsMessage = "No sample paths generated; skipping probability optimization and using original probabilities.";
                System.err.println(noPathsMessage);
                if (_debug != null) {
                    _debug.append(noPathsMessage).append(System.lineSeparator());
                }
                pNew = new ArrayList<>(rp);
            } else {
//
                GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(originProbs, pt, relPathWeigth);
//
////execute the optimization
                _t.startOpti();
//        System.out.println("Start Optimization");

//        AdaMax opti = new AdaMax(new BigDecimal("0.02"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                                 new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                                 r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, _v);

//        SimulatedAnealing preOpti = new SimulatedAnealing(pathWeight, new BigDecimal(Double.toString(_minSamplingProb)), rp,
//                                                          r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0], gvfd);


//        preOpti.optimize(pNew, 500);
//
//
//        Adam opti = new Adam(new BigDecimal("0.002"), new BigDecimal("0.9"), new BigDecimal("0.999"),
//                new BigDecimal(Double.toString(_minSamplingProb)), originProbs,
//                r.getCorrelations(), pt, new BigDecimal(Double.toString(_minSamplingProb)), gvfd, new BigDecimal("10e-15"), _v);
                double [] probs = new double[r.getProbabilities().size()];

                for (int i=0; i < r.getProbabilities().size(); i++){
                    probs[i] = r.getProbabilities().get(i).doubleValue();
                }

                BigDecimal[] ret = new BigDecimal[r.getProbabilities().size()];
                CeresStub ceres = new CeresStub(probs, pt, r.getCorrelations(), new BigDecimal(Double.toString(_minSamplingProb)));

                ceres.optimize(ret, -1);
                System.out.println("Get Correlations\n");
                for (int c : r.getCorrelations()) {
                    System.out.print(c + ", ");
                }
                pNew = new ArrayList<>(List.of(ret));
                System.out.println();

//        SimAnnAdamC opti = new SimAnnAdamC("0.02", "0.9", "0.999", "10e-21", r.getCorrelations(), pt, "1e-42", _v);

//        FrprmStub opti = new FrprmStub(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(),
//                new BigDecimal(String.valueOf(_minSamplingProb)), new BigDecimal(String.valueOf(epsilon_)), gvfd);
//       opti.optimize(pNew, 10000);
            //        System.out.println("Finished Optimization");
                _t.endOpti();
            }

            //pNew = originProbs.clone();
            //pNew.add( new BigDecimal(0.999999999999), new BigDecimal(0.000000000001), new BigDecimal(0.5), new BigDecimal(0.5), new BigDecimal(0.5), new BigDecimal(0.5)
            //};
        }else {
            pNew =  sampleProbs_;
        }
// start MonteCarlo simulation
        //List<BigDecimal> pp = new ArrayList<>();

        if(_v){System.out.println("Final Probs: ");}
        for (BigDecimal p : pNew) {
            if(_v){System.out.print(p.stripTrailingZeros().toEngineeringString() + " - ");}
        }

        if(_v){System.out.println("Start Simulation");}
        if(_v){System.out.print("\n");}


        MCSimulator mcSimulator =  new MCSimulator(_filePath, MCSimulator.SIM_OPT.cpp, true, true);
        SeedScheduler sched = null;
        //BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        //int[] ptrHighestProbPath = new int[1];
        //BigDecimal pathWeight = PathHelper.calcProbWeight(pt, pNew, relPathWeigth, ptrHighestProbPath);

        if(nondet) {
            try {
                sched = new SeedScheduler(transformed, "/mnt/testdaten/np3/nps_3faults.paths.json");
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
            //File initialPathsFile = new File("example_ba_ndet_paths_info.json");
            //sched = sched.updateScheduler(FileUtils.readFileToString(initialPathsFile, StandardCharsets.UTF_8), true);
            System.out.println(sched);
            //mcSimulator.trainScheduler(pp, sched, _noRuns, _noThreads, List.of(1000), _pathLength, _ciLevel, _t, _v);
            //System.out.println(sched);
            sched = SeedScheduler.DeterminiseSeedScheduler(sched);
            System.out.println(sched);
        }
        List<List<List<SimulationResult>>> simulationResults  = mcSimulator.run(pNew, sched, _noRuns, _noThreads, _noSamplesPerRun, _pathLength, _ciLevel, _t, _v);

//        for (String pa : pathsMap.keySet()){
//            System.out.println(pa + " - " + pathsMap.get(pa) + " : " + pathsProps.get(pa));
//        }

        if(_v){System.out.println("Finished Simulation");}
        _t.endMCS();

        if(_v){System.out.println(simulationResults);}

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
