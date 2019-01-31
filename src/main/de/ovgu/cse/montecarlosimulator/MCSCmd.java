package de.ovgu.cse.montecarlosimulator;
import de.ovgu.cse.satdcca.SatDcca;
//import org.apache.commons.cli.*;

public class MCSCmd {
    public static void main(String[] args) {
        System.out.println("This is the new MonteCarlo Simulator Version 0.0.1");

        CommandLine cmd = parseInput(args);
        String t = cmd.getOptionValue("tool");
        String tp = cmd.getOptionValue("toolpath");
        String mode = cmd.getOptionValue("mode");

        SatDcca.ToolOption option = SatDcca.ToolOption.NUXMV;
//        String toolPath = "nuXmv.exe";
//        String toolPath = "./nuXmv";
        String toolPath = "prism";
        if(tp != null){
            toolPath = tp;
        }

        switch(t){
            case "1":
                option = SatDcca.ToolOption.NUXMV;
                break;
            case "2":
            	option = SatDcca.ToolOption.PRISM;
            	break;
            case "3":
            	option = SatDcca.ToolOption.VECS;
            	break;
        }

        MCS.PathGenOption mcsOption;
        switch(mode == null ? "" : mode){
            case "satdcca":
                mcsOption = MCS.PathGenOption.SATDCCA;
                break;
            case "loadpaths":
                mcsOption = MCS.PathGenOption.LOADPATHS;
                break;
            case "modelcheck":
                mcsOption = MCS.PathGenOption.MODELCHECK;
                break;
        }
    switch(pathOption){
            case MODELCHECK:
                generator = new SimpleModelCheck();
                break;
            case SATDCCA:

                generator = new SatDccaGenerator(option, toolPath);
                break;
            case LOADPATHS:
                generator = new LoadPaths(filePath);
                break;
        }
        MCS mcs = new MCS();
//        mcs.sampleModel("C:\\Users\\Tim\\runtime-EclipseApplication\\optiSMTTest\\optiSMTTest.saml");
//        mcs.sampleModel("C:\\Users\\tobia\\Documents\\MonteCarloSim\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml");
        StringBuilder debug = new StringBuilder();
//        mcs.sampleModel("C:\\Users\\tobia\\Documents\\MonteCarloSim\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA, option, toolPath);
//        mcs.sampleModel("C:\\Users\\Tim Gonschorek\\Documents\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA);

//        mcs.sampleModel("new.saml", debug, MCS.PathGenOption.MODELCHECK, SatDcca.ToolOption.PRISM, toolPath);
        mcs.sampleModel("airbag-model.saml", debug, MCS.PathGenOption.MODELCHECK, SatDcca.ToolOption.PRISM, toolPath);
//        mcs.sampleModel("miniexample.saml", debug, MCS.PathGenOption.SATDCCA, option, toolPath);
//        mcs.sampleModel("powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA, option, toolPath);
    }

    

//    public static void main(String[] args) {
//        System.out.println("This is the new MonteCarlo Simulator Version 0.0.1");
//        MCS mcs = new MCS();
////        mcs.sampleModel("C:\\Users\\Tim\\runtime-EclipseApplication\\optiSMTTest\\optiSMTTest.saml");
//        StringBuilder debug = new StringBuilder();
////        mcs.sampleModel("D:\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug);
//        mcs.sampleModel("src/test/resources/powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA, SatDcca.ToolOption.NUXMV,"nuXmv.exe");
//
//
//    }


//    private static CommandLine parseInput(String[] args) {
//        Options options = new Options();
//
//        Option tool = new Option("t", "tool", true, "tool name");
//        tool.setRequired(true);
//        options.addOption(tool);
//
//        Option toolPath = new Option("tp", "toolpath", true, "tool path");
//        toolPath.setRequired(false);
//        options.addOption(toolPath);
//
//        Option mode = new Option("m", "mode", true, "path gen mode");
//        mode.setRequired(true);
//        options.addOption(mode);
//
//        CommandLineParser parser = new DefaultParser();
//        HelpFormatter formatter = new HelpFormatter();
//
//        try {
//            return parser.parse(options, args);
//        } catch (ParseException e) {
//            System.out.println(e.getMessage());
//            formatter.printHelp("utility-name", options);
//
//            System.exit(1);
//            return null;
//        }
//    }
}
