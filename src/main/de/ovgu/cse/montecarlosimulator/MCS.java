package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;

import de.ovgu.cse.montecarlosimulator.optimizer.Frprmn;

import de.ovgu.cse.montecarlosimulator.sampling.CILevel;

import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.Nps3;
import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.NpsTwo;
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
    public MCS(){
    }

    /**
     * \brief Main sampling method coordinating all relevant steps
     *
     * @param filePath  path to the saml model
     * @param debug  return of the debug output
     * @param generator
     * @param _pathLength
     * @param _noSamplesPerRun
     * @param _ciLevel
     * @param _noRuns
     */
    public List<SimulationResult> sampleModel(String filePath, StringBuilder debug, ISamplePathGenerator generator, final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb) throws IOException, SamlException {
// translate the system
        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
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
        for (int i=0; i < arraySize; i++){
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            probChangable[i] = 1;   // we can change all probabilities
        }
        double[] pm = new double[arraySize];
        for(int i = 0; i < arraySize; i++) {
            pm[i] = _minSamplingProb;
        }
// generate the counter example sampling paths
        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
// calc the overall probabilistic weight over all paths
        BigDecimal pathWeight = calcProbWeight(pt, probs);
        Frprmn opti = new Frprmn();
        BigDecimal[] sampled = opti.minimize(probs, pt, probCorrespondingAssId);

// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();
        for(int c = 1; c <= _noRuns; c++) {
            simulationResults.add(simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled));
        }

        return simulationResults;
    }

    public SimulationResult simulate(final int _noSamplesPerRun, final int _pathLength, CILevel _ciLevel, BigDecimal[] _sampled){
        SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        for (int i = 0; i < _noSamplesPerRun; i++) {
            NpsTwo path = new NpsTwo(_sampled);
            samplingEval.addResult(path.run(_pathLength));
        }
        return samplingEval.getSimResult(_ciLevel);
    }

    private BigDecimal calcProbWeight(List<int[]> _paths, BigDecimal[] _probs){
        BigDecimal ret = BigDecimal.ZERO;

        for (int[] path : _paths){
            BigDecimal pathWeight = BigDecimal.ONE;
            for(int i =0; i < path.length; i++){
                pathWeight = pathWeight.multiply(_probs[i].pow(path[i]));
            }
            ret = ret.add(pathWeight);
        }

        return ret;
    }
}


