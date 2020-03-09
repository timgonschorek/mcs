package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.AdaMax;
import de.ovgu.cse.montecarlosimulator.res.optimizer.Frprmn;

import de.ovgu.cse.montecarlosimulator.res.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.res.optimizer.SimulatedAnealing;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.saml.*;

import java.io.IOException;
import java.math.BigDecimal;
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
     * \brief Main sampling method coordinating all relevant steps
     *
     * @param _filePath        path to the saml model
     * @param debug            return of the debug output
     * @param generator
     * @param _pathLength
     * @param _noSamplesPerRun
     * @param _ciLevel
     * @param _noRuns
     */
    public List<SimulationResult> sampleModelEx(String _filePath, StringBuilder debug, ISamplePathGenerator generator,
                                                final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel,
                                                final int _noRuns, final double _minSamplingProb) throws IOException, SamlException {
        // translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        if(!checkForRightSpec(activeSamlSystem)) {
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

        //pNew.addAll(r.getProbabilities());//setupProbs(r);
        pNew = setupProbs(r);

// generate the counter example sampling paths
        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);
        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations(), new BigDecimal("0.000000001"), BigDecimal.ONE.subtract(new BigDecimal("0.000000001")));

        GoalVarFuncDefinition gvfd = new GoalVarFuncDefinition(r.getProbabilities(), pt);

//        SimulatedAnealing opti = new SimulatedAnealing(pathWeight, new BigDecimal("0.000000001"), r.getProbabilities(), r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0], gvfd);
//        opti.optimize(pNew, 1);



        AdaMax opti2 = new AdaMax(new BigDecimal("0.002"), new BigDecimal("0.9"), new BigDecimal("0.999"),
                                 pathWeight, new BigDecimal("0.000000001"), r.getProbabilities(), r.getCorrelations(),
                                 pt, relPathWeigth, new BigDecimal("10e-64"), gvfd);

        opti2.optimize(pNew, 50000);
        System.out.println();
        for (BigDecimal t_prob : pNew) {
            System.out.print(t_prob.setScale(9, RoundingMode.HALF_DOWN).toEngineeringString() + " - ");
        }
        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();

        long start = System.currentTimeMillis();
        for (int c = 1; c <= _noRuns; c++) {
            SimulationResult result = simulatePar(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub);
//            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub);
            result.setTrainingPathProb(pathWeight);
            simulationResults.add(result);
        }
        long elapsed = System.currentTimeMillis() - start;
        System.out.println(String.format("Elapsed time: %d ms", elapsed));

        return simulationResults;
    }

    public SimulationResult simulate(final int _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");
        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        for (int i = 0; i < _noSamplesPerRun; i++) {
            System.out.print(i + "\r");
            ISampler path = _modelContructor.getPathSamplerClass(_sampled);
            samplingEval.addResult(path.run(_lPath));
        }
        return samplingEval.getSimResult(_ciLvl);
    }
    public SimulationResult simulatePar(final int _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");

        List<Callable<SamplingResult>> tasks = new ArrayList<Callable<SamplingResult>>();
        for (int i = 0; i < _noSamplesPerRun; i++) {
            Callable<SamplingResult> c = () -> {
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                SamplingResult ret =path.run(_lPath);
                printNo();
                return ret;

            };
            tasks.add(c);
        }

        //ExecutorService exec = Executors.newCachedThreadPool();
        // some other exectuors you could try to see the different behaviours
         ExecutorService exec = Executors.newFixedThreadPool(3);
        // ExecutorService exec = Executors.newSingleThreadExecutor();
        int sno = 1;
        try {
            long start = System.currentTimeMillis();
            List<Future<SamplingResult>> results = exec.invokeAll(tasks);
            for (Future<SamplingResult> fr : results) {
                try {
                    System.out.print(sno++ + "\r");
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

    void printNo(){
        System.out.print(this.cnt++ + "\r");
    }

    boolean checkForRightSpec(SamlSystem _system){
        List<Spec> specs = _system.getAst().getSpec();
        if(specs.size() > 1){
            System.err.println("Saml model contains too many specifications!");
            return false;
        }
        if(!(specs.get(0).getContent() instanceof BoundedFinally)){
            System.err.println("Specification of wrong type. Only bounded finally is supported!");
            return false;
        }
        return true;
    }

    ArrayList<BigDecimal> setupProbs(ProbabilisticAssignmentRetriever r){
        ArrayList<BigDecimal> ret = new ArrayList<>();
        int ptr = 0;
        int lastDistNo = r.getCorrelations().get(0);
        int lastProIdx = 0;
        for (int i=1; i <= r.getCorrelations().size(); i++){
            if(i != r.getCorrelations().size() && r.getCorrelations().get(i) == lastDistNo){
                lastDistNo = r.getCorrelations().get(i);
                continue;
            }else{
                double even = (double)1 / (i - lastProIdx);
                for(; lastProIdx < i; lastProIdx++){
                    ret.add(new BigDecimal(even));
                }
                if(i < r.getCorrelations().size()) {
                    lastDistNo = r.getCorrelations().get(i);
                }
            }

        }

        return ret;
    }
}

