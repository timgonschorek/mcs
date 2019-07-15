package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.optimizer.GoalVarFuncDefinition;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.ResultFileWriter;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.apache.commons.cli.*;
import org.eclipse.xtext.common.types.access.binary.asm.BinaryGenericTypeSignature;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class Evaluator {

    public static void main(String[] args) {
        String samlFilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\ffb\\1.0saml_funkfahrbetrieb\\FFB.saml";
        String pathsfilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\ffb\\1.0saml_funkfahrbetrieb\\FFB.saml.json.paths";
        String outputFilePath = "C:\\Users\\Tim Gonschorek\\Desktop\\ffb\\1.0saml_funkfahrbetrieb\\FFB.saml.heuristic.csv";
        ISamplePathGenerator generator = null;
        try {
            generator = new LoadPaths(pathsfilePath);
        } catch (IOException e) {
            e.printStackTrace();
        }

        SamlSystem activeSamlSystem = null;
        SamlSystem transformed = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(samlFilePath);
            transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed    );
        retriever.retrieveProbabilisticAssignments();

        int arraySize = retriever.getNumProbabilisticAss();
        BigDecimal[] probs = retriever.getProbabilities().toArray(new BigDecimal[arraySize]);
        List<Integer> correlations = retriever.getCorrelations();
        ProbabilisticAssignment[] probID = retriever.getProbID();
//TODO: convert the List<Integer> implementation to int[]
        int[] probCorrespondingAssId = new int[arraySize];
        int[] probChangable = new int[arraySize];
        for (int i = 0; i < arraySize; i++) {
            probCorrespondingAssId[i] = correlations.get(i).intValue();
            probChangable[i] = 1;   // we can change all probabilities
        }
        double[] pm = new double[arraySize];
        for (int i = 0; i < arraySize; i++) {
            pm[i] = 0.000000001;
        }
// generate the counter example sampling paths
        List<int[]> pt = new LinkedList<int[]>();
        try {
            pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, new StringBuilder(), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BigDecimal[] relPathWeigth = new BigDecimal[pt.size()];
        int[] ptrHighestProbPath = new int[1];
        BigDecimal pathWeight = PathHelper.calcProbWeight(pt, probs, relPathWeigth, ptrHighestProbPath);

        int ptrDistMap = 1;
        int ptrLastNewDist = 0;
        List<List<BigDecimal>> permuter = new LinkedList<>();
        List<List<BigDecimal>> permuterTmp = new LinkedList<>();

        while(ptrDistMap < probCorrespondingAssId.length){
            if(probCorrespondingAssId[ptrDistMap] > probCorrespondingAssId[ptrDistMap-1]){
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                for (int i = 0; i < noProbs; i++){
                    tmpProbs[i] = new BigDecimal("0.1");
                }
                while(incrementProbArray(tmpProbs)){
                    permuter.add(new LinkedList<BigDecimal>(Arrays.asList(tmpProbs)));
                }
                ptrLastNewDist = ptrDistMap;
                break;
            }
            ptrDistMap++;
        }

        ptrDistMap++;
        while(ptrDistMap < probCorrespondingAssId.length){
            if(probCorrespondingAssId[ptrDistMap] > probCorrespondingAssId[ptrDistMap-1] || ptrDistMap + 1 == probCorrespondingAssId.length){
                if(ptrDistMap + 1 == probCorrespondingAssId.length){
                    ptrDistMap++;
                }
                int noProbs = ptrDistMap - ptrLastNewDist;
                BigDecimal[] tmpProbs = new BigDecimal[noProbs];
                for (int i = 0; i < noProbs; i++){
                    tmpProbs[i] = new BigDecimal("0.1");
                }
                while(incrementProbArray(tmpProbs)){
                    for (List<BigDecimal> probVector : permuter){
                        List<BigDecimal> tmpProbList = new LinkedList<BigDecimal>(probVector);
                        tmpProbList.addAll(Arrays.asList(tmpProbs));
                        permuterTmp.add(tmpProbList);
                    }
                }
                ptrLastNewDist = ptrDistMap;
                permuter.clear();
                permuter.addAll(permuterTmp);
                permuterTmp.clear();
            }
            ptrDistMap++;
        }
        StringBuilder out = new StringBuilder();
        int it = 0;
        for (List<BigDecimal> it1 : permuter){
            System.out.print(it++ + ": [");
            BigDecimal varFctVal = GoalVarFuncDefinition.funVariance(probs, it1.toArray(new BigDecimal[it1.size()]), pt, relPathWeigth);
            out.append(varFctVal.setScale(32, RoundingMode.HALF_EVEN).toEngineeringString());
            for (BigDecimal it2 : it1){
                System.out.print(it2.toEngineeringString() + " ; ");
                out.append(";").append(it2.toEngineeringString());
            }
            out.append(System.lineSeparator());
            System.out.print(varFctVal.toEngineeringString());

            System.out.print("]\n");
        }
        try {
            ResultFileWriter.writeOutput(out, outputFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected static boolean incrementProbArray(BigDecimal[] _probArray){
        BigDecimal max = BigDecimal.ONE.subtract(new BigDecimal("0.1").multiply(new BigDecimal(_probArray.length-1)));

        int ptrArray = _probArray.length-1;
        do {
            if(ptrArray < 0){
                return false;
            }
            if (_probArray[ptrArray].compareTo(max) <= 0){
                _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal("0.1"));
            }else{
                _probArray[ptrArray] = new BigDecimal("0.1");
                ptrArray = ptrArray - 1;
                if(ptrArray < 0){
                    return false;
                }
                _probArray[ptrArray] = _probArray[ptrArray].add(new BigDecimal("0.1"));
            }
        }while(sumProbArray(_probArray, 0).compareTo(new BigDecimal("1")) > 0);
        _probArray[_probArray.length - 1] = new BigDecimal("1").subtract(sumProbArray(_probArray, 1));
        return true;
    }

    private static BigDecimal sumProbArray(BigDecimal[] _probArray, int _tailOffset){
        BigDecimal sum = BigDecimal.ZERO;
        for(int i = 0; i < _probArray.length -_tailOffset; i++){
            sum = sum.add(_probArray[i]);
        }
        return sum;
    }

    /**
     *  This option is responsible for parsing all command line inputs. It provides the following parameters:
     *   - f (file): path to saml file representing the evaluation model
     * @param args
     * @return
     */
    private static CommandLine parseInput(String[] args) {
        Options options = new Options();

        Option filePath = new Option("f", "file", true, "saml file containing model");
        filePath.setRequired(true);
        options.addOption(filePath);

        Option pathsfilePath = new Option("p", "paths", true, "path to file containing training paths");
        pathsfilePath.setRequired(false);
        options.addOption(pathsfilePath);

        Option pathLength = new Option("l", "length", true, "maximum length of a simulation trace");
        pathLength.setRequired(true);
        options.addOption(pathLength);

        Option sampleSize = new Option("s", "samples", true, "no of samples per run");
        sampleSize.setRequired(true);
        options.addOption(sampleSize);

        Option noRuns = new Option("r", "runs", true, "no of runs ");
        noRuns.setRequired(true);
        options.addOption(noRuns);

        Option outFile = new Option("o", "outFile", true, "csv file for saving simulation results");
        outFile.setRequired(true);
        options.addOption(outFile);

        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            return parser.parse(options, args);
        } catch (ParseException e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
            formatter.printHelp("utility-name", options);

            System.exit(1);
            return null;
        }
    }
}
