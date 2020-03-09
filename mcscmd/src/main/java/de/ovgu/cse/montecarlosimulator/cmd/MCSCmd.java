package de.ovgu.cse.montecarlosimulator.cmd;

import de.ovgu.cse.montecarlosimulator.MCS;
import de.ovgu.cse.montecarlosimulator.PathGenOption;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.*;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import org.apache.commons.cli.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

public class MCSCmd {
    public static void main(String[] args) {
        System.out.println("This is the new MonteCarlo Simulator Version 0.1.1");

        CommandLine cmd = parseInput(args);
        PathGenOption mode = searchEnum(PathGenOption.class, cmd.getOptionValue("mode"));
        String t = cmd.getOptionValue("tool");
        String tp = cmd.getOptionValue("toolpath");
        String filePath = cmd.getOptionValue("f");
        String pathsfilePath = cmd.getOptionValue("paths");
        String outFilePath = cmd.getOptionValue("o");

        int pathLength = Integer.parseInt(cmd.getOptionValue("l"));
        int sampleSize = Integer.parseInt(cmd.getOptionValue("s"));
        int noRuns = Integer.parseInt(cmd.getOptionValue("r"));


        SatDccaGenerator.ToolOption option = SatDccaGenerator.ToolOption.NUXMV;

        String toolPath = "nuxmv";



        //default is load paths
        ISamplePathGenerator generator = null;
//        try {
//            generator = new LoadPaths(pathsfilePath);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

        switch(mode){
            case SATDCCA:
                if(t != null) {
                    try {
                        option = SatDccaGenerator.ToolOption.valueOf(t);
                        if(tp != null){
                            toolPath = tp;
                        }
                    } catch (IllegalArgumentException e) {
                        System.err.println("The tool " + t + "is not a valid parameter!");
                        System.err.println("Valdi parameters");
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
                    generator = new OptiPathGen(OptiPathGen.Solver.valueOf(cmd.getOptionValue("ps")),cmd.getOptionValue("mcs"));
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case MODELCHECK:
                if(tp != null){
                    toolPath = tp;
                }
                generator = new SimpleModelCheck();
                break;
        }

        MCS mcs = new MCS();
        StringBuilder out = new StringBuilder();
        List<SimulationResult> results = new LinkedList<>();
        try {
            results = mcs.sampleModelEx(filePath, out, generator, pathLength, sampleSize,
                    CILevel.one, noRuns, 0.000000001);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SamlException e) {
            e.printStackTrace();
        }finally{
            try {
                writeResults(outFilePath, results);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }


    }

    private static void writeResults(String _outFilePath, List<SimulationResult> _results) throws IOException {
        StringBuilder out = new StringBuilder();

        String outLine = "Estimate ; Hits ; Variance ; RE ; Ci05Width ; Ci05-; Ci05+ ; Ci01Width ; Ci01-; Ci01+ ; pathProb ; sample probs";
        out.append(outLine).append(System.lineSeparator());
        System.out.println(outLine);
        for (SimulationResult res: _results){
            outLine = res.toCsvLine();
            System.out.println(outLine);
            out.append(outLine);
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(_outFilePath));
        try {
            writer.write(out.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            writer.close();
        }
    }


//    public static void main(String[] args) {
//        System.out.println("This is the new MonteCarlo Simulator Version 0.0.1");
//        MCS mcs = new MCS();
////        mcs.sampleModel("C:\\Users\\Tim\\runtime-EclipseApplication\\optiSMTTest\\optiSMTTest.saml");
//        StringBuilder debug = new StringBuilder();
////        mcs.sampleModel("D:\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug);
// //       mcs.sampleModel("src/test/resources/powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA, SatDcca.ToolOption.NUXMV,"nuXmv.exe");
//
//
//    }

    private static CommandLine parseInput(String[] args) {
        Options options = new Options();

        Option tool = new Option("t", "tool", true, "tool name");
        tool.setRequired(false);
        options.addOption(tool);

        Option toolPath = new Option("tp", "toolpath", true, "tool path");
        toolPath.setRequired(false);
        options.addOption(toolPath);

        Option mode = new Option("m", "mode", true, "path gen mode");
        mode.setRequired(true);
        options.addOption(mode);

        Option mcsPath = new Option("mcs", "mcs-file", true, "path to the minimal cut set file");
        mcsPath.setRequired(false);
        options.addOption(mcsPath);

        Option pathGenSolver = new Option("ps", "pathgen-solver", true, "Solver to be used for the optiBMC generator {z3, optiZ3, mathsat, optiMathsat}");
        pathGenSolver.setRequired(false);
        options.addOption(pathGenSolver);

        Option filePath = new Option("f", "file", true, "saml file containing model");
        mode.setRequired(true);
        options.addOption(filePath);

        Option pathsfilePath = new Option("p", "paths", true, "path to file containing training paths");
        mode.setRequired(false);
        options.addOption(pathsfilePath);

        Option pathLength = new Option("l", "length", true, "maximum length of a simulation trace");
        mode.setRequired(true);
        options.addOption(pathLength);

        Option sampleSize = new Option("s", "samples", true, "no of samples per run");
        mode.setRequired(true);
        options.addOption(sampleSize);

        Option noRuns = new Option("r", "runs", true, "no of runs ");
        mode.setRequired(true);
        options.addOption(noRuns);

        Option outFile = new Option("o", "outFile", true, "csv file for saving simulation results");
        mode.setRequired(true);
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


    public static <T extends Enum<?>> T searchEnum(Class<T> enumeration,
                                                   String search) {
        for (T each : enumeration.getEnumConstants()) {
            if (each.name().compareToIgnoreCase(search) == 0) {
                return each;
            }
        }
        return null;
    }
}
