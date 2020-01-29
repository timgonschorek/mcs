package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.res.optimizer.Frprmn;

import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;

import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.saml.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * \brief Main class of the Importance Sampling MonteCarlo Simulator
 */
public class MCS {
    private SamlSystem activeSamlSystem;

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
    public List<SimulationResult> sampleModelEx(String _filePath, StringBuilder debug, ISamplePathGenerator generator, final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb) throws IOException, SamlException {
        // translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();

        int arraySize = r.getNumProbabilisticAss();
        List<Integer> correlations = r.getCorrelations();
        ProbabilisticAssignment[] probID = r.getProbID();
//TODO: convert the List<Integer> implementation to int[]
        ArrayList<BigDecimal> pNew = new ArrayList<>();
//        for (int i=0; i < arraySize; i++){
//            pNew.add(new BigDecimal("0.5"));
//        }
        pNew.addAll(r.getProbabilities());

// generate the counter example sampling paths
        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);
        Frprmn opti = new Frprmn(pathWeight, relPathWeigth, r.getProbabilities(), pt, r.getCorrelations());
        //SimulatedAnealing opti = new SimulatedAnealing(pathWeight, new BigDecimal("0.000000001"), r.getProbabilities(), r.getCorrelations(), pt, relPathWeigth, ptrHighestProbPath[0]);

//        opti.optimize(pNew, 1000);

        pNew = new ArrayList(Arrays.asList(new BigDecimal("1.385732559713075016016052E-8"),
                                           new BigDecimal("0.99999998614267440286924983983948"),
                                           new BigDecimal("1.2387178370974523457704929E-7"),
                                           new BigDecimal("0.99999987612821629025476542295071"),
                                           new BigDecimal("2.279911613066676768128824E-8"),
                                           new BigDecimal("0.99999997720088386933323231871176"),
                                           new BigDecimal("0.02260761621163532913295587058273"),
                                           new BigDecimal("0.97739238378836467086704412941727"),
                                           new BigDecimal("1.375578002056263861238625E-8"),
                                           new BigDecimal("0.99999998624421997943736138761375")	));

//        pNew = new ArrayList(Arrays.asList(new BigDecimal("0.47666849870819846487869326204278661"),
//                                           new BigDecimal("0.52333150129180154086170389921097932"),
//                                           new BigDecimal("0.3758249348823436490523888975086357"),
//                                           new BigDecimal("0.6241750651176562838435878673875846"),
//                                           new BigDecimal("0.3758249348823436490523888975086357"),
//                                           new BigDecimal("0.62417506511765628384358786738758462"),
//                                           new BigDecimal("0.3958566966447704904531914468318643"),
//                                           new BigDecimal("0.6041433033552295100965839000268249"),
//                                           new BigDecimal("0.3758249348823436490523888975086357"),
//                                           new BigDecimal("0.6241750651176562838435878673875846")));
        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();

// TODO hier parallelisieren
        for (int c = 1; c <= _noRuns; c++) {
            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub);
//            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled, stub);
            result.setTrainingPathProb(pathWeight);
            simulationResults.add(result);
        }

        return simulationResults;
    }

    public SimulationResult simulate(final int _noSamplesPerRun, final int _lPath, CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");
        for (int i = 0; i < _noSamplesPerRun; i++) {
            System.out.print(i + "\r");
            ISampler path = _modelContructor.getPathSamplerClass(_sampled);
            samplingEval.addResult(path.run(_lPath));
        }
        return samplingEval.getSimResult(_ciLvl);
    }
}

