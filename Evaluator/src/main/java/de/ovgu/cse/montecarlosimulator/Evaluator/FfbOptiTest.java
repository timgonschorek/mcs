package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.ResultFileWriter;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.apache.commons.cli.CommandLine;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class FfbOptiTest {
    private static  enum EvalMode{
        HEURISTIC
    }
    public static void main(String[] args) {

        String samlFilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\thesisproposal_tests\\ffb_noacc\\ffb_noacc.saml";
        String pathsfilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\thesisproposal_tests\\ffb_noacc\\ffb_noacc.json.paths";
        String outputFilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\thesisproposal_tests\\ffb_noacc\\ffb_noacc.saml.out.csv";

        FfbOptiTest.EvalMode mode = FfbOptiTest.EvalMode.HEURISTIC;

        ISamplePathGenerator generator = null;

        if ( mode.equals(FfbOptiTest.EvalMode.HEURISTIC)) {
            try {
                generator = new LoadPaths(pathsfilePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        SamlSystem activeSamlSystem = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(samlFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);


        ProbabilisticAssignmentRetriever r = new ProbabilisticAssignmentRetriever(transformed);
        r.retrieveProbabilisticAssignments();
        int arraySize = r.getNumProbabilisticAss();
        ArrayList<BigDecimal> pNew = new ArrayList<>();
        for (int i=0; i < arraySize; i++){
            pNew.add(new BigDecimal("0.5"));
        }
// generate the counter example sampling paths
        List<int[]> pt = new LinkedList<int[]>();
        try {
            pt = generator.getSamplePaths(activeSamlSystem, transformed, r.getProbID(), new StringBuilder(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, r.getProbabilities(), relPathWeigth, ptrHighestProbPath);

        IEvaluatorTest test = null;

        if (mode.equals(FfbOptiTest.EvalMode.HEURISTIC)){
            test = new HeuristicEvaluator(r.getCorrelations(), r.getProbabilities(), new LinkedList<Integer>(Arrays.asList(new Integer(3))), pt, relPathWeigth, ptrHighestProbPath[0], "0.0001");
        }

        ResultFileWriter resultFileWriter = new ResultFileWriter(outputFilePath);
        resultFileWriter.writeOutput(genCsvHeader(arraySize));
        test.startTest(resultFileWriter);
    }

    private static String genCsvHeader(int _cntPAs){
        StringBuilder header = new StringBuilder();
        header.append("heuristicFctValue,");
        header.append("pathProb");
        for (int i=0; i<_cntPAs; i++){
            header.append(",");
            header.append("p" + i);
        }
        header.append(System.lineSeparator());
        return header.toString();
    }
}
