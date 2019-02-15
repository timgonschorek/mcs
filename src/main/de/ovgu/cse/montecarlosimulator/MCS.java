package de.ovgu.cse.montecarlosimulator;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.optimizer.Frprmn;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;
//<<<<<<< HEAD
import de.ovgu.cse.montecarlosimulator.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.sampling.Translated.NewModel;
import de.ovgu.cse.montecarlosimulator.sampling.Translated.explosion;
//import de.ovgu.cse.montecarlosimulator.sampling.Translated.samlSystemJava;
import de.ovgu.cse.montecarlosimulator.sampling.Translated.upperLower;
import de.ovgu.cse.montecarlosimulator.sampling.Translated.upper_lower;
import de.ovgu.cse.montecarlosimulator.scheduler.MonteCarloScheduler;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

//=======

//import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.Nps3;
//import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.NpsTwo;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.saml.*;
//>>>>>>> develop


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
     * @param _noIterations how many iterations the scheduler has to train for
     * @param _noSamplesPerIteration
     * @param _greed scheduler parameter
     * @param _history scheduler parameter
     */
    
    
    public List<SimulationResult> sampleModel(String filePath, StringBuilder debug, ISamplePathGenerator generator, final int _pathLength, final int _noSamplesPerRun, final CILevel _ciLevel, final int _noRuns, final double _minSamplingProb, final int _noIterations, final int _noSamplesPerIteration, final float _greed, final float _history) throws IOException, SamlException {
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
//<<<<<<< HEAD
//        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);

//        Frprmn opti = new Frprmn();
//        BigDecimal[] sampled = opti.minimize(probs, pt, probCorrespondingAssId);
        BigDecimal[] sampled = new BigDecimal[retriever.getProbabilities().size()];
        retriever.getProbabilities().toArray(sampled);
        
// train the scheduler
        MonteCarloScheduler scheduler = trainScheduler(debug, transformed, _noIterations, _noSamplesPerIteration, _pathLength, sampled, _greed, _history, retriever);
        System.out.println(scheduler.toString());
        try {
        	FileOutputStream fileOut = new FileOutputStream("scheduler.ser");
        	ObjectOutputStream out = new ObjectOutputStream(fileOut);
        	out.writeObject(scheduler);
        	out.close();
        	fileOut.close();
        } catch (IOException e) {
        	e.printStackTrace();
        }
        MonteCarloScheduler _scheduler = null;
       
       try {
    	   FileInputStream fileIn = new FileInputStream("scheduler.ser");
           ObjectInputStream in = new ObjectInputStream(fileIn);
           _scheduler = (MonteCarloScheduler) in.readObject();
           _scheduler.addSamlSystem(transformed);
           _scheduler.addAssignments(Arrays.asList(retriever.getNDetID()));
           in.close();
	       fileIn.close();
	} catch (ClassNotFoundException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
       System.out.println(_scheduler);
//=======
//        List<int[]> pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
//// calc the overall probabilistic weight over all paths
//        BigDecimal pathWeight = calcProbWeight(pt, probs);
//        Frprmn opti = new Frprmn();
//        BigDecimal[] sampled = opti.minimize(probs, pt, probCorrespondingAssId);
//>>>>>>> develop

// start MonteCarlo simulation
        List<SimulationResult> simulationResults = new LinkedList<>();
        for(int c = 1; c <= _noRuns; c++) {
            simulationResults.add(simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled, _scheduler));
        }
        _scheduler.determinise();
        for(int c = 1; c <= _noRuns; c++) {
            simulationResults.add(simulate(_noSamplesPerRun, _pathLength, _ciLevel, sampled, _scheduler));
        }

        return simulationResults;
    }

    public MonteCarloScheduler trainScheduler(StringBuilder debug, SamlSystem transformed, final int _noIterations, final int _noSamplesPerIteration,
			final int _pathLength, BigDecimal[] sampled, final float _greed, final float _history, ProbabilisticAssignmentRetriever retriever) {
    	if (_noIterations <= 0) {
    		return null;
    	}
    	retriever.retrieveNondeterministicAssignments();
    	NondeterministicAssignment[] ndets = retriever.getNDetID();
    	List<Integer> ndetsIDs = new ArrayList<Integer>();
    	for (int i =0; i < ndets.length; i++ ) {
    		ndetsIDs.add(i);
    	}
		MonteCarloScheduler scheduler = new MonteCarloScheduler(_greed, _history, Arrays.asList(ndets), ndetsIDs, transformed);
		
		Instant start = Instant.now();
		for (int i = 0; i < _noIterations; i++) {
			simulate(_noSamplesPerIteration, _pathLength, CILevel.ten, sampled, scheduler);
//			System.out.println(scheduler.toString());
			scheduler.update();
		}
		Instant finish = Instant.now();
		long timeElapsed = Duration.between(start, finish).toMillis();
		debug.append("Elapsed time for training scheduler for " + _noIterations + " iterations with " + _noSamplesPerIteration + " samples each, paths of length " + _pathLength + " and scheduler size of " + scheduler.size() + ": " + timeElapsed + " ms" );
		debug.append(System.lineSeparator());
//		System.out.println(scheduler.toString());
		return scheduler;
	}

	public SimulationResult simulate(final int _noSamplesPerRun, final int _pathLength, CILevel _ciLevel, BigDecimal[] _sampled, MonteCarloScheduler scheduler){
		SamplingEvaluator samplingEval = new SamplingEvaluator(_sampled);
        for (int i = 0; i < _noSamplesPerRun; i++) {
            upper_lower path = new upper_lower(_sampled, scheduler);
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


