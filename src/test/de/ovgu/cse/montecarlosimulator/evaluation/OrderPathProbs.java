package de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

public class OrderPathProbs {

    @Test
    public void compareProbs() throws IOException {
        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/elbtunnel_fspec.saml";
//        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/FFB.saml";
//        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/powerSupply_bare2017_noRec.saml";
        SamlSystem activeSamlSystem = null;

        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        int arraySize = retriever.getNumProbabilisticAss();
        BigDecimal[] probs = retriever.getProbabilities().toArray(new BigDecimal[arraySize]);

        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/paths_8_1000_z3.elb.json");
//        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/paths_57_1000_mathsat.ffb.json");
//        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/paths_8_1000_z3_nps.json");
        List<int[]> ret = pathGen.getSamplePaths(activeSamlSystem, transformed, retriever.getProbID(), new StringBuilder(), false);

        List<BigDecimal> pathProbs = new LinkedList<>();

        boolean found = false;
        for (int[] path : ret){
            BigDecimal p = PathHelper.calcPathWeight(path, probs);
            ListIterator<BigDecimal> it = pathProbs.listIterator();
            while (it.hasNext()){
                if(it.next().compareTo(p) < 1){
                    pathProbs.add(it.nextIndex()-1, p);
                    found = true;
                    break;
                }
            }
            if(!found) {
                it.add(p);
            }
            found = false;
        }
        int no = 0;
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal p : pathProbs){
            System.out.println(p.setScale(8192, RoundingMode.HALF_EVEN).toEngineeringString());
            sum = sum.add(p);
            no++;
        }
        System.out.println("\n\r");
        System.out.println(sum.setScale(8192, RoundingMode.HALF_EVEN).toEngineeringString());
        System.out.print("Number:" + no);
    }
}
