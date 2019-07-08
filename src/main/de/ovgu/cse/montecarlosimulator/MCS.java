package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.optimizer.Frprmn;

import de.ovgu.cse.montecarlosimulator.optimizer.SimulatedAnealing;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;

import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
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
    //TODO: ==> für Optimierung Modell nur einmal laden!!!
    public List<SimulationResult> sampleModelEx(String _filePath, StringBuilder debug, ISamplePathGenerator generator, final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb) throws IOException, SamlException {
        // translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(_filePath);
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

// retrieve information necessary for setting up the optimization heuristic environment as probabilistic assignments,
// the probabilities and the which probabilities can be changed, and what are the min values for the minimization of
// optimized probability
        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        int arraySize = retriever.getNumProbabilisticAss();
        BigDecimal[] probs = retriever.getProbabilities().toArray(new BigDecimal[arraySize]);
        List<Integer> correlations = retriever.getCorrelations();
        ProbabilisticAssignment[] probID = retriever.getProbID();
//TODO: convert the List<Integer> implementation to int[]
        int[] probCorrespondingAssId = new int[arraySize];
        int[] probChangable = new int[arraySize];
        BigDecimal[] pNew = new BigDecimal[arraySize];

        for (int i = 0; i < arraySize; i++) {
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            probChangable[i] = 1;   // we can change all probabilities
            pNew[i] = new BigDecimal("0.5");
        }
        double[] pm = new double[arraySize];
        for (int i = 0; i < arraySize; i++) {
            pm[i] = _minSamplingProb;
        }
// generate the counter example sampling paths
        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, probs, relPathWeigth, ptrHighestProbPath);
        //Frprmn opti = new Frprmn(pathWeight, relPathWeigth);
        SimulatedAnealing opti = new SimulatedAnealing(pathWeight, new BigDecimal("0.000000001"), probs, probCorrespondingAssId, pt, relPathWeigth, ptrHighestProbPath[0]);

        opti.optimize(pNew, 1000);

        ModelTranslatorStub stub = new ModelTranslatorStub(_filePath);
// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();
        for (int c = 1; c <= _noRuns; c++) {
            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, pNew, stub);
//            SimulationResult result = simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled, stub);
            result.setTrainingPathProb(pathWeight);
            simulationResults.add(result);
        }

        return simulationResults;
    }

    public SimulationResult simulate(final int _noSamplesPerRun, final int _pathLength, CILevel _ciLevel, BigDecimal[] _sampled, ModelTranslatorStub _modelContructor) throws IOException, SamlException {
        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        System.out.println("sample no: ");
        for (int i = 0; i < _noSamplesPerRun; i++) {
            System.out.print(i + "\r");
            ISampler path = _modelContructor.getPathSamplerClass(_sampled);
            samplingEval.addResult(path.run(_pathLength));
        }
        return samplingEval.getSimResult(_ciLevel);
    }
}

