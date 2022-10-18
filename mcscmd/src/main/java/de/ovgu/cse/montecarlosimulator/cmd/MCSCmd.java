package de.ovgu.cse.montecarlosimulator.cmd;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.PathGenOption;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier.Names;
import de.ovgu.cse.vecs.saml.modification.translation.Translator;

import org.apache.commons.cli.*;


import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MCSCmd {
// TODO a) sample model ohne seed
// TODO b) notwendige Modelleigenschaften identifizieren
// TODO c) saubere Einbindung der Scheduler Aufrufe
    public static void main(String[] args) throws IOException, SamlException {
        System.out.println("This is the new MonteCarlo Simulator Version 1.1.0");
        System.out.println("Working Directory = " + System.getProperty("user.dir"));


        CommandLine cmd = parseInput(args);
        PathGenOption mode = searchEnum(PathGenOption.class, cmd.getOptionValue("mode"));
        String t = cmd.getOptionValue("tool");
        String tp = cmd.getOptionValue("toolpath");
        String filePath = cmd.getOptionValue("f");
        String pathsfilePath = cmd.getOptionValue("paths");
        String outFilePath = cmd.getOptionValue("o");
        //String seedPath = cmd.getOptionValue("seed");

        int pathLength = Integer.parseInt(cmd.getOptionValue("l"));
        int pathgenPathLength = cmd.hasOption("pl") ? Integer.parseInt(cmd.getOptionValue("pl")) : pathLength;
        ArrayList<Integer> sampleSize = new ArrayList<Integer>();
        String sOption = cmd.getOptionValue("s");
        if(sOption.contains("{")) {
            Arrays.asList(sOption.substring(1, sOption.length() - 1).split(",")).forEach(s -> sampleSize.add(Integer.parseInt(s)));
        } else {
            sampleSize.add(Integer.parseInt(sOption));
        }
        int noRuns = Integer.parseInt(cmd.getOptionValue("r"));
        int pathPerCutSet = Integer.parseInt(cmd.getOptionValue("ppcs"));
        int noThreads = cmd.hasOption("threads") ? Integer.parseInt(cmd.getOptionValue("threads")) : 1;
        double minProb = cmd.hasOption("minprob") ? Double.parseDouble(cmd.getOptionValue("minprob")) : 1;
        boolean verbosity = cmd.hasOption("verbosity") ? true : false;

        SatDccaGenerator.ToolOption option = SatDccaGenerator.ToolOption.NUXMV;

        String toolPath = "nuxmv";
        StringBuilder debug = new StringBuilder();

        //default is load paths
        ISamplePathGenerator generator = null;// = new LoadPaths(pathsfilePath);
        
        
        

        switch (mode) {
            case SATDCCA:
                if (t != null) {
                    try {
                        option = SatDccaGenerator.ToolOption.valueOf(t);
                        if (tp != null) {
                            toolPath = tp;
                        }
                    } catch (IllegalArgumentException e) {
                        System.err.println("The tool " + t + "is not a valid parameter!");
                        System.err.println("Valid parameters");
                    }
                }
                generator = new SatDccaGenerator(option, toolPath);
                break;
            case LOADPATHS:
                try {
                    generator = new LoadPaths(pathsfilePath);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case OPTIPATHGEN:
                try {
                    generator = new OptiPathGen(OptiPathGen.Solver.valueOf(cmd.getOptionValue("ps")),
                                                cmd.getOptionValue("mcs"), pathgenPathLength, pathPerCutSet);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case MODELCHECK:
                if (tp != null) {
                    toolPath = tp;
                }
                generator = new SimpleModelCheck();
                break;
            case TRANSLATEPRISM:
            	SamlSystem system = SamlFileHelper.getSamlSystemFromFile(filePath);
            	ModificationStack2 mstack = new ModificationStack2(system, Names.PRISM);
            	try {
            		StringBuilder out = new StringBuilder();
            		mstack.performModifications(out);
            		if(!outFilePath.isEmpty()) {
                        Path outPath = Paths.get(outFilePath);
                        if(Files.notExists(outPath)){
                            outPath = Files.createFile(outPath);
                        }
                        BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile()));
                        try {
                            writer.write(out.toString());
                        } catch (IOException e) {
                            e.printStackTrace();
                        } finally {
                            writer.close();
                        }
                    } else {
                    	System.out.println(out.toString());
                    }
//                 
              } catch (IOException e) {
                  e.printStackTrace();
              }
            	System.exit(0);
        }

        System.out.println("out: " + outFilePath);
        System.out.println("in: " + filePath);


        MCS mcs = new MCS();
        StringBuilder out = new StringBuilder();
        List<List<List<SimulationResult>>> results = new LinkedList<>();
        Timer timer = new Timer();
        try {
            results = mcs.mcs(filePath, out, generator, pathLength, sampleSize, CILevel.five, noRuns, minProb, timer,
                              noThreads, true, verbosity, pathsfilePath, debug);
        } catch (IOException e) {
            e.printStackTrace();
       } catch (SamlException e) {
            e.printStackTrace();
        } finally {
            try {
//                writeResults(outFilePath, results, timer, verbosity);
                writeResults(outFilePath, results, timer, verbosity, debug);
                
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println(results);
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
    private static void writeResults(String _outFilePath, List<List<List<SimulationResult>>> _results, Timer _t, boolean _toCmdOut, StringBuilder debug)
            throws IOException {
        StringBuilder out = new StringBuilder();

        String outLine = "Estimate;Hits;BatchSize;Variance;RE;Ci05Width;Ci05-;Ci05+;Ci01Width;Ci01-;Ci01+;" +
                //"pathProb;sampleProbs;" +
                "timeMCS;timedcca;timePath;timeOpti;timeSim";
        out.append(outLine).append(System.lineSeparator());
        if(_toCmdOut) {
            System.out.println(outLine);
        }
        for(List<List<SimulationResult>> resultStack : _results) {
            //String t = _t.getTimeString();
            String t = "placeholer_timestring_broken";
            for(List<SimulationResult> bacthRes : resultStack) {
                for (SimulationResult res : bacthRes) {
                    outLine = res.toCsvLine();
                    if (_toCmdOut) {
                        System.out.println(outLine + ";" + t);
                    }
                    out.append(outLine + ";" + t).append(System.lineSeparator());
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
            BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile()));
            try {
                writer.write(out.toString());
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                writer.close();
            }
            Path debugfile = Paths.get(_outFilePath + "_debug.txt");
            if (Files.notExists(debugfile)) {
            	debugfile = Files.createFile(debugfile);
            }
            writer = new BufferedWriter(new FileWriter(debugfile.toFile()));
            try {
                writer.write(debug.toString());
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
        pathLength.setRequired(true);
        options.addOption(pathLength);

        Option pathgenPathLength = new Option("pl", "pathgen-length", true, "maximum " +
                "length of a sample path used for the optimization");
        pathgenPathLength.setRequired(true);
        options.addOption(pathgenPathLength);

        Option sampleSize = new Option("s", "samples", true, "no of samples per run");
        sampleSize.setRequired(true);
        options.addOption(sampleSize);

        Option noRuns = new Option("r", "runs", true, "no of simulation runs");
        noRuns.setRequired(true);
        options.addOption(noRuns);

        Option outFile = new Option("o", "outFile", true, "csv file for saving " +
                "simulation results");
        outFile.setRequired(true);
        options.addOption(outFile);

        Option verbosity = new Option("v", "verbosity", true, "verbosity level");
        verbosity.setRequired(false);
        options.addOption(verbosity);
        
//        Option seed = new Option("se", "seed", true, "path so seed file");
//        seed.setRequired(true);
//        options.addOption(seed);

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
}
