package de.ovgu.cse.montecarlosimulator.optimizer;

import de.ovgu.cse.montecarlosimulator.ProbabilisticAssignmentRetriever;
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
        List<List<Integer>> pt = new LinkedList<>();
        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(2)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(3)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(4)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1) ,
                new Integer(1) , new Integer(0)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1) ,
                new Integer(1) , new Integer(1)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1) ,
                new Integer(1) , new Integer(2)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1) ,
                new Integer(1) , new Integer(3)));

        pt.add(Arrays.asList(   new Integer(1) , new Integer(0) ,
                new Integer(1) , new Integer(1) ,
                new Integer(1) , new Integer(4)));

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

        Arrays.stream(sampled).forEach(p -> System.out.println(p.toString().concat("\n")));

        BigDecimal[] p = new BigDecimal[6];
        p[0] = new BigDecimal("0.717");
        p[1] = new BigDecimal("0.283");
        p[2] = new BigDecimal("0.648");
        p[3] = new BigDecimal("0.352");
        p[4] = new BigDecimal("0.2");
        p[5] = new BigDecimal("0.8");


        int samples = 10000;
        BigDecimal sum = new BigDecimal(0);
        List<SamplingResult> props = new LinkedList<>();
        BigDecimal var = new BigDecimal(0);
        int hits = 0;
        List<int[][]> paths = new LinkedList<>();
        int[]counts = new int[100];
        BigDecimal[] probabs = new BigDecimal[100];
        for (int i = 0; i < samples; i++) {
            NpsTwo path = new NpsTwo(p);
            if(i % 1000 == 0)
                System.out.println(i);

            SamplingResult result = path.run(8);

            if (result.getProbRatio().compareTo(new BigDecimal(0)) > 0) {
                hits++;
                addPath(path.getPath(),paths, path.getLengthOfPath(),counts, probabs, result.getProb());
            }



            sum = sum.add(result.getProbRatio());
            props.add(result);
        }
        System.out.println(paths.size());

        for (int j=0; j<20; j++){
            try {
                System.out.println(counts[j] + " : " + probabs[j].toString());
            }catch(NullPointerException e){
                break;
            }
        }
        for(int[][]pp : paths){
            System.out.println("*** New Path ***");
            for(int k=0; k < 9; k++) {
                System.out.println(k + ";" + pp[0][k] + ";" + pp[1][k] + ";" + pp[2][k] + ";" + pp[3][k] + ";" + pp[4][k] + ";" + pp[5][k] + ";" + pp[6][k] + ";" + pp[7][k] + ";" + pp[8][k] + ";" + pp[9][k] + ";" + pp[10][k]);
            }
        }

        System.out.println("Accumulated Prob: " + sum.setScale(20,RoundingMode.HALF_UP).toString());
        BigDecimal relProp = sum.divide(new BigDecimal(samples));//.setScale(32,RoundingMode.HALF_EVEN);
        System.out.println("Relative Prob: " + relProp.toString());
        System.out.println("Hits: " + hits);
        Iterator<SamplingResult> it = props.iterator();
        while( it.hasNext()){
            var = var.add((it.next().getProb().subtract(relProp).pow(2)));
        }
        System.out.println("Varianz Sum: " + var.toString());
        System.out.println("Varianz: " + var.divide(new BigDecimal(samples), MathContext.DECIMAL128).toString());
        BigDecimal variance = var.divide(new BigDecimal(samples), MathContext.DECIMAL128);
        NormalDistribution nd = new NormalDistribution();
        BigDecimal sd = BigDecimalUtil.bigSqrt(variance.abs());

        BigDecimal dInterval = sd.divide(new BigDecimal("100"),FLOOR).multiply(new BigDecimal(nd.inverseCumulativeProbability(0.975)));
//        BigDecimal dInterval = sd.divide(new BigDecimal(Math.sqrt((double)316.227)),FLOOR).multiply(new BigDecimal(nd.inverseCumulativeProbability(0.975)));
        System.out.println("[ " + relProp.subtract(dInterval).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + " , " + relProp.add(dInterval).setScale(32, RoundingMode.HALF_DOWN).toEngineeringString() + " ]");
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