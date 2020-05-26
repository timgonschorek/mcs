<<<<<<< HEAD
package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.vecs.saml.SamlSystem;
import org.apache.commons.cli.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Evaluator {
    private static  enum EvalMode{
        HEURISTIC
    }
//TODO: das ganze Wkgeraffel in extra Klasse schieben
    public static void main(String[] args) {
        CommandLine cmd = parseInput(args);

        String samlFilePath = cmd.getOptionValue("file");
        String pathsfilePath = cmd.getOptionValue("paths");
        String outputFilePath = cmd.getOptionValue("outFile");

        EvalMode mode = null;
        try {
            mode = EvalMode.valueOf(cmd.getOptionValue("mode"));
        }catch(IllegalArgumentException e){
            System.err.println("Wrong evaluation mode passed! (" + cmd.getOptionValue("mode") +")");
        }

        ISamplePathGenerator generator = null;

        if ( mode.equals(EvalMode.HEURISTIC)) {
            try {
                generator = new LoadPaths(pathsfilePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        SamlSystem activeSamlSystem = null;
        SamlSystem transformed = null;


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
        StringBuilder out = new StringBuilder(genCsvHeader(arraySize));

        if (mode.equals(EvalMode.HEURISTIC)){
            test = new HeuristicEvaluator(r.getCorrelations(), r.getProbabilities(), pt, relPathWeigth, ptrHighestProbPath[0], cmd.getOptionValue("resolution"));
        }

        BufferedWriter bufferedWriter = null;
        try {
            bufferedWriter = new BufferedWriter(new FileWriter(outputFilePath, false));
        } catch (IOException e) {
            e.printStackTrace();
        }

        test.startTest(bufferedWriter);
            //ResultFileWriter.writeOutput(bufferedWriter, outputFilePath);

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

    /**
     *  This option is responsible for parsing all command line inputs. It provides the following parameters:
     *   - f (file): path to saml file representing the evaluation model
     * @param args
     * @return
     */
    private static CommandLine parseInput(String[] args) {
        Options options = new Options();

        Option evalType = new Option("m", "mode", true, "evaluation mode {heuristic,...}");
        evalType.setRequired(true);
        options.addOption(evalType);

        Option filePath = new Option("f", "file", true, "saml file containing model");
        filePath.setRequired(true);
        options.addOption(filePath);

        Option pathsfilePath = new Option("p", "paths", true, "path to file containing training paths");
        pathsfilePath.setRequired(false);
        options.addOption(pathsfilePath);

        Option outFile = new Option("o", "outFile", true, "csv file for saving simulation results");
        outFile.setRequired(true);
        options.addOption(outFile);

        Option resolution = new Option("r", "resolution", true, "resolution of the sample probs");
        resolution.setRequired(false);
        options.addOption(resolution);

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
=======
package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.res.heuristics.path.ISamplePathGenerator;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.LoadPaths;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.apache.commons.cli.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Evaluator {
    private static  enum EvalMode{
        HEURISTIC
    }
//TODO: das ganze Wkgeraffel in extra Klasse schieben
    public static void main(String[] args) {
        CommandLine cmd = parseInput(args);

        String samlFilePath = cmd.getOptionValue("file");
        String pathsfilePath = cmd.getOptionValue("paths");
        String outputFilePath = cmd.getOptionValue("outFile");

        EvalMode mode = null;
        try {
            mode = EvalMode.valueOf(cmd.getOptionValue("mode"));
        }catch(IllegalArgumentException e){
            System.err.println("Wrong evaluation mode passed! (" + cmd.getOptionValue("mode") +")");
        }

        ISamplePathGenerator generator = null;

        if ( mode.equals(EvalMode.HEURISTIC)) {
            try {
                generator = new LoadPaths(pathsfilePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        SamlSystem activeSamlSystem = null;
        SamlSystem transformed = null;
        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(samlFilePath);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }
        transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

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
        StringBuilder out = new StringBuilder(genCsvHeader(arraySize));

        if (mode.equals(EvalMode.HEURISTIC)){
            test = new HeuristicEvaluator(r.getCorrelations(), r.getProbabilities(), pt, relPathWeigth, ptrHighestProbPath[0], cmd.getOptionValue("resolution"));
        }

        BufferedWriter bufferedWriter = null;
        try {
            bufferedWriter = new BufferedWriter(new FileWriter(outputFilePath, false));
        } catch (IOException e) {
            e.printStackTrace();
        }

        test.startTest(bufferedWriter);
            //ResultFileWriter.writeOutput(bufferedWriter, outputFilePath);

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

    /**
     *  This option is responsible for parsing all command line inputs. It provides the following parameters:
     *   - f (file): path to saml file representing the evaluation model
     * @param args
     * @return
     */
    private static CommandLine parseInput(String[] args) {
        Options options = new Options();

        Option evalType = new Option("m", "mode", true, "evaluation mode {heuristic,...}");
        evalType.setRequired(true);
        options.addOption(evalType);

        Option filePath = new Option("f", "file", true, "saml file containing model");
        filePath.setRequired(true);
        options.addOption(filePath);

        Option pathsfilePath = new Option("p", "paths", true, "path to file containing training paths");
        pathsfilePath.setRequired(false);
        options.addOption(pathsfilePath);

        Option outFile = new Option("o", "outFile", true, "csv file for saving simulation results");
        outFile.setRequired(true);
        options.addOption(outFile);

        Option resolution = new Option("r", "resolution", true, "resolution of the sample probs");
        resolution.setRequired(false);
        options.addOption(resolution);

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
>>>>>>> refs/remotes/origin/develop
