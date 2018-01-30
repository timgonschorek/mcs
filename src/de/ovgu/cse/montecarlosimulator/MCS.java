package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.Heuristics;
import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import de.ovgu.cse.montecarlosimulator.sampling.Path;
import de.ovgu.cse.montecarlosimulator.sampling.Sampler;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.language.ValidationException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.InvalidCallbackException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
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


public class MCS {
    private SamlSystem activeSamlSystem;
    MCS(){
    }

    public void sampleModel(String filePath){
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }

        int arraySize = 0;//EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), ProbabilisticAssignmentImpl.class).size();

        List<ProbabilisticAssignment> tmpProbAss = EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), ProbabilisticAssignment.class);
        for(ProbabilisticAssignment tmpProb : tmpProbAss){
            if(!tmpProb.isIgnored()){// && !ValueParseHelper.getProbabilityValue(tmpProb).equals(new BigDecimal(1))){
                arraySize++;
            }
        }

        System.out.println("Prob Count: " + arraySize);
        BigDecimal[] probs = new BigDecimal[arraySize];
        int[] probCorrespondingAssId = new int[arraySize];
        int[] probChangable = new int[arraySize];
        ProbabilisticAssignment[] probID = new ProbabilisticAssignment[arraySize];
        String modelAsJSon = JniAdaptor.getModelAsJsonStringFromSamlSystem(activeSamlSystem, probs, probCorrespondingAssId, probChangable, probID);
//        System.out.println(modelAsJSon);
//
//        System.out.println("probs");
//        for(int i=0; i < arraySize; i++)
//            System.out.println(probs[i].toEngineeringString());
//
//        System.out.println("probCorrespondingAssId");
//        for(int i=0; i < arraySize; i++)
//            System.out.println(probCorrespondingAssId[i]);
//
//        System.out.println("probChangable");
//        for(int i=0; i < arraySize; i++) {
//            System.out.println(probChangable[i]);
//            probChangable[i]=1;
//        }

        BigDecimal[] p = {new BigDecimal(0.5), new BigDecimal(0.5), new BigDecimal(0.1), new BigDecimal(0.9), new BigDecimal(1)}; // vector with all probabilities from the
        // original model
//
        int[] pv = {1,1}; // all those indices with probabilities from the

//        int[] pl = {1,1,1,1,0};
//
        double[] pm = new double[arraySize];
//TODO: beim Erstellen des Modells nur Ass zählen, die später mit optimiert werden sollen
        for(int i = 0; i < arraySize; i++) {
            pm[i] = 0.0000000000001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }
        ImportanceSamplingTransitionOptimizer ISTO = new ImportanceSamplingTransitionOptimizer();
        // #############################
        ISTO.Init(arraySize); // general dimension for the input and
        // output vectors p, pm, pl, pv and ps

        ISTO.setP(probs); // vector with all probabilities from the original model
        ISTO.setPv(pv);//probCorrespondingAssId);
        ISTO.setPl(probChangable);
        ISTO.setPm(pm);
        List<List<Integer>> pt = new ArrayList<List<Integer>>();
        ArrayList<Integer> pt1 = new ArrayList<Integer>();

        pt1.add(0); //models the path to be optimized !take care!!! of the number. The value is the idx of the
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);
        pt1.add(0);

        ArrayList<Integer> pt2 = new ArrayList<Integer>();

        pt2.add(0); //models the path to be optimized !take care!!! of the number. The value is the idx of the
        pt2.add(0);
        pt2.add(0);
        pt2.add(0);
        pt2.add(0);
        pt2.add(0);
        pt2.add(1);
        pt2.add(0);
        pt2.add(0);

        ArrayList<Integer> pt3 = new ArrayList<Integer>();

        pt3.add(0); //models the path to be optimized !take care!!! of the number. The value is the idx of the
        pt3.add(0);
        pt3.add(1);
        pt3.add(0);
        pt3.add(0);
        pt3.add(0);
        pt3.add(0);
        pt3.add(0);
        pt3.add(0);

        ArrayList<Integer> pt4 = new ArrayList<Integer>();

        pt4.add(0); //models the path to be optimized !take care!!! of the number. The value is the idx of the
        pt4.add(0);
        pt4.add(0);
        pt4.add(0);
        pt4.add(0);
        pt4.add(0);
        pt4.add(1);
        pt4.add(0);
        pt4.add(0);

        ArrayList<Integer> pt5 = new ArrayList<Integer>();

        pt5.add(0); //models the path to be optimized !take care!!! of the number. The value is the idx of the
        pt5.add(0);
        pt5.add(0);
        pt5.add(0);
        pt5.add(0);
        pt5.add(0);
        pt5.add(1);
        pt5.add(0);
        pt5.add(0);



        pt.add(pt1);
        pt.add(pt2);
        pt.add(pt3);
        pt.add(pt4);
        pt.add(pt5);

        ISTO.setPt(pt);
        ISTO.setMaxiter(20);
        ISTO.setepsF(1e-200);
        ISTO.checkinput();
        System.out.println("Start");
        ISTO.ExcuteCalculation();

        BigDecimal[] ps = ISTO.getPs();

        String test = "";

        for (int i = 0; i < ps.length; ++i) {
            test += ps[i].doubleValue() + ";";
            probID[i].setModifiedProbability(ps[i]);
        }
        System.out.println(test);

        System.out.println("probToID");
        for(int i=0; i < arraySize; i++)
            System.out.println(probID[i].toString());
        int paths = 1000;
        //generate new probabilistic distribution
        Sampler sampler = new Sampler(activeSamlSystem);
        ArrayList<Path> sampledPaths = sampler.generateSamplePathS(21, paths);

        BigDecimal probL = new BigDecimal(0);
        BigDecimal samplingprobSum = new BigDecimal(0);
        BigDecimal probRatio = new BigDecimal(0);
        SummaryStatistics stats = new SummaryStatistics();

        for (Path pa : sampledPaths){
//            System.out.println("PathProb: " + pa.getPathProb());
            probL = probL.add(pa.getPathProb());
            samplingprobSum = samplingprobSum.add(pa.getSamplingPathProb());
            probRatio = probRatio.add(pa.getRatioOfProbs());
        }
        probRatio = probRatio.divide(new BigDecimal(paths));
        BigDecimal variance = new BigDecimal(0);
        for (Path pa : sampledPaths){
            variance = variance.subtract(probRatio).pow(2);
        }
        System.out.println("ProbSum: " + probL.toEngineeringString());
        System.out.println("Sampling Probsum: " + samplingprobSum.toEngineeringString());
        System.out.println("Ratio Probsum: " + probRatio.toEngineeringString());
        System.out.println("Prob: " + probL.divide(samplingprobSum, FLOOR).toEngineeringString());
        System.out.println("Variance: " + variance.toEngineeringString());
        NormalDistribution nd = new NormalDistribution();
        BigDecimal sd = BigDecimalUtil.bigSqrt(variance);

        BigDecimal dInterval = sd.divide(new BigDecimal(Math.sqrt((double)paths)),FLOOR).multiply(new BigDecimal(nd.inverseCumulativeProbability(0.975)));
        System.out.println("[ " + probRatio.subtract(dInterval).toEngineeringString() + " , " + probRatio.add(dInterval).toEngineeringString() + " ]");
//        Simulator samlSimulator = null;
//        SamlSystem system;
//        system = new SamlSystem(activeSamlSystem);
//        System.out.println(EcoreUtil2.getAllContentsOfType(system.getAst(), ProbabilisticAssignment.class).size());
//        System.out.println(EcoreUtil2.getAllContentsOfType(system.getAst(), NextStateAssignment.class).size());
//        for(NextStateAssignment pa : EcoreUtil2.getAllContentsOfType(system.getAst(), NextStateAssignment.class))
//            if(EcoreUtil2.getAllContentsOfType(pa, NondeterministicAssignment.class).size() > 0)
//                System.out.println("ERROR!");

    }


    /**
     * Ablauf des Programms:
     * - Datei parsen und übersetzen
     * - von hier aus das OptiTool mit JSON-String starten
     * - bei der Übersetzung der Probassignemnts aufpassen und doppelte vorkommen filtern
     * - beim Erstellen des JSon Strings gleich die für die Optimierung notwendigen p-Vectoren erstellen und ID für die einzelnen ProbAss vergeben
     * - => Anzahl der Probs auf den Pfaden bestimmen und Optimierung anwerfen
     * - die Datei dann an das Opti-Tool übergeben
     * - sobald wir die neuen Pfad haben, wird das Modell gesampelt ==> Anbindung des "normalen ModelChecking tools" + Anbindung des optiizer-basierten Werkzeugs
     * - für die statistische Auswertung nutzen wir java-Statistik-Bibliotheken
     *
     * @return
     */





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
