package de.ovgu.cse.montecarlosimulator.utils;

import de.ovgu.cse.satdcca.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.eclipse.xtext.EcoreUtil2;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

class SMTInterpolConnectorTest {

    @Test
    void retrieveProbAssignments() {
//        //generate a path
//        //test the path
//        //run optimization
//        String filePath = "C:\\Users\\Tim Gonschorek\\Desktop\\optiSMTTest.saml";
//        SamlSystem activeSamlSystem = null;
//        try {
//            activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(filePath);
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (SamlException e) {
//            e.printStackTrace();
//        }
//        int arraySize = 0;//EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), ProbabilisticAssignmentImpl.class).size();
//
//        List<ProbabilisticAssignment> tmpProbAss = EcoreUtil2.getAllContentsOfType(activeSamlSystem.getAst(), ProbabilisticAssignment.class);
//        for(ProbabilisticAssignment tmpProb : tmpProbAss){
//            if(!tmpProb.isIgnored()){// && !ValueParseHelper.getProbabilityValue(tmpProb).equals(new BigDecimal(1))){
//                arraySize++;
//            }
//        }
//        int[] probCorrespondingAssId = new int[arraySize];
//        int[] probChangable = new int[arraySize];
//        ProbabilisticAssignment[] probID = new ProbabilisticAssignment[arraySize];
//        BigDecimal[] probs = new BigDecimal[arraySize];
//
//        String modelAsJSon = JniAdaptor.getModelAsJsonStringFromSamlSystem(activeSamlSystem, probs, probCorrespondingAssId, probChangable, probID);
//
//        StringBuffer transformedSystem = new StringBuffer("");
//        ModificationStack2 stack = new ModificationStack2(activeSamlSystem, Modifier.Names.NUSMV);
//        try {
//            stack.performModifications(transformedSystem);
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (SamlException e) {
//            e.printStackTrace();
//        }
//        NuXMVAdaptor nuXMVAdaptor = new NuXMVAdaptor("nuXmv.exe", new String[0], true);// dccaSpec.toString());
//
////        System.out.println(tmpModel.toString());
//
//        String rawOut = null;
//        try {
//            rawOut = nuXMVAdaptor.performModelCheck(transformedSystem.toString(), new LinkedList<String>(Arrays.asList("INVARSPEC")));
//        } catch (SamlTransformationException e) {
//            e.printStackTrace();
//        }
//        System.out.println(rawOut);
//        BufferedReader br = new BufferedReader(new StringReader(rawOut));
//
//        ParsedNuSMVOutput ret = new ParsedNuSMVOutput(br, activeSamlSystem);
//        System.out.println(ret.getResults().get(0).toString());
//        if (ret.getResults().get(0) instanceof NuSMVCounterExample) {
//            SMTInterpolConnector con = new SMTInterpolConnector(activeSamlSystem, probID);
//            System.out.println(con.retrieveProbAssignments((NuSMVCounterExample) ret.getResults().get(0)));
//        }

    }
}