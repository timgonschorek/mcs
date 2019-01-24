package de.ovgu.cse.montecarlosimulator.optimizer;

import de.ovgu.cse.montecarlosimulator.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.NpsTwo;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.apache.commons.math3.distribution.NormalDistribution;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

import static java.math.RoundingMode.FLOOR;
import static org.junit.jupiter.api.Assertions.*;

class FrprmnTest {

    @org.junit.jupiter.api.Test
    void minimize() {
        StringBuilder debug = new StringBuilder();
        String filePath = "src/test/resources/nps_3faults.saml";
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
        LoadPaths generator = null;
        try {
            generator = new LoadPaths("src/test/resources/nps_3faults.paths");
        } catch (IOException e) {
            e.printStackTrace();
        }
        List<int[]> pt = null;
        try {
            pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);
        } catch (IOException e) {
            e.printStackTrace();
        }


        double[] pm = new double[arraySize];
        //TODO: beim Erstellen des Modells nur Ass zählen, die später mit optimiert werden sollen
        for(int i = 0; i < arraySize; i++) {
            pm[i] = 0.00001; // airbag
            // pm[i] = 0.00000001; // elbtunnel
        }

        Frprmn opti = new Frprmn();


 //       System.out.println(pt_int);

        BigDecimal[] sampled = opti.minimize(probs, pt, probCorrespondingAssId);

        Arrays.stream(sampled).forEach(p -> System.out.println(p.toString().concat("\n")));

    }

    static boolean addPath(int[][] p, List<int[][]> paths, int l, int[] counts, BigDecimal[] probs, BigDecimal pr){
        int ptr = 0;

        if(paths.isEmpty()) {
            counts[ptr] = 1;
            probs[ptr] = pr;
            paths.add(p);
            return true;
        }
        boolean diff = true;
        for(int[][] path : paths){
            if(!diff) {
                counts[ptr-1] = counts[ptr-1] + 1;
                return true;
            }
            diff = false;
            for (int i=0; i < 11; i++){
                for (int j =0; j <= l; j++){
//                    System.out.println(p[i][j] + "  :  " + path[i][j]);
                    if(p[i][j] != path[i][j]){
                        diff = true;
                        break;
                    }
                }
                if(diff) {
                    break;
                }
            }
            ptr++;
        }
        if(!diff) {
            counts[ptr-1] = counts[ptr-1] + 1;
            return true;
        }
        counts[ptr] = 1;
        probs[ptr] = pr;
        paths.add(p);
        return false;
    }


}