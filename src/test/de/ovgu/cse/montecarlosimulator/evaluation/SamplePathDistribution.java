package de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.optimizer.Frprmn;
import de.ovgu.cse.montecarlosimulator.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.sampling.models.compiler.translated.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;

@SuppressWarnings("Duplicates")
public class SamplePathDistribution {
    @Test
    void caldSamplePathDisitrbution() throws IOException, SamlException {
//        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/elbtunnel_fspec.saml";
//        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/FFB.saml";
//        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/nps_3faults.saml";
        String filePath = "C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/nps_3faults.saml";
        SamlSystem activeSamlSystem = null;

        activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        int arraySize = retriever.getNumProbabilisticAss();
        BigDecimal[] probs = retriever.getProbabilities().toArray(new BigDecimal[arraySize]);

//        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/paths_8_1000_z3.elb.json");
//        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/paths_57_1000_mathsat.ffb.json");
        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources//montecarlosimulator/src/test/resources/nps_3faults.paths.json");
//        LoadPaths pathGen = new LoadPaths("C:/Users/Tim Gonschorek/Documents/repos/sources/montecarlosimulator/src/test/resources/nps_3faults.paths.json");
        List<int[]> pt = pathGen.getSamplePaths(activeSamlSystem, transformed, retriever.getProbID(), new StringBuilder(), false);
        BigDecimal[] relPathWeigths = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, probs, relPathWeigths, ptrHighestProbPath);
        Frprmn opti = new Frprmn(pathWeight, relPathWeigths);
        int[] probCorrespondingAssId = new int[arraySize];
        int[] probChangable = new int[arraySize];
        List<Integer> correlations = retriever.getCorrelations();
        for (int i = 0; i < arraySize; i++) {
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            probChangable[i] = 1;   // we can change all probabilities
        }
        BigDecimal[] sampled = opti.minimize(probs, pt, probCorrespondingAssId);
        BigDecimal[] relPathWeigths2 = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath2 = new int[1];
        BigDecimal pathWeight2 = PathHelper.calcProbWeight(pt, sampled, relPathWeigths2, ptrHighestProbPath2);

        System.out.println("Prob: " + pathWeight.setScale(32, RoundingMode.HALF_EVEN).toString() + " - " + pathWeight2.setScale(32, RoundingMode.HALF_EVEN).toString());

        System.out.println("Path\t - old rel weight \t - new rel weight \t - L \t - old path probs \t - new path probs ");

        for (int ptrPath = 0; ptrPath < pt.size(); ptrPath++){
            System.out.println("Path["+ptrPath+"]"
                    + "\t - " + relPathWeigths[ptrPath].setScale(32, RoundingMode.HALF_EVEN).toString()
                    + "\t - " + relPathWeigths2[ptrPath].setScale(32, RoundingMode.HALF_EVEN).toString()
                    + "\t - " + PathHelper.calcPathWeight(pt.get(ptrPath),probs).divide(PathHelper.calcPathWeight(pt.get(ptrPath),sampled),MathContext.DECIMAL32)
                    + "\t - " + PathHelper.calcPathWeight(pt.get(ptrPath),probs).setScale(32, RoundingMode.HALF_DOWN)
                    + "\t - " + PathHelper.calcPathWeight(pt.get(ptrPath),sampled).setScale(32, RoundingMode.HALF_DOWN));
        }
    }
}
