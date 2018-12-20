package de.ovgu.cse.montecarlosimulator.xSparta;

import de.ovgu.cse.montecarlosimulator.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.sampling.NpsSampler.NpsStateMachine;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.eclipse.xtext.xbase.lib.BigDecimalExtensions;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/** Class Evaluator in the xSparta package
 *  \brief Main example class for the calculation of heuristic values and experimental execution of the simulator
 */
public class Evaluator {
    public static void main(String[] args){
        calcHeuristicValues();
    }
    /**
     *
     */
    protected static void calcHeuristicValues(){
        /* TODO:
            - p s aus Modell ziehen
            - p Tilde generieren
            - berechnen
            - simulation anstoßen
         */
        // representation of the saml system as AST structure for applying queries on
        SamlSystem activeSamlSystem = null;
        //translate the system
        String filePath = "src\\test\\resources\\powerSupply_bare2017.saml";

        // execute transformation (you can check this on your own by using export in VECS and choosing SAML as target)
        // in our specific prupose we want to have a system where all failure component elements are substituted by
        // their representation as simple state machine
        // <code>
        // failure diesel_fail
        //	occurs perdemand tr1.Tr1 > 0 probability (p_d_f*dt);
        //	recovers perdemand true probability (p_d_r * dt);
        // endfailure
        // </code>
        // is translated to
        //
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        // get the probabilistic transitions from the model
        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        List<BigDecimal> probabilities = retriever.getProbabilities();
        // we need this array to define which probabilistic transitions define a distributions, i.e. must sum up to one
        List<Integer> correlations = retriever.getCorrelations();

        //
        int arraySize = retriever.getNumProbabilisticAss();
        ProbabilisticAssignment[] probID = retriever.getProbID();

        BigDecimal[] probs = probabilities.toArray(new BigDecimal[arraySize]);
        correlations.toArray(new Integer[arraySize]);

        // define the hazard paths. Later on we will compute them depending on the model. For this steo, however, it is
        // sufficient to rely on a static definition of the paths. These paths are real paths generated from the original
        // model.
        List<int[]> pt = new LinkedList<>();

        int[] path1 = { 1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0};
        int[] path2 = { 1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0};
        int[] path3 = { 1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0,
                        1,0,0,0};
        pt.add(path1);
        pt.add(path2);
        pt.add(path3);


        // your calculation starts here!!!
        // ToDo implement the generation of the "sampled probabilities" according to what you want to analyze
        // eg. if you want to check (p1=0.1 , p2  = 0.9 ==> 1-p1), (p3=0.5 , p4=0.5)
        //                          (p5=0.1 , p6  = 0.9         ), (p7=0.5 , p8=0.5)
        //                          (p9=0.1 , p10 = 0.9         ), (p11=0.5, p12=0.5)
        //                          (p13=0.1, p14 = 0.9         ), (p15=0.5, p16=0.5)
        //                          (p17=0.2, p18 = 0.9 ;p      ), (p19=0.5, p20=0.5)
        // - parentheses tuple corresponding probabilities sum up to one on a transition
        // - it is sufficient if you only sample the values for p1,p5,p9,p13,p17, since the corresponding values are
        //   1-px and all probs from p3,p4,p7,p8,p11,p12,p15,p16,p19,p20 you can simply ignore for our current test!
        // - so, just generate the values in for loops and calculate the heuristic values

        List<BigDecimal[]> sampleProbs = new LinkedList<>();
        double sampleResolution = 10;
        BigDecimal[] tmp = new BigDecimal[20];
        //p1
        for (int p1=1; p1 < sampleResolution; p1++ ){
            tmp = new BigDecimal[20];
            tmp[0] = new BigDecimal((p1/sampleResolution)).round(MathContext.DECIMAL64);
            tmp[1] = new BigDecimal(1-(p1/sampleResolution)).round(MathContext.DECIMAL64);
            tmp[2] = new BigDecimal(0.5);
            tmp[3] = new BigDecimal(0.5);
            //p5
            for (int p5=1; p5 < sampleResolution; p5++ ){
                tmp[4] = new BigDecimal(p5/sampleResolution).round(MathContext.DECIMAL64);
                tmp[5] = new BigDecimal(1-(p5/sampleResolution)).round(MathContext.DECIMAL64);
                tmp[6] = new BigDecimal(0.5);
                tmp[7] = new BigDecimal(0.5);
                //p9
                for(int p9=1; p9 < sampleResolution; p9++ ){
                    tmp[8] = new BigDecimal(p9/sampleResolution).round(MathContext.DECIMAL64);
                    tmp[9] = new BigDecimal(1-(p9/sampleResolution)).round(MathContext.DECIMAL64);
                    tmp[10] = new BigDecimal(0.5);
                    tmp[11] = new BigDecimal(0.5);
                    //p13
                    for(int p13=1; p13 < sampleResolution; p13++ ){
                        tmp[12] = new BigDecimal(p13/sampleResolution).round(MathContext.DECIMAL64);
                        tmp[13] = new BigDecimal(1-(p13/sampleResolution)).round(MathContext.DECIMAL64);
                        tmp[14] = new BigDecimal(0.5);
                        tmp[15] = new BigDecimal(0.5);
                        //p17
                        for(int p17=1; p17 < sampleResolution; p17++ ){
                            tmp[16] = new BigDecimal(p17/sampleResolution).round(MathContext.DECIMAL64);
                            tmp[17] = new BigDecimal(1-(p17/sampleResolution)).round(MathContext.DECIMAL64);
                            tmp[18] = new BigDecimal(0.5);
                            tmp[19] = new BigDecimal(0.5);
                            sampleProbs.add(tmp.clone());
                        }
                    }
                }
            }
        }
        //calculate the value for the heuristic function here
        for (BigDecimal[] p : sampleProbs) {
            System.out.println("heuristic value = " + GoalVarFuncDefinition.funVariance(probs, p, pt).toString());
            sim(p, 100000);
        }
    }

    // start the simulation
    private static void sim(BigDecimal[] sampleProbs, int samples){
        BigDecimal sum = new BigDecimal(0);
        List<BigDecimal> props = new LinkedList<>();
        BigDecimal var = new BigDecimal(0);
        int hits = 0;


        for (int i = 0; i < samples; i++) {
            NpsStateMachine path = new NpsStateMachine(sampleProbs);
            BigDecimal t1 = path.run(100);

            if (t1.compareTo(new BigDecimal(0)) > 0) {
                hits++;
            }

            sum = sum.add(t1);
            props.add(t1);
        }

            System.out.println("Accumulated Prob: " + sum.setScale(20,RoundingMode.HALF_UP).toString());
            BigDecimal relProp = sum.divide(new BigDecimal(samples)).setScale(32,RoundingMode.HALF_EVEN);
            System.out.println("Relative Prob: " + relProp.toString());
            System.out.println("Hits: " + hits);
            Iterator<BigDecimal> it = props.iterator();
            while( it.hasNext()){
                var = var.add((it.next().subtract(relProp)).pow(2));
            }
            System.out.println("Varianz Sum: " + var.toString());
            System.out.println("Varianz: " + var.divide(new BigDecimal(samples), MathContext.DECIMAL128).toString());
    }

}
