package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import org.eclipse.xtext.EcoreUtil2;
import org.junit.jupiter.api.Test;

class SatDccaGeneratorTest {

    @Test
    void getSamplePaths() {
        final String filePath = "C:\\Users\\Tim Gonschorek\\Documents\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml";
        StringBuilder debug = new StringBuilder();
        SamlSystem activeSamlSystem = null;

        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        SatDccaGenerator generator = new SatDccaGenerator();

        ProbabilisticAssignment[] probID = new ProbabilisticAssignment[1000];//realProbs.toArray(new ProbabilisticAssignment[arraySize]);

        List<List<Integer>> pt = null;
        pt = generator.getSamplePaths(activeSamlSystem, transformed, probID, debug, true);

        System.out.println(pt);

    }

    @Test
    void generateProbRelatedPaths() {
        final String filePath = "C:\\Users\\Tim Gonschorek\\Documents\\repos\\saml_models\\saml_nuclear-power-supply\\dsn2018\\powerSupply_bare2017.saml";
        StringBuilder debug = new StringBuilder();
        SamlSystem activeSamlSystem = null;

        try {
            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
        } catch (IOException | SamlException e) {
            System.err.println("Problems while loading model " + filePath + "!");
            e.printStackTrace();
        }

        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);
        String content = "";
        try {
            content = new String(Files.readAllBytes(Paths.get("C:\\Users\\Tim Gonschorek\\Desktop\\dcca_ce_0.txt")));
        } catch (IOException e) {
            e.printStackTrace();
        }

        BufferedReader br = new BufferedReader(new StringReader(content));

        ParsedNuSMVOutput out = new ParsedNuSMVOutput(br, transformed);
        NuSMVCounterExample ce = (NuSMVCounterExample)out.getResults().get(0);

        List<ProbabilisticAssignments> tmpProbAsS = EcoreUtil2.getAllContentsOfType(transformed.getAst(), ProbabilisticAssignments.class);
        List<ProbabilisticAssignment> realProbs = new ArrayList<>();
        List<Integer> correlations = new ArrayList<>();
        List<BigDecimal> probabilities = new ArrayList<>();
        int k  =0, arraySize = 0, trIdx = 0;

        //retreieve information on probabilistic assignments from the system model
        for(ProbabilisticAssignments tmpProbA : tmpProbAsS){
            if(!tmpProbA.isIgnored()){// && !ValueParseHelper.getProbabilityValue(tmpProb).equals(new BigDecimal(1))){
                for (ProbabilisticAssignment tmpProb : tmpProbA.getProbabilisticAssignment()) {
                    if(!tmpProb.isIgnored()) {
                        realProbs.add(tmpProb);
                        StringBuffer tmp = new StringBuffer();
                        try {
                            SamlAstHelper.serializeSamlAst(tmpProb, tmp);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        System.out.println("p_" + k + ": " + tmp);
                        correlations.add(trIdx);
                        probabilities.add(ValueParseHelper.getProbabilityValue(tmpProb));
                        arraySize++;
                        k++;
                    }
                }
                trIdx++;
            }
        }

        ProbabilisticAssignment[] probID = new ProbabilisticAssignment[k];
        k = 0;
        for (ProbabilisticAssignment p: realProbs) {
            probID[k++] = p;
        }

        SatDccaGenerator genUnderTest = new SatDccaGenerator();
        genUnderTest.generateProbRelatedPaths(ce, transformed, probID);
    }
}