package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.Heuristics;
import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SatDccaGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import de.ovgu.cse.montecarlosimulator.sampling.Path;
import de.ovgu.cse.montecarlosimulator.sampling.Sampler;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.InvalidCallbackException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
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
import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.stat.descriptive.SummaryStatistics;
import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static java.math.RoundingMode.FLOOR;


/**
 *
 */
public class MCS {
    public enum PathGenOption{
        MODELCHECK,
        SATDCCA,
        LOADPATHS
    }
    private SamlSystem activeSamlSystem;
    MCS(){
    }

    public void sampleModel(String filePath, StringBuilder debug, PathGenOption pathOption){
        int param_pathLength = 60;
        int param_noSamples = 10000;



        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ISamplePathGenerator generator = new SatDccaGenerator();
        switch(pathOption){
            case MODELCHECK:
                generator = new SimpleModelCheck(transformed);
                break;
            case SATDCCA:
                generator = new SatDccaGenerator();
                break;
            case LOADPATHS:
                generator = new LoadPaths(filePath);
                break;
        }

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
        //TODO: debug über Ausgabedatei für die einzelnen Pfade!!!
        //unfortunately we have to have an array of the correct size
        ProbabilisticAssignment[] probID = realProbs.toArray(new ProbabilisticAssignment[arraySize]);

        System.out.println("<- ProbIDs");

        BigDecimal[] probs = probabilities.toArray(new BigDecimal[arraySize]);
        int[] probCorrespondingAssId = new int[arraySize];correlations.toArray(new Integer[arraySize]);

        int[] probChangable = new int[arraySize];

        for (int i=0; i < arraySize; i++){
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            probChangable[i] = 1;   // we cann change all probabilities
        }

        List<List<Integer>> pt = null;
        pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        for (List<Integer> p : pt) {
            p.stream().forEach(s -> System.out.print(s));
            System.out.println("\n");
        }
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
            pm[i] = 0.000001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }
//        ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
//        // #############################
//        ISTO.Init(arraySize); // general dimension for the input and
//        // output vectors p, pm, pl, pv and ps
//
//        ISTO.setP(probs); // vector with all probabilities from the original model
//        ISTO.setPv(probCorrespondingAssId);
//        ISTO.setPl(probChangable);
//        ISTO.setPm(pm);
//
//
//        ISTO.setPt(pt);
//        ISTO.setMaxiter(20);
//        ISTO.setepsF(1e-200);
//        ISTO.checkinput();
//        System.out.println("Start");
//        ISTO.ExcuteCalculation();
//
//        BigDecimal[] ps = ISTO.getPs();
//
//        String test = "";
//
//        for (int i = 0; i < ps.length; ++i) {
//            test += ps[i].doubleValue() + ";";
//            probID[i].setModifiedProbability(ps[i]);
//        }
//        System.out.println(test);
//
////        System.out.println("probToID");
////        for(int i=0; i < arraySize; i++)
////            System.out.println(probID[i].toString());
////        //generate new probabilistic distribution
//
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
    }


    /**
     * generates the desired new sample probabilities, i.e., the probabilities that are used for the sampling step.
     * @param heuristic defines the desired sample heuristic from <code>Heuristics</code>
     */
    private void generateSampleProbs(Heuristics heuristic){
        String sampledProbs  ="";
        ISamplePathGenerator pathGenerator;
        switch (heuristic){
            case SimpleModelCheck: pathGenerator = new SimpleModelCheck(this.activeSamlSystem);
            case FailureBased:
                break;
            case ProbabilityWeighted:
                break;
        }
    }


}
