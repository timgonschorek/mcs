package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.Heuristics;
import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SatDccaGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.optimizer.Frprmn;
import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.NpsStateMachine;
import de.ovgu.cse.montecarlosimulator.scheduler.MonteCarloScheduler;
import de.ovgu.cse.montecarlosimulator.scheduler.NondeterministicAction;
import de.ovgu.cse.montecarlosimulator.sampling.Path;
import de.ovgu.cse.montecarlosimulator.sampling.Sampler;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.simulator.samlSystemJava;
import de.ovgu.cse.satdcca.SatDcca;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.InvalidCallbackException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.Types;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.saml.*;
import de.ovgu.cse.vecs.saml.saml.impl.ProbabilisticAssignmentImpl;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.callbacks.CallbackType;
import de.ovgu.cse.vecs.saml.simulator.callbacks.SimulatorCallback;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;
import de.ovgu.cse.vecs.saml.simulator.decision.RandomDecisionStrategy;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
//import org.apache.commons.math3.distribution.NormalDistribution;
//import org.apache.commons.math3.stat.descriptive.SummaryStatistics;
import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static java.math.RoundingMode.FLOOR;

/**
 *
 */
public class MCS {
    //TODO: in einzelne Testfunktionen aufbrechen: => setzen wir wirklich die richtigen WK und werden die Pfade auch sauber validiert?
    enum PathGenOption{
        MODELCHECK,
        SATDCCA,
        LOADPATHS
    }

    private SamlSystem activeSamlSystem;
    MCS(){
    }

    public void sampleModel(String filePath, StringBuilder debug, PathGenOption pathOption, SatDcca.ToolOption option, final String toolPath){
        int param_pathLength = 10;
        int param_noSamples = 1000;
//translate the system
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);
//        StringBuilder transformedSystem = new StringBuilder();
//        ModificationStack2 stack = new ModificationStack2(transformed, Modifier.Names.MCS);
//        try {
//            stack.performModifications(transformedSystem);
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (SamlException e) {
//            e.printStackTrace();
//        }
//        transformed = SamlFileHelper.
        ISamplePathGenerator generator = new SatDccaGenerator();
        switch(pathOption){
            case MODELCHECK:
                generator = new SimpleModelCheck(transformed, toolPath, option);
                break;
            case SATDCCA:

                generator = new SatDccaGenerator(option, toolPath);
                break;
            case LOADPATHS:
                generator = new LoadPaths(filePath);
                break;
        }

//        //TODO: debug über Ausgabedatei für die einzelnen Pfade!!!
//        //unfortunately we have to have an array of the correct size
//count the number of probabilistic transitions that are really part of the model but not a wraper for parenthesis

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();
        retriever.retrieveNondeterministicAssignments();
        
//        List<NondeterministicAction> actions = NondeterministicAction.getAllActions(retriever.getComponentAssignments(), retriever.getComponentAssignmentID());
//        System.out.println(actions);
//        for (NondeterministicAction act : actions) {
//        	System.out.println(act.getID());
//        }
        
        
        
        List<BigDecimal> probabilities = retriever.getProbabilities();
        List<Integer> correlations = retriever.getCorrelations();
        int arraySize = retriever.getNumProbabilisticAss();
        ProbabilisticAssignment[] probID = retriever.getProbID();
        NondeterministicAssignment[] ndetID = retriever.getNDetID();
//        NondeterministicAction[] nactID = new NondeterministicAction[actions.size()];
//        actions.toArray(nactID);

        BigDecimal[] probs = probabilities.toArray(new BigDecimal[arraySize]);
        int[] probCorrespondingAssId = new int[arraySize];
        correlations.toArray(new Integer[arraySize]);
//
        int[] probChangable = new int[arraySize];
//
        for (int i=0; i < arraySize; i++){
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            //           if(i % 4 < 2)
            probChangable[i] = 1;   // we can change all probabilities
//            else
//                probChangable[i] = 0;
        }
//
        List<List<Integer>> pt = new LinkedList<>();
        //List<int[]> pt = new LinkedList<>();
        // ToDo: nach Tests wieder einfügen!!!
        List<Integer> ndetIDs = new ArrayList<Integer>();
        for (int i = 0; i < ndetID.length; i++) {
        	ndetIDs.add(i);
        }
        
        MonteCarloScheduler scheduler = new MonteCarloScheduler(0.9f, 0.3f, Arrays.asList(ndetID), ndetIDs, transformed);
//        System.out.println(scheduler.toString());
//        Types types = SamlAstHelper.collectAllOfTypes(transformed.getAst(), Declaration.class);
//        List<Declaration> declarations = types.get(Declaration.class);
//        for (Declaration declaration : declarations) {
//            declaration.setNumericState(null);
//        }
//        SimulatorHistory hist = new SimulatorHistory();
//        SimulatorHistoryState state = hist.newState();
//        for (Declaration declaration : declarations) {
//            if (declaration.getRange() instanceof Range) {
//                BigDecimal value = declaration.getNumericValue();
//                state.putStateValue(declaration, value);
//            } else {
//                state.putStateValue(declaration, declaration.getEnumerationValue());
//            }
//        }
//        scheduler.addState(state);
//        System.out.println(scheduler.toString());
//        BigDecimal[] _pt = new BigDecimal[74];//{new BigDecimal(0.9),new BigDecimal(0.1),new BigDecimal(0.9),new BigDecimal(0.1)};
//        for (int i2 = 0; i2 < 74; i2++) {
//        	_pt[i2] = new BigDecimal("0.5");
//        }
        retriever.retrieveProbabilisticAssignments();
        BigDecimal[] _pt = new BigDecimal[retriever.getProbabilities().size()];
        retriever.getProbabilities().toArray(_pt);
        
//        boolean done = false;
        int threads = 4;
        int scale = 1;
        int x = 10;
        int N = 2000 * scale;
        int L = 30 * scale;
        long startTime = System.nanoTime();
        for (int j = 0; j < L; j++) {
        int i1 = 0;
        ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(threads);
        while (i1 < N) {
        	samlSystemJava sim = new samlSystemJava(_pt, scheduler, 99);
//        	BigDecimal val = sim.run(99);
        	
//        	if (val.compareTo(new BigDecimal(0)) > 0) {
////        		done = true;
//        		System.out.println(val.toPlainString());
////        		break;
//        	}
        	
        	executor.submit(sim);
        	i1++;
        }
//        System.out.println(scheduler);
        executor.shutdown();
        try {
			while (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
				System.out.println(executor.getCompletedTaskCount());
			}
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        System.out.println("starting update");
        scheduler.update();
        System.out.println("done updating");
//        System.out.println(scheduler);
        }
        long endTime = System.nanoTime();

        long duration = (endTime - startTime);  //divide by 1000000 to get milliseconds.
        duration /= 1000000; //ms
        float _duration = duration;
        _duration /= 1000; //s
        _duration /= 60; //min
        System.out.println(_duration);
//        System.out.println(scheduler);
//        System.out.println(scheduler.determinise());
//        System.out.println(scheduler.determinise());
//        samlSystemJava sim = new samlSystemJava(_pt, scheduler);
//        System.out.println(sim.run(99));
//	        FileWriter fileWriter;
//			try {
//				fileWriter = new FileWriter("scheduler.txt");
////				fileWriter.write(scheduler.toString());
//				scheduler.toFile(fileWriter);
////				fileWriter.write(scheduler.determinise().toString());
//			    fileWriter.close();
//			} catch (IOException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
        System.out.println("starting determinisation");
			scheduler.determinise();
			System.out.println("done determinisation");
			
			ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(threads);
		    List<Future<BigDecimal>> values = new ArrayList<Future<BigDecimal>>(); 
			for (int i = 0; i < N * 100; i++) {
				samlSystemJava sim = new samlSystemJava(_pt, scheduler, 99);
				values.add(executor.submit(sim));
			}
			executor.shutdown();
			try {
				while (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
					
				}
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			System.out.println("done with final sampling");
			BigDecimal result = BigDecimal.ZERO;
			
			for (Future<BigDecimal> fut : values) {
				try {
					result = result.add(fut.get());
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (ExecutionException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			System.out.println(result.toEngineeringString());
			result = result.divide(new BigDecimal(values.size()));
			
			System.out.println(result.toEngineeringString());
        
        //pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, ndetID, nactID, debug, true);
        
        /*
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                             new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                             new Integer(1) , new Integer(4) , new Integer(1) , new Integer(2) ,
//                             new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                             new Integer(0) , new Integer(2) , new Integer(0) , new Integer(0)));
//
*/
//        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0)));

//        int[] t = {1 , 0 , 0 , 0 ,
//                1 , 0 , 0 , 0 ,
//                1 , 0 , 0 , 0 ,
//                0 , 0 , 0 , 0 ,
//                0 , 0 , 0 , 0 };
//
//        pt.add(t);
//
//
//
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                new Integer(0) , new Integer(0) , new Integer(8) , new Integer(0) ,
//                new Integer(1) , new Integer(5) , new Integer(1) , new Integer(1) ,
//                new Integer(0) , new Integer(2) , new Integer(0) , new Integer(0)));
//        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0)));
//
//        int[] t2 = {1 , 0 , 0 , 0 ,
//                    1 , 0 , 0 , 0 ,
//                    0 , 1 , 0 , 0 ,
//                    1 , 0 , 0 , 0 ,
//                    0 , 1 , 0 , 0 };
//        pt.add(t2);
//
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(3)));
//        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(0) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0)));
//
//        int[] t3 = {1 , 0 , 0 , 0 ,
//                    1 , 0 , 0 , 0 ,
//                    0 , 1 , 0 , 0 ,
//                    1 , 0 , 0 , 0 ,
//                    0 , 1 , 0 , 0 };
//
//        pt.add(t3);
//
//
//        for (int[] p : pt) {
//            p.stream().forEach(s -> System.out.print(s));
//            System.out.println("\n");
//        }
        //        List<List<Integer>> pt = new ArrayList<>();


        //BigDecimal[] p = {new BigDecimal(0.5), new BigDecimal(0.5), new BigDecimal(0.1), new BigDecimal(0.9), new BigDecimal(1)}; // vector with all probabilities from the
        // original model
//
//        int[] pv = {1,1}; // all those indices with probabilities from the

//        int[] pl = {1,1,1,1,0};
//
        double[] pm = new double[arraySize];
        //TODO: beim Erstellen des Modells nur Ass zählen, die später mit optimiert werden sollen
        for(int i = 0; i < arraySize; i++) {
            pm[i] = 0.00001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }

//        System.out.println(MathContext.DECIMAL128.getPrecision());

        Frprmn opti = new Frprmn();

        //Convert pt (List<List<Integer>>) to pt_int (List<int[]>)
        List<int[]> pt_int = new ArrayList<>();
        System.out.println("done");
        return;
       /* for(List<Integer> pt_list: pt){
            int i = 0;
            int[] buffer = new int[pt_list.size()];
            for(Integer val: pt_list){
                buffer[i] = val;
                i++;
            }
            pt_int.add(buffer);
        }

//        System.out.println(pt_int);

//        BigDecimal[] sampled = opti.minimize(probs, pt_int, probCorrespondingAssId);
/*
        for(int i=0; i < sampled.length; i++)
            System.out.println(sampled[i].toString());
        for(int c = 1; c <= 10; c++) {
            System.out.println("RUN: " + c + " *********************");
            BigDecimal sum = new BigDecimal(0);
            List<BigDecimal> props = new LinkedList<>();
            BigDecimal var = new BigDecimal(0);
            int hits = 0;
            for (int i = 0; i < 100000; i++) {
                NpsStateMachine path = new NpsStateMachine(sampled);
                BigDecimal t1 = path.run(100);

                if(i % 10000 == 0)
                    System.out.println(i + ": " + sum.setScale(32, RoundingMode.HALF_EVEN).toString());

                if (t1.compareTo(new BigDecimal(0)) > 0) {
                    hits++;
                }

                sum = sum.add(t1);
                props.add(t1);
            }

            System.out.println("Accumulated Prob: " + sum.setScale(20,RoundingMode.HALF_UP).toString());
            BigDecimal relProp = sum.divide(new BigDecimal(100000)).setScale(32,RoundingMode.HALF_EVEN);
            System.out.println("Relative Prob: " + relProp.toString());
            System.out.println("Hits: " + hits);
            Iterator <BigDecimal>it = props.iterator();
            while( it.hasNext()){
                var = var.add((it.next().subtract(relProp)).pow(2));
            }
            System.out.println("Varianz Sum: " + var.toString());
            System.out.println("Varianz: " + var.divide(new BigDecimal(99999), MathContext.DECIMAL128).toString());
        }

        //        System.out.println("probToID");
//        for(int i=0; i < arraySize; i++)
//            System.out.println(probID[i].toString());
//        //generate new probabilistic distribution

//        Sampler sampler = new Sampler(transformed);
//        ArrayList<Path> sampledPaths = sampler.generateSamplePathS(param_pathLength, param_noSamples);
//
//        BigDecimal probL = new BigDecimal(0);
//        BigDecimal samplingprobSum = new BigDecimal(0);
//        BigDecimal probRatio = new BigDecimal(0);
//        SummaryStatistics stats = new SummaryStatistics();
//
//        for (Path pa : sampledPaths){
////            System.out.println("PathProb: " + pa.getPathProb());
//            probL = probL.add(pa.getPathProb());
//            samplingprobSum = samplingprobSum.add(pa.getSamplingPathProb());
//            probRatio = probRatio.add(pa.getRatioOfProbs());
//        }
//        probRatio = probRatio.divide(new BigDecimal(param_noSamples));
//        BigDecimal variance = new BigDecimal(0);
//
//        for (Path pa : sampledPaths){
//            variance = variance.subtract(probRatio).pow(2);
//        }
//
//        System.out.println("ProbSum: " + probL.toEngineeringString());
//        System.out.println("Sampling Probsum: " + samplingprobSum.toEngineeringString());
//        System.out.println("Ratio Probsum: " + probRatio.toEngineeringString());
//        System.out.println("Prob: " + probL.divide(samplingprobSum, FLOOR).toEngineeringString());
//        System.out.println("Variance: " + variance.toEngineeringString());
//        NormalDistribution nd = new NormalDistribution();
//        BigDecimal sd = BigDecimalUtil.bigSqrt(variance);
//
//        BigDecimal dInterval = sd.divide(new BigDecimal(Math.sqrt((double)param_noSamples)),FLOOR).multiply(new BigDecimal(nd.inverseCumulativeProbability(0.975)));
//        System.out.println("[ " + probRatio.subtract(dInterval).toEngineeringString() + " , " + probRatio.add(dInterval).toEngineeringString() + " ]");
 * */
        
 
    }


    /**
     * generates the desired new sample probabilities, i.e., the probabilities that are used for the sampling step.
     * @param heuristic defines the desired sample heuristic from <code>Heuristics</code>
     */
    private void generateSampleProbs(Heuristics heuristic){
        String sampledProbs  ="";
        ISamplePathGenerator pathGenerator;
        switch (heuristic){
            case SimpleModelCheck: pathGenerator = new SimpleModelCheck(this.activeSamlSystem, sampledProbs, null);
            case FailureBased:
                break;
            case ProbabilityWeighted:
                break;
        }
    }


    private List<List<ProbabilisticAssignments>> retrieveProbabilisticAssignments(SamlSystem transformed){
        //count the number of probabilistic transitions that are really part of the model but not a wraper for parenthesis
        int arraySize = 0;//EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), ProbabilisticAssignmentImpl.class).size();
        int trIdx = 1; // we have to start with one since this is required by the ISTO

        List<ProbabilisticAssignments> tmpProbAsS = EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignments.class);
        List<ProbabilisticAssignment> realProbs = new ArrayList<>();
        List<Integer> correlations = new ArrayList<>();
        List<BigDecimal> probabilities = new ArrayList<>();
        int k  =0;

        //retreieve information on probabilistic assignments from the system model
        for(ProbabilisticAssignments tmpProbA : tmpProbAsS){
            if(!tmpProbA.isIgnored()){// && !ValueParseHelper.getProbabilityValue(tmpProb).equals(new BigDecimal(1))){
                for (ProbabilisticAssignment tmpProb : tmpProbA.getProbabilisticAssignment()) {
                    if(!tmpProb.isIgnored()) {
                        realProbs.add(tmpProb);
                        StringBuffer tmp = new StringBuffer();
                        try {
                            SamlAstHelper.serializeSamlAst(tmpProb, tmp);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        System.out.println("p_" + k + ": " + tmp);
                        correlations.add(trIdx);
                        probabilities.add(ValueParseHelper.getProbabilityValue(tmpProb));
                        arraySize++;
                        k++;
                    }
                }
                trIdx++;
            }
        }

        return new LinkedList<>(new LinkedList<>());
    }
}
//        ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
////        // #############################
//        ISTO.Init(arraySize); // general dimension for the input and
////        // output vectors p, pm, pl, pv and ps
////
//        ISTO.setP(probs); // vector with all probabilities from the original model
//        ISTO.setPv(probCorrespondingAssId);
//        ISTO.setPl(probChangable);
//        ISTO.setPm(pm);
////
////
//        ISTO.setPt(pt);
//        ISTO.setMaxiter(200);
//        ISTO.setepsF(new BigDecimal("1e-1000"));
//        ISTO.checkinput();
//        System.out.println("Start");
//        ISTO.ExcuteCalculation();
//
//        BigDecimal[] ps = ISTO.getPs();
//
//        System.out.println(ISTO.getLog());
//        String test = "";
//
//        for (int i = 0; i < ps.length; ++i) {
//            test += ps[i].doubleValue() + ";";
//            probID[i].setModifiedProbability(ps[i]);
//        }

