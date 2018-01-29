package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.heuristics.Heuristics;
import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.SimpleModelCheck;
import de.ovgu.cse.montecarlosimulator.optimizer.ImportanceSamplingTransitionOptimizer;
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
import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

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
//        for(int i=0; i < 6; i++)
//            System.out.println(probs[i].toEngineeringString());
//
//        System.out.println("probCorrespondingAssId");
//        for(int i=0; i < 6; i++)
//            System.out.println(probCorrespondingAssId[i]);
//
//        System.out.println("probChangable");
//        for(int i=0; i < 6; i++) {
//            System.out.println(probChangable[i]);
//            probChangable[i]=1;
//        }

//        BigDecimal[] p = {new BigDecimal(0.5), new BigDecimal(0.5), new BigDecimal(0.1), new BigDecimal(0.9), new BigDecimal(1)}; // vector with all probabilities from the
//        // original model
//
        int[] pv = {1,1,2,2}; // all those indices with probabilities from the

//        int[] pl = {1,1,1,1,0};
//
        double[] pm = new double[4];
//TODO: beim Erstellen des Modells nur Ass zählen, die später mit optimiert werden sollen
        for(int i = 0; i < 4; i++) {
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
        pt1.add(2);
        pt1.add(2);


        pt.add(pt1);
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
        for(int i=0; i < 4; i++)
            System.out.println(probID[i].toString());

        //generate new probabilistic distribution

        Simulator samlSimulator = null;
        SamlSystem system;
        system = new SamlSystem(activeSamlSystem);
        System.out.println(EcoreUtil2.getAllContentsOfType(system.getAst(), ProbabilisticAssignment.class).size());
        System.out.println(EcoreUtil2.getAllContentsOfType(system.getAst(), NextStateAssignment.class).size());
        for(NextStateAssignment pa : EcoreUtil2.getAllContentsOfType(system.getAst(), NextStateAssignment.class))
            if(EcoreUtil2.getAllContentsOfType(pa, NondeterministicAssignment.class).size() > 0)
                System.out.println("ERROR!");
        try {
            samlSimulator = new InterpretedSimulator(system);
        } catch (ValidationException e) {
            e.printStackTrace();
        }
        DecisionStrategy strategy = new RandomDecisionStrategy();
        samlSimulator.setDecisionStrategy(strategy);
        samlSimulator.getCurrentState()
                .setInteractionPoint(true);
        for (int i=0; i <40; i++) {
            Decision decision = samlSimulator.getDecisionStrategy()
                    .makeDecision(samlSimulator.getActiveUpdates());


            try {
                samlSimulator.next(decision);
            } catch (IncompleteDecisionException e) {
                e.printStackTrace();
            }
            System.out.println(samlSimulator.getCurrentState());

        }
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
