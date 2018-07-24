package de.ovgu.cse.montecarlosimulator;

public class MCSCmd {
    public static void main(String[] args) {
        System.out.println("This is the new MonteCarlo Simulator Version 0.0.1");
        MCS mcs = new MCS();
//        mcs.sampleModel("C:\\Users\\Tim\\runtime-EclipseApplication\\optiSMTTest\\optiSMTTest.saml");
        StringBuilder debug = new StringBuilder();
        mcs.sampleModel("D:\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA);
//        mcs.sampleModel("C:\\Users\\Tim Gonschorek\\Documents\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA);
    }

    public static void test(String[] args) {
        System.out.println("This is the new MonteCarlo Simulator Version 0.0.1");
        MCS mcs = new MCS();
//        mcs.sampleModel("C:\\Users\\Tim\\runtime-EclipseApplication\\optiSMTTest\\optiSMTTest.saml");
        StringBuilder debug = new StringBuilder();
//        mcs.sampleModel("D:\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug);
        mcs.sampleModel("C:\\Users\\Tim Gonschorek\\Documents\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml", debug, MCS.PathGenOption.SATDCCA);


    }
}