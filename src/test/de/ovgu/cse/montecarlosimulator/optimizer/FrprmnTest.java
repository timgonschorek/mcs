package de.ovgu.cse.montecarlosimulator.optimizer;

import de.ovgu.cse.montecarlosimulator.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FrprmnTest {

    @org.junit.jupiter.api.Test
    void minimize() {

        String filePath = "src/test/resources/powerSupply_bare2017.saml";
        SamlSystem activeSamlSystem = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);


        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        List<BigDecimal> probabilities = retriever.getProbabilities();
        List<Integer> correlations = retriever.getCorrelations();
        int arraySize = retriever.getNumProbabilisticAss();
        ProbabilisticAssignment[] probID = retriever.getProbID();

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
//        pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        /*
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                             new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                             new Integer(1) , new Integer(4) , new Integer(1) , new Integer(2) ,
//                             new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                             new Integer(0) , new Integer(2) , new Integer(0) , new Integer(0)));
//
*/
        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0)));
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                new Integer(0) , new Integer(0) , new Integer(8) , new Integer(0) ,
//                new Integer(1) , new Integer(5) , new Integer(1) , new Integer(1) ,
//                new Integer(0) , new Integer(2) , new Integer(0) , new Integer(0)));
        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0)));
//        pt.add(Arrays.asList(new Integer(1) , new Integer(1) , new Integer(1) , new Integer(5) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(4) ,
//                new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                new Integer(0) , new Integer(8) , new Integer(0) , new Integer(0) ,
//                new Integer(1) , new Integer(1) , new Integer(1) , new Integer(3)));
        pt.add(Arrays.asList(new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0) ,
                new Integer(0) , new Integer(1) , new Integer(0) , new Integer(0) ,
                new Integer(1) , new Integer(0) , new Integer(0) , new Integer(0)));

        double[] pm = new double[arraySize];
        //TODO: beim Erstellen des Modells nur Ass zählen, die später mit optimiert werden sollen
        for(int i = 0; i < arraySize; i++) {
            pm[i] = 0.00001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }

        Frprmn opti = new Frprmn();

        //Convert pt (List<List<Integer>>) to pt_int (List<int[]>)
        List<int[]> pt_int = new ArrayList<>();
        for(List<Integer> pt_list: pt){
            int i = 0;
            int[] buffer = new int[pt_list.size()];
            for(Integer val: pt_list){
                buffer[i] = val;
                i++;
            }
            pt_int.add(buffer);
        }

 //       System.out.println(pt_int);

        BigDecimal[] sampled = opti.minimize(probs, pt_int, probCorrespondingAssId);

        Arrays.stream(sampled).forEach(p -> p.toString().concat("\n"));

    }
}