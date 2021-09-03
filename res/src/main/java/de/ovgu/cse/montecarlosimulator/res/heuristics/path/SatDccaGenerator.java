package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.opencsv.CSVWriter;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
//import de.ovgu.cse.satdcca.SatDccaNuXmv;
//import de.ovgu.cse.satdcca.SatDccaResult;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.saml.*;

import de.ovgu.cse.vecs.saml.saml.impl.NotImpl;
import de.ovgu.cse.vecs.saml.services.SamlGrammarAccess;
import org.eclipse.emf.common.notify.Adapter;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.EcoreUtil2;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;


public class SatDccaGenerator implements ISamplePathGenerator {
    public enum ToolOption{
        NUXMV,
        ABC,
        IIMC
    }
    private String toolPath = "nuXmv.exe";
    private ToolOption tool = ToolOption.NUXMV;

    public SatDccaGenerator(){

    }

    public SatDccaGenerator(ToolOption option, String toolPath){
        this.tool = option;
        this.toolPath = toolPath;
    }

    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
//        SatDccaNuXmv dccaAnalyzer = new SatDccaNuXmv();
//        NuSMVCounterExample ex = new NuSMVCounterExample();
//        List<SatDccaResult> ret = new LinkedList<>();
        List<NuSMVCounterExample> hazardPaths = new LinkedList<>();
        List<int[]> hazardPathProbs = new LinkedList<>();

//        try {
//            //copy saml system since we do not want to have the observer within the sampling model
////            ret = dccaAnalyzer.executeDcca(setUpHazardSpec(activeSamlSystem), debug);
//          //  hazardPaths =dccaAnalyzer.executeDcca(new SamlSystem(activeSamlSystem), debug);
//        } catch (SamlValidationException | SamlTransformationException e) {
//            e.printStackTrace();
//        }



        System.out.println("Debug:\n" + debug);
//        if (ret == null || ret.isEmpty()) {
//        	return hazardPathProbs;
//        }
//        for (SatDccaResult res : ret) {
//            List<String> cutSet = res.getCutSet();
//            List<Integer> blackList = new LinkedList<>();
//            List<ProbabilisticAssignment> tmp = Arrays.asList(probID);
//            EcoreUtil2.getAllContentsOfType(transformed.getAst(), Component.class).stream().filter(c -> cutSet.contains(c.getName())).forEach(c -> blackList.add(tmp.indexOf(c.getContent().getUpdate().get(0).getAssignments().getNondeterministicAssignment().get(0).getProbabilisticAssignments().getProbabilisticAssignment().get(1))));
//            for (NuSMVCounterExample ce : res.getCounterExample()) {
//                List<Integer> path = generateProbRelatedPaths(ce, transformed, probID);
//                for(Integer i : blackList) {
//                    path.set(i.intValue(), new Integer(0));
//                }
//
//                int[] pathInt = new int[path.size()];
//                int ptr = 0;
//                for (Integer p : path){
//                    pathInt[ptr++] = p.intValue();
//                }
//                hazardPathProbs.add(pathInt);
//            }
//        }

        if(printPath) {
            CSVWriter writer = null;
            try {
                writer = new CSVWriter(Files.newBufferedWriter(Paths.get("satdccaPaths.csv")), ',', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
            } catch (IOException e) {
                e.printStackTrace();
            }
            for (int[] path : hazardPathProbs) {
                List<String> tmp = new ArrayList<>();
                for (int p : path) {
                    tmp.add(Integer.toString(p));
                }
                writer.writeNext(tmp.toArray(new String[tmp.size()]));
            }
            try {
                writer.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return hazardPathProbs;
    }

    /**
     * @param ce
     * @param activeSamlSystem
     * @param probID
     * @return
     */
    public List<Integer> generateProbRelatedPaths(NuSMVCounterExample ce, SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID){
        SMTInterpolConnector con = new SMTInterpolConnector(activeSamlSystem, probID);
        return con.retrieveProbAssignments(ce);
    }

    private SamlSystem setUpHazardSpec(SamlSystem _originalSystem) throws SamlValidationException {
        //get a copy of the original saml system
        SamlSystem tmpSystem = new SamlSystem(_originalSystem);
        //get the first spec
        List<Spec> hazardSpecS = new LinkedList<Spec>();
        hazardSpecS.addAll(tmpSystem.getAst().getSpec());
        if (hazardSpecS.size() > 1) {
            throw new SamlValidationException("More than one specification within the model!");
        }

        // For mcs we get a finally spec. For SatDCCA, however, we require a Hazard spec, similar to a Globally. Therefore,
        // we must negate the content of the original spec.
        Spec hazardSpec = SamlFactory.eINSTANCE.createHazard();
        Not negateFormula = SamlFactory.eINSTANCE.createNot();
        Expression hazardFormula = hazardSpecS.get(0).getContent();
        while (!(hazardFormula instanceof BoundedFinally)){
            hazardFormula = ((Spec)hazardFormula).getContent();
        }
        hazardSpec.setContent(((BoundedFinally) hazardFormula).getFormula());
        tmpSystem.getAst().getSpec().clear();
        tmpSystem.getAst().getSpec().add(hazardSpec);

        return tmpSystem;
    }

    public boolean printCE(){
        return true;
    }
}
