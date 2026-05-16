package de.ovgu.cse.montecarlosimulator.cmd;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.PathGenOption;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import org.apache.commons.cli.*;
import org.eclipse.core.commands.IStateListener;


import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MCSCmd {
// TODO a) sample model ohne seed
// TODO b) notwendige Modelleigenschaften identifizieren
// TODO c) saubere Einbindung der Scheduler Aufrufe
    private static final Map<PathGenOption, ModeValidationGroup> MODE_VALIDATION_GROUPS = createModeValidationGroups();

    public static void main(String[] args) throws IOException, SamlException {
        System.out.println("This is the new MonteCarlo Simulator Version 2.0.0");
        System.out.println("Working Directory = " + System.getProperty("user.dir"));


        CommandLine cmd = parseInput(args);
        PathGenOption mode = searchEnum(PathGenOption.class, cmd.getOptionValue("mode"));
        if (mode == null) {
            throw new IllegalArgumentException("Unsupported mode: " + cmd.getOptionValue("mode"));
        }

        try {
            validateModeOptions(cmd, mode);
            if (mode == PathGenOption.BWMCPATHPROBS) {
                executeBwmcPathProbabilityMode(cmd);
                return;
            }
            if (mode == PathGenOption.PRINTPATHS) {
                executePrintPathsMode(cmd);
                return;
            }
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        String filePath = cmd.getOptionValue("f");
        String pathsfilePath = cmd.getOptionValue("paths");
        String outFilePath = cmd.hasOption("o") ? cmd.getOptionValue("o") : "";

        int pathLength = Integer.parseInt(cmd.getOptionValue("l"));
        int pathgenPathLength = cmd.hasOption("pl") ? Integer.parseInt(cmd.getOptionValue("pl")) : pathLength;

        ArrayList<Integer> sampleSize = parseSampleSizes(cmd.getOptionValue("s"));
        boolean hasProbs = cmd.hasOption("probs");
        ArrayList<BigDecimal> sampleProbs = parseSampleProbabilities(cmd);

        int noRuns = Integer.parseInt(cmd.getOptionValue("r"));
        int pathPerCutSet = cmd.hasOption("ppcs") ? Integer.parseInt(cmd.getOptionValue("ppcs")) : -1;
        int noThreads = cmd.hasOption("threads") ? Integer.parseInt(cmd.getOptionValue("threads")) : 1;
        double minProb = cmd.hasOption("minprob") ? Double.parseDouble(cmd.getOptionValue("minprob")) : 1;
        double epsilon = cmd.hasOption("epsilon") ? Double.parseDouble(cmd.getOptionValue("epsilon")) : 1;

        boolean verbosity = cmd.hasOption("verbosity");
        boolean nondet = cmd.hasOption("containsnondet");

        ISamplePathGenerator generator = createGenerator(cmd, mode, pathsfilePath, pathgenPathLength, pathPerCutSet);

        System.out.println("out: " + outFilePath);
        System.out.println("in: " + filePath);


        MCS mcs = new MCS();
        StringBuilder out = new StringBuilder();
        List<List<List<SimulationResult>>> results = new LinkedList<>();
        Timer timer = new Timer();
        try {
            results = mcs.mcs(filePath, out, generator,  pathLength, sampleSize, CILevel.five, noRuns, minProb, epsilon, timer,
                              noThreads, verbosity, nondet, hasProbs, sampleProbs);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        } finally {
            try {
//                writeResults(outFilePath, results, timer, verbosity);
                writeResults(outFilePath, results, timer, verbosity);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        
//        NewMonteCarloScheduler test = new NewMonteCarloScheduler(new File(filePath));
        
//        SamlSystem system = SamlFileHelper.getSamlSystemFromFile(filePath);
//        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(system);
//        retriever.retrieveProbabilisticAssignments();
//        retriever.retrieveNondeterministicAssignments();
//        System.out.println(retriever.getComponentAssignments());
//        System.out.println(Arrays.toString(retriever.getNDetID()));
//        System.out.println(retriever.getComponentNDetID());
//        System.out.println(retriever.getComponentAssignmentID());
//        System.out.println(retriever.getComponentWiseNDetID());
//
        //String pathAsJson = 
        //JsonPathGenResult paths = gson.fromJson()
        
//        SeedScheduler sched = SeedScheduler.createNewSeedScheduler(system, pathsfilePath, seedPath);
//        System.out.println(sched);
//        System.out.println(SeedScheduler.DeterminiseSeedScheduler(sched));
        
        //System.out.println(NonDetPathInfo.createPathInfo("0.1:1;2=1,2|2;2=3", false));
        
//        String jsonPaths = "{\"NonDetPathInfos\":[{\"probability\":0.5,\"takenChoices\":{\"0;0\":[[1]]}},{\"probability\":0.45,\"takenChoices\":{\"0;0\":[[0],[1]]}},{\"probability\":0.25,\"takenChoices\":{\"0;0\":[[1]]}},{\"probability\":0.1,\"takenChoices\":{\"0;0\":[[0]],\"1;0\":[[3]]}},{\"probability\":0.1,\"takenChoices\":{\"0;0\":[[0]],\"1;0\":[[2]],\"1;1\":[[3,4]]}},{\"probability\":0.1,\"takenChoices\":{\"0;0\":[[0]],\"1;0\":[[2]],\"1;1\":[[2,4],[3,4]]}},{\"probability\":0.09,\"takenChoices\":{\"0;0\":[[0],[0]],\"1;0\":[[3]]}},{\"probability\":0.09,\"takenChoices\":{\"0;0\":[[0],[0]],\"1;0\":[[2]],\"1;1\":[[3,4]]}},{\"probability\":0.081,\"takenChoices\":{\"0;0\":[[0],[0],[0]],\"1;0\":[[3]]}},{\"probability\":0.05,\"takenChoices\":{\"0;0\":[[0]],\"1;0\":[[2]],\"1;1\":[[2,5]],\"1;2\":[[3]]}},{\"probability\":0.05,\"takenChoices\":{\"0;0\":[[0]],\"1;0\":[[2]],\"1;1\":[[3,5]]}}]}";
//        NonDetPathInfo singlePath = NonDetPathInfo.createPathInfo("{\n" +
//        		"      \"probability\": 0.45,\n" +
//        		"      \"takenChoices\": {\n" +
//        		"        \"0:0\": [\n" +
//        		"          [\n" +
//        		"            0\n" +
//        		"          ],\n" +
//        		"          [\n" +
//        		"            1\n" +
//        		"          ]\n" +
//        		"        ]\n" +
//        		"      }\n" +
//        		"    }", true);
        //System.out.println(singlePath);
//        SeedScheduler updateSched = sched.updateScheduler(jsonPaths, true);
//        
//        
//        System.out.println(updateSched);
//        SeedScheduler detSched = SeedScheduler.DeterminiseSeedScheduler(updateSched);
//        System.out.println(detSched);
        
//        SeedScheduler sched = SeedScheduler.createNewSeedScheduler(system, pathsfilePath, 0.5, 0.5);
//        System.out.println(sched);
//        SeedScheduler pathSched = SeedScheduler.createSchedulerFromPaths(jsonPaths, 0.5, 0.5);
//        System.out.println(pathSched);
//        example_ba_scheduler ba_sched = new example_ba_scheduler();
//        System.out.println(ba_sched.toString());
//        
//        example_ba_scheduler_optimal_determinised ba_Sched_opti = new example_ba_scheduler_optimal_determinised();
//        System.out.println(ba_Sched_opti.toString());

    }


    /**
     * \brief writes the simulation as styles string
     * <p>
     * This method prints the {@link SimulationResult} results as styled string. It writes it to the required file and,
     * if {@code _toCmdOut} is set to {@code True}, the results are also printed to the command line.
     * <p>
     * It prints the results as csv in the following style layout
     * <p>
     * --> Estimate;Hits;Variance;RE;Ci05Width;Ci05-;Ci05+;Ci01Width;Ci01-;Ci01+;pathProb;sample probs <--
     *
     * @param _outFilePath
     * @param _results
     * @param _t
     * @param _toCmdOut
     * @throws IOException
     */
    private static void writeResults(String _outFilePath, List<List<List<SimulationResult>>> _results, Timer _t, boolean _toCmdOut)
            throws IOException {
        StringBuilder out = new StringBuilder();

        String header = "Estimate;Hits;BatchSize;Variance;RE;Ci05Width;Ci05-;Ci05+;Ci01Width;Ci01-;Ci01+;" +
                //"pathProb;sampleProbs;" +
                "timeMCS;timedcca;timePath;timeOpti;timeSim";
        String outLine = "";
        //out.append(outLine).append(System.lineSeparator());
        if(_toCmdOut) {
            System.out.println(header);
        }
        for(List<List<SimulationResult>> resultStack : _results) {
            String t = _t.getTimeString();
            //String t = "placeholer_timestring_broken";
            for(List<SimulationResult> bacthRes : resultStack) {
                for (SimulationResult res : bacthRes) {
                    outLine = res.toCsvLine();
                    if (_toCmdOut) {
                        System.out.println(outLine + t);
                    }
                    out.append(outLine).append(t).append(System.lineSeparator());
                }
                System.out.println();
            }
            System.out.println("\nNext Run");
        }
        if(!_outFilePath.isEmpty()) {
            Path outPath = Paths.get(_outFilePath);
            if(Files.notExists(outPath)){
                outPath = Files.createFile(outPath);
            }
            BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile(), true));
            try {
                BufferedReader br = new BufferedReader(new FileReader(outPath.toFile()));
                if (br.readLine() == null) {
                    writer.append(header).append(System.lineSeparator());
                }
                br.close();

                writer.append(out.toString());
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                writer.close();
            }
        }
    }


    /**
     * \brief parses the cmd input string
     * <p>
     * This method parses the cmd input and sets the options values according to the configured options beneath. If a
     * new parameter is required, add a new option as defined underneath after the section "Add new options star- ting
     * from here".
     * <p>
     * For more information see the documentation of {@link org.apache.commons.cli.Options} documentation
     * (https://commons.apache.org/proper/commons-cli/usage.html).
     * <p>
     * At the moment, the current set of input parameters are supported:
     * <p>
     *  -f,--file <arg>         saml file containing model
     *  -l,--length <arg>       maximum length of a simulation trace
     *  -m,--mode <arg>         path gen mode
     *  -mcs,--mcs-file <arg>   path to the minimal cut set file
     *  -mcsa,--mcs-algorithm <arg> MCS generation algorithm {cardinality, model-shrink, environment}
     *  -mcsm,--mcs-max-cutsets <arg> maximum generated cutsets; <= 0 means no limit
     *  -mcss,--mcs-max-cutset-size <arg> maximum generated cutset size; <= 0 means no limit
     *  -mp,--minprob <arg>     minimum possible transition probability for the sampling probability optimization
     *  -o,--outFile <arg>      csv file for saving simulation results
     *  -p,--paths <arg>        path to file containing training paths
     *  -ppcs,--paths-per-cutset <arg>   number of paths to be generated per cute set
     *  -ps,--pathgen-solver <arg>       Solver to be used for the optiBMC generator {z3, optiZ3, mathsat, optiMathsat}
     *  -r,--runs <arg>         no of simulation runs
     *  -s,--samples <arg>      no of samples per run
     *  -t,--tool <arg>         tool name
     *  -th,--threads <arg>     number of threads to be used for the optimization
     *  -tp,--toolpath <arg>    tool path
     *
     * @param args
     * @return
     */
    private static CommandLine parseInput(String[] args) {
        Options options = new Options();

        /* *************************************************************************************************************
         *                              Add new options starting from here                                             *
         * *************************************************************************************************************/
        Option tool = new Option("t", "tool", true, "tool name");
        tool.setRequired(false);
        options.addOption(tool);

        Option toolPath = new Option("tp", "toolpath", true, "tool path");
        toolPath.setRequired(false);
        options.addOption(toolPath);

        Option threads = new Option("th", "threads", true, "number of threads to be " +
                "used for the optimization");
        threads.setRequired(false);
        options.addOption(threads);

        Option minProb = new Option("mp", "minprob", true, "minimum possible transition " +
                "probability for the sampling probability optimization");
        minProb.setRequired(false);
        options.addOption(minProb);

        Option mode = new Option("m", "mode", true, "path gen mode");
        mode.setRequired(true);
        options.addOption(mode);

        Option mcsPath = new Option("mcs", "mcs-file", true, "path to the minimal cut" +
                " set file");
        mcsPath.setRequired(false);
        options.addOption(mcsPath);

        Option mcsAlgorithm = new Option("mcsa", "mcs-algorithm", true, "MCS generation algorithm " +
                "{cardinality, model-shrink, environment}");
        mcsAlgorithm.setRequired(false);
        options.addOption(mcsAlgorithm);

        Option maxCutsets = new Option("mcsm", "mcs-max-cutsets", true, "maximum number of generated " +
                "minimal cut sets; values less than or equal to zero mean no limit");
        maxCutsets.setRequired(false);
        options.addOption(maxCutsets);

        Option maxCutsetSize = new Option("mcss", "mcs-max-cutset-size", true, "maximum generated cut set " +
                "size; values less than or equal to zero mean no limit");
        maxCutsetSize.setRequired(false);
        options.addOption(maxCutsetSize);

        Option pathsPerCutSet = new Option("ppcs", "paths-per-cutset", true, "number " +
                "of paths to be generated per cut set");
        pathsPerCutSet.setRequired(false);
        options.addOption(pathsPerCutSet);

        Option pathGenSolver = new Option("ps", "pathgen-solver", true, "Solver to be" +
                " used for the optiBMC generator {z3, optiZ3, mathsat, optiMathsat}");
        pathGenSolver.setRequired(false);
        options.addOption(pathGenSolver);

        Option filePath = new Option("f", "file", true, "saml file containing model");
        filePath.setRequired(true);
        options.addOption(filePath);

        Option pathsfilePath = new Option("p", "paths", true, "path to file containing" +
                " training paths");
        pathsfilePath.setRequired(false);
        options.addOption(pathsfilePath);

        Option pathLength = new Option("l", "length", true, "maximum length of a " +
                "simulation trace");
        pathLength.setRequired(false);
        options.addOption(pathLength);

        Option pathgenPathLength = new Option("pl", "pathgen-length", true, "maximum " +
                "length of a sample path used for the optimization");
        pathgenPathLength.setRequired(false);
        options.addOption(pathgenPathLength);

        Option sampleSize = new Option("s", "samples", true, "no of samples per run");
        sampleSize.setRequired(false);
        options.addOption(sampleSize);

        Option noRuns = new Option("r", "runs", true, "no of simulation runs");
        noRuns.setRequired(false);
        options.addOption(noRuns);

        Option outFile = new Option("o", "outFile", true, "csv file for saving " +
                "simulation results");
        outFile.setRequired(false);
        options.addOption(outFile);

        Option jsonOutFile = new Option("jo", "json-out", true, "json file for saving generated path probabilities");
        jsonOutFile.setRequired(false);
        options.addOption(jsonOutFile);

        Option verbosity = new Option("v", "verbosity", true, "verbosity level");
        verbosity.setRequired(false);
        options.addOption(verbosity);

        Option cnd = new Option("cnd", "containsnondet", false, "does the model contains non deterministic behavior?");
        cnd.setRequired(false);
        options.addOption(cnd);

        Option scheduler = new Option("sc", "scheduler", true, "scheduler input file");
        scheduler.setRequired(false);
        options.addOption(scheduler);
        
        Option epsilon = new Option("e", "epsilon", true, "epsilon for the optimization");
        epsilon.setRequired(false);
        options.addOption(epsilon);

        Option probs = new Option("pr", "probs", true, "probability distribution for MCS");
        probs.setRequired(false);
        options.addOption(probs);

        Option normalize = new Option("norm", "normalize", false, "normalize returned path probabilities");
        normalize.setRequired(false);
        options.addOption(normalize);

        /*
         * End of Option section
         */
        CommandLineParser parser = new GnuParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            return parser.parse(options, args);
        } catch (ParseException e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
            formatter.printHelp("Monte Carlo Simulator", options);

            System.exit(1);
            return null;
        }
    }


    /**
     * \brief parses enum non-case-sensitive
     * <p>
     * This methods searches for the correlating enum element within the enum type {@code Class<T> enumeration} for the
     * {@code String search}. The correlation is non-case-sensitive, i.e., optiZ3 == OPTIZ3 == ... == optiz3.
     *
     * @param enumeration enumeration class from which the correlating enum element is requested
     * @param search      search string for the enum element
     * @return returns the enum element from the enumeration type corresponding to the search string
     */
    public static <T extends Enum<?>> T searchEnum(Class<T> enumeration, String search) {
        for (T each : enumeration.getEnumConstants()) {
            if (each.name().compareToIgnoreCase(search) == 0) {
                return each;
            }
        }
        return null;
    }

    private static void executeBwmcPathProbabilityMode(CommandLine cmd) throws IOException, SamlException {
        String modelPath = cmd.getOptionValue("f");
        String cutsetPath = cmd.getOptionValue("mcs");
        int pathLength = cmd.hasOption("pl")
                ? Integer.parseInt(cmd.getOptionValue("pl"))
                : Integer.parseInt(cmd.getOptionValue("l"));
        int pathPerCutSet = cmd.hasOption("ppcs")
                ? Integer.parseInt(cmd.getOptionValue("ppcs"))
                : -1;
        OptiPathGen.Solver solver = cmd.hasOption("ps")
                ? OptiPathGen.Solver.valueOf(cmd.getOptionValue("ps"))
                : OptiPathGen.Solver.optiZ3;
        boolean normalize = cmd.hasOption("norm");

        BwmcPathProbabilityService service = new BwmcPathProbabilityService();
        BwmcPathProbabilityService.BwmcPathProbabilityRequest request =
                new BwmcPathProbabilityService.BwmcPathProbabilityRequest(
                        modelPath,
                        cutsetPath,
                        solver,
                        pathLength,
                        pathPerCutSet,
                        normalize
                );

        BwmcPathProbabilityService.BwmcPathProbabilityResult result = service.compute(request);
        String resultAsJson = service.toJson(result, true);
        System.out.println(resultAsJson);

        String outputPath = cmd.hasOption("jo") ? cmd.getOptionValue("jo") : cmd.getOptionValue("o");
        if (outputPath != null && !outputPath.trim().isEmpty()) {
            Path outPath = Paths.get(outputPath);
            if (Files.notExists(outPath)) {
                outPath = Files.createFile(outPath);
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile(), false))) {
                writer.write(resultAsJson);
            }
        }
    }

    private static void executePrintPathsMode(CommandLine cmd) throws IOException, SamlException {
        String filePath = cmd.getOptionValue("f");
        String pathsfilePath = cmd.getOptionValue("paths");

        SamlSystem activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        ISamplePathGenerator generator;
        try {
            generator = new LoadPaths(pathsfilePath);
        } catch (IOException e) {
            throw new IOException("Could not load paths from " + pathsfilePath, e);
        }

        StringBuilder pOut = new StringBuilder();
        retriever.getProbabilities().forEach(p -> System.out.print(p + ","));
        System.out.println();
        System.out.print("[");
        retriever.getCorrelations().forEach(id -> System.out.print(id + ","));
        System.out.print("]");
        generator.getSamplePaths(activeSamlSystem, transformed, retriever.getProbID(), pOut, true);
        System.out.println(pOut);
    }

    private static ISamplePathGenerator createGenerator(CommandLine cmd, PathGenOption mode, String pathsfilePath,
                                                        int pathgenPathLength, int pathPerCutSet) throws IOException {
        switch (mode) {
            case SATDCCA:
                SatDccaGenerator.ToolOption option = SatDccaGenerator.ToolOption.NUXMV;
                String tool = cmd.getOptionValue("tool");
                String toolPath = "nuxmv";
                String configuredToolPath = cmd.getOptionValue("toolpath");

                if (tool != null) {
                    try {
                        option = SatDccaGenerator.ToolOption.valueOf(tool);
                        if (configuredToolPath != null) {
                            toolPath = configuredToolPath;
                        }
                    } catch (IllegalArgumentException e) {
                        System.err.println("The tool " + tool + "is not a valid parameter!");
                        System.err.println("Valid parameters");
                    }
                }
                return new SatDccaGenerator(option, toolPath);
            case LOADPATHS:
                return new LoadPaths(pathsfilePath);
            case OPTIPATHGEN:
                return new OptiPathGen(OptiPathGen.Solver.valueOf(cmd.getOptionValue("ps")),
                                       cmd.getOptionValue("mcs"),
                                       pathgenPathLength,
                                       pathPerCutSet);
            case OPTIPATHGENMCS:
                return new OptiPathGen(OptiPathGen.Solver.valueOf(cmd.getOptionValue("ps")))
                        .enableGeneratedMcsOptimizedPathCounts(
                                pathgenPathLength,
                                pathPerCutSet > 0 ? pathPerCutSet : 2,
                                parseOptionalNonNegativeInt(cmd, "mcsm", 0),
                                parseOptionalNonNegativeInt(cmd, "mcss", 0),
                                parseMcsAlgorithm(cmd));
            case MODELCHECK:
                return new SimpleModelCheck();
            default:
                throw new IllegalArgumentException("Unsupported simulation mode: " + mode);
        }
    }

    private static ArrayList<Integer> parseSampleSizes(String sampleOption) {
        ArrayList<Integer> sampleSize = new ArrayList<Integer>();
        if (sampleOption.contains("{")) {
            Arrays.asList(sampleOption.substring(1, sampleOption.length() - 1).split(","))
                  .forEach(s -> sampleSize.add(Integer.parseInt(s)));
        } else {
            sampleSize.add(Integer.parseInt(sampleOption));
        }
        return sampleSize;
    }

    private static ArrayList<BigDecimal> parseSampleProbabilities(CommandLine cmd) {
        ArrayList<BigDecimal> sampleProbs = new ArrayList<BigDecimal>();
        if (cmd.hasOption("probs")) {
            String probsValue = cmd.getOptionValue("probs");
            Arrays.asList(probsValue.split(",")).forEach(p -> sampleProbs.add(new BigDecimal(p)));
        }
        return sampleProbs;
    }

    private static int parseOptionalNonNegativeInt(CommandLine cmd, String option, int defaultValue) {
        if (!cmd.hasOption(option) || cmd.getOptionValue(option) == null || cmd.getOptionValue(option).trim().isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(cmd.getOptionValue(option));
    }

    private static OptiPathGen.McsAlgorithm parseMcsAlgorithm(CommandLine cmd) {
        if (!cmd.hasOption("mcsa") || cmd.getOptionValue("mcsa") == null || cmd.getOptionValue("mcsa").trim().isEmpty()) {
            return OptiPathGen.McsAlgorithm.CARDINALITY;
        }

        String rawValue = cmd.getOptionValue("mcsa").trim();
        String normalizedName = rawValue.replace('-', '_');
        for (OptiPathGen.McsAlgorithm algorithm : OptiPathGen.McsAlgorithm.values()) {
            if (algorithm.name().equalsIgnoreCase(normalizedName)
                    || algorithm.nativeName().equalsIgnoreCase(rawValue)) {
                return algorithm;
            }
        }
        throw new IllegalArgumentException("Unsupported MCS algorithm: " + rawValue);
    }

    private static Map<PathGenOption, ModeValidationGroup> createModeValidationGroups() {
        Map<PathGenOption, ModeValidationGroup> groups = new EnumMap<PathGenOption, ModeValidationGroup>(PathGenOption.class);
        groups.put(PathGenOption.PRINTPATHS, new ModeValidationGroup(new String[]{"f", "paths"}));
        groups.put(PathGenOption.BWMCPATHPROBS, new ModeValidationGroup(new String[]{"f", "mcs"}, new String[]{"pl", "l"}));
        groups.put(PathGenOption.LOADPATHS, new ModeValidationGroup(new String[]{"f", "paths", "l", "s", "r"}));
        groups.put(PathGenOption.OPTIPATHGEN, new ModeValidationGroup(new String[]{"f", "mcs", "ps", "l", "s", "r"}));
        groups.put(PathGenOption.OPTIPATHGENMCS, new ModeValidationGroup(new String[]{"f", "ps", "l", "s", "r"}));
        groups.put(PathGenOption.SATDCCA, new ModeValidationGroup(new String[]{"f", "l", "s", "r"}));
        groups.put(PathGenOption.MODELCHECK, new ModeValidationGroup(new String[]{"f", "l", "s", "r"}));
        return Collections.unmodifiableMap(groups);
    }

    private static void validateModeOptions(CommandLine cmd, PathGenOption mode) {
        ModeValidationGroup validationGroup = MODE_VALIDATION_GROUPS.get(mode);
        if (validationGroup == null) {
            throw new IllegalArgumentException("Unsupported mode: " + mode);
        }

        requireOptions(cmd, validationGroup.requiredOptions);
        for (String[] oneOfOptionGroup : validationGroup.oneOfOptionGroups) {
            requireAtLeastOneOption(cmd, mode, oneOfOptionGroup);
        }
    }

    private static void requireOptions(CommandLine cmd, String... options) {
        for (String option : options) {
            requireOptionValue(cmd, option);
        }
    }

    private static void requireOptionValue(CommandLine cmd, String option) {
        String value = cmd.getOptionValue(option);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing required option -" + option);
        }
    }

    private static void requireAtLeastOneOption(CommandLine cmd, PathGenOption mode, String... options) {
        for (String option : options) {
            if (cmd.hasOption(option) && cmd.getOptionValue(option) != null && !cmd.getOptionValue(option).trim().isEmpty()) {
                return;
            }
        }
        throw new IllegalArgumentException("Missing required option group for mode " + mode + ": one of " + formatOptionGroup(options) + " must be provided.");
    }

    private static String formatOptionGroup(String[] options) {
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < options.length; i++) {
            if (i > 0) {
                formatted.append(", ");
            }
            formatted.append("-").append(options[i]);
        }
        return formatted.toString();
    }

    private static final class ModeValidationGroup {
        private final String[] requiredOptions;
        private final String[][] oneOfOptionGroups;

        private ModeValidationGroup(String[] requiredOptions, String[]... oneOfOptionGroups) {
            this.requiredOptions = requiredOptions;
            this.oneOfOptionGroups = oneOfOptionGroups;
        }
    }
}
