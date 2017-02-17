package de.ovgu.cse.montecarlosimulator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.PosixParser;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

public class MonteCarloCMD {

    private static final String OPTION_HELP        = "h";
    private static final String OPTION_FILE        = "f";
    private static final String OPTION_ENABLE_GEN  = "g";
    private static final String OPTION_DISABLE_OPT = "d";
    private static final String OPTION_HP_LENGTH   = "l";
    private static final String OPTION_RUNS        = "r";
    private static final String OPTION_LOG         = "o";
    private static final String OPTION_HP_AMOUNT   = "n";
    private static final String OPTION_CONFIDENCE  = "c";
    private static final String OPTION_PATHS       = "p";
    private static final String OPTION_PATH        = "generate";
    private static final String OPTION_HAZARD      = "z";
    private static final String OPTION_MOD_PROB    = "m";
    private static final String OPTION_CE          = "ce";

    final CommandLineParser     cmdParser          = new PosixParser();
    final Options               options;
    String                      samlFile, logFile;
    int                         length, maxHPAmount;
    double                      confidence;
    boolean                     optimize, enableGen, paths, path;
    List<Integer>               runs               = new ArrayList<>();
    List<List<Integer>>         hazards;
    List<File>                  counterexamplePaths;
    Double[]                    modifiedProbabilites;

    public MonteCarloCMD(Options options) {
        this.options = options;
    }

    public void run(String... args) {
        try {
            final CommandLine cmdLine = cmdParser.parse(options, args);
            if (cmdLine.hasOption("h")) {
                printHelp();
            }
            inputToProperties(cmdLine);
            createLogFile();
            simulate();

        } catch (ParseException ex) {
            System.err.println(String.format("Couldn't parse command line input! %s", ex.getMessage()));
            printHelp();
        } catch (IOException e) {
            System.err.println("Couldn't create log file!");
            e.printStackTrace();
        }
    }

    private void inputToProperties(CommandLine cmdLine) throws ParseException {
        this.samlFile = cmdLine.getOptionValue(OPTION_FILE);
        this.length = (cmdLine.getOptionValue(OPTION_HP_LENGTH) == null) ? 50
                : ((Number) cmdLine.getParsedOptionValue(OPTION_HP_LENGTH)).intValue();
        this.optimize = !cmdLine.hasOption(OPTION_DISABLE_OPT);
        this.enableGen = cmdLine.hasOption(OPTION_ENABLE_GEN);
        this.path = cmdLine.hasOption(OPTION_PATH);
        this.paths = cmdLine.hasOption(OPTION_PATHS);
        if (cmdLine.getOptionValue(OPTION_RUNS) == null) {
            runs.add(100);
        } else {
            for (String run : cmdLine.getOptionValues(OPTION_RUNS)) {
                runs.add(Integer.parseInt(run));
                System.out.println(Integer.parseInt(run));
            }
        }
        if (cmdLine.getOptionValue(OPTION_CE) == null) {
            counterexamplePaths = Collections.emptyList();
        } else {
            for (String pathFile : cmdLine.getOptionValues(OPTION_CE)) {
                counterexamplePaths.add(new File(pathFile));
            }
        }

        this.maxHPAmount = (cmdLine.getOptionValue(OPTION_HP_AMOUNT) == null) ? 50
                : ((Number) cmdLine.getParsedOptionValue(OPTION_HP_AMOUNT)).intValue();
        this.logFile = cmdLine.getOptionValue(OPTION_LOG, "output.txt");
        this.confidence = (cmdLine.getOptionValue(OPTION_CONFIDENCE) == null) ? 0.99
                : ((Number) cmdLine.getParsedOptionValue(OPTION_CONFIDENCE)).doubleValue();
        if (cmdLine.hasOption(OPTION_HAZARD)) {
            hazards = collectHazards(cmdLine.getOptionValue(OPTION_HAZARD));
        }
        if (cmdLine.hasOption(OPTION_MOD_PROB)) {
            modifiedProbabilites = collectModifiedProbabilities(cmdLine.getOptionValue(OPTION_MOD_PROB));
        }
    }

    private void createLogFile() throws IOException {
        FileWriter writer = new FileWriter(logFile);
        writer.write("");
        writer.close();
    }

    private void logResults(List<SimulationResult> results, long time) throws IOException {
        FileWriter writer = new FileWriter(logFile, true);
        for (SimulationResult result : results) {
            writer.write(String.format("TIME: %d%n", time));
            writer.write(result.toString());
            writer.write(String.format("%nENDRESULT %n"));
        }
        writer.write(String.format("ENDRUN %n"));
        writer.close();
    }

    private void logResults(OptimizationResult result, long time) throws IOException {
        FileWriter writer = new FileWriter(logFile, true);
        for (List<Integer> resultRow : result.getPT()) {
            for (Integer resultEntry : resultRow) {
                writer.write(resultEntry + " ");
            }
            writer.write(System.lineSeparator());
        }

        writer.close();
    }

    private void printHelp() {
        HelpFormatter formatter = new HelpFormatter();
        formatter.printHelp("help", options);
    }

    private void simulate() {
        for (int run : runs) {
            MontecarloSimulation mcs;
            try {
                long millis = System.currentTimeMillis();

                mcs = new MontecarloSimulation.Builder(samlFile).setSimulationLength(run)
                        .setPathLength(length)
                        .setMaxHazardPathAmount(maxHPAmount)
                        .setOptimize(optimize)
                        .setGeneratedProbRun(enableGen)
                        .setPathLogging(paths)
                        .setHazardPaths(hazards)
                        .setConfidenceQuality(confidence)
                        .setModifiedProbabilities(modifiedProbabilites)
                        .build();

                if (path) {
                    long time = System.currentTimeMillis() - millis;
                    logResults(mcs.getOptimizationResult(), time);
                    SamlLogger.ALL.info("HAZARD PATH GENERATION: " + time);
                } else {
                    millis = System.currentTimeMillis();
                    List<SimulationResult> results = mcs.run();
                    for (SimulationResult result : results) {
                        SamlLogger.SIMULATOR.info(result);
                    }
                    long time = System.currentTimeMillis() - millis;
                    logResults(results, time);
                }

            } catch (NoSuchMethodException | SecurityException | IllegalAccessException | IllegalArgumentException
                    | InvocationTargetException | IOException | InterruptedException | ExecutionException
                    | SamlException | SimulatorHistoryToShortException | NoDecisionStrategyException
                    | IncompleteDecisionException | HazardNotReachableException e) {
                e.printStackTrace();
            }
        }
    }

    private static Options generateOptions() {
        final Options options = new Options();
        OptionBuilder.withArgName("f");
        OptionBuilder.hasArg();
        OptionBuilder.withDescription("specifies path to saml file");
        OptionBuilder.isRequired();
        OptionBuilder.withLongOpt("file");
        final Option file = OptionBuilder.create(OPTION_FILE);
        OptionBuilder.withArgName("r");
        OptionBuilder.withDescription("number of runs");
        OptionBuilder.hasArgs();
        OptionBuilder.withLongOpt("runs");
        final Option paths = OptionBuilder.create(OPTION_CE);
        OptionBuilder.withArgName("ce");
        OptionBuilder.withDescription(
                "specified files containing nuXmv counterexamples, they should match to the given file. otherwise an exception will be thrown");
        OptionBuilder.hasArgs();
        OptionBuilder.withLongOpt("counterexamples");
        final Option runs = OptionBuilder.create(OPTION_RUNS);
        OptionBuilder.withArgName("l");
        OptionBuilder.withDescription("specifies length of hazard path");
        OptionBuilder.withType(Number.class);
        OptionBuilder.hasArg();
        OptionBuilder.withLongOpt("length");
        final Option length = OptionBuilder.create(OPTION_HP_LENGTH);
        OptionBuilder.withArgName("n");
        OptionBuilder.hasArg();
        OptionBuilder.withDescription("total number of hazard paths");
        OptionBuilder.withLongOpt("max-hp-length");
        OptionBuilder.withType(Number.class);
        final Option maxHPAmount = OptionBuilder.create(OPTION_HP_AMOUNT);
        OptionBuilder.withArgName("c");
        OptionBuilder.hasArg();
        OptionBuilder.withLongOpt("confidence-quality");
        OptionBuilder.withDescription("specifies confidence quality");
        OptionBuilder.withType(Number.class);
        final Option confidence = OptionBuilder.create(OPTION_CONFIDENCE);
        options.addOption(OPTION_PATHS, "show paths", true, "enable path logging");
        options.addOption(OPTION_DISABLE_OPT, "disable-optimizer", false, "disables optimizer");
        options.addOption(OPTION_ENABLE_GEN, "enable-probability-generator", false, "enables probability generator");
        options.addOption(OPTION_LOG, "log-file", true, "specifies path to log output file");
        options.addOption(OPTION_HAZARD, "hazard", true, "specifies file containing hazards");
        options.addOption(OPTION_PATH, "generate path", true,
                "generates path structure and saves it in defined output path");
        options.addOption(OPTION_MOD_PROB, "modified probabilities", true,
                "specifies file with manual specified probabilities for importance sampling");
        options.addOption(OPTION_HELP, "help", false, "shows all available commands");
        // options.addOption("s", "enable-slack", false, "enables slack
        // output");
        options.addOption(file);
        options.addOption(length);
        options.addOption(runs);
        options.addOption(paths);
        options.addOption(maxHPAmount);
        options.addOption(confidence);
        return options;
    }

    private List<List<Integer>> collectHazards(String filePath) {
        final List<List<Integer>> hazards = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(new File(filePath)))) {
            for (String line; (line = reader.readLine()) != null;) {
                hazards.add(parseHazard(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to collect hazards from file!");
        }
        return hazards;
    }

    private List<Integer> parseHazard(String line) {
        final List<Integer> hazard = new ArrayList<>();
        for (String prob : line.split(" ")) {
            hazard.add(Integer.parseInt(prob));
        }
        return hazard;
    }

    private Double[] collectModifiedProbabilities(String filePath) {
        final List<Double> modifiedProbabilities = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(new File(filePath)))) {
            for (String line; (line = reader.readLine()) != null;) {
                for (String prob : line.split(" ")) {
                    modifiedProbabilities.add(Double.parseDouble(prob));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to collect hazards from file!");
        }
        return modifiedProbabilities.toArray(new Double[modifiedProbabilities.size()]);
    }

    public static void main(String[] args) {
        final MonteCarloCMD cmd = new MonteCarloCMD(generateOptions());
        cmd.run(args);
        // System.exit(0);
    }

}
