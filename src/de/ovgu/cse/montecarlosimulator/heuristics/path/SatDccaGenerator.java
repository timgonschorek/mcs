package de.ovgu.cse.montecarlosimulator.heuristics.path;

import com.opencsv.CSVWriter;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.satdcca.SatDcca;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class SatDccaGenerator implements ISamplePathGenerator {



    @Override
    public List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
        SatDcca dccaAnalyzer = new SatDcca();
        List<NuSMVCounterExample> hazardPaths = new LinkedList<>();
        List<List<Integer>> hazardPathProbs = new LinkedList<>();
        try {
            //copy saml system since we do not want to have the observer within the sampling model
            hazardPaths = dccaAnalyzer.executeDcca(new SamlSystem(activeSamlSystem), debug);
        } catch (SamlValidationException e) {
            e.printStackTrace();
        } catch (SamlTransformationException e) {
            e.printStackTrace();
        }
        System.out.println(debug);
        for (NuSMVCounterExample ce : hazardPaths) {
            System.out.println(ce);
            hazardPathProbs.add(generateProbRelatedPaths(ce, transformed, probID));
        }
        if(printPath) {
            CSVWriter writer = null;
            try {
                writer = new CSVWriter(Files.newBufferedWriter(Paths.get("satdccaPaths.csv")), ',', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
            } catch (IOException e) {
                e.printStackTrace();
            }
            for (List<Integer> path : hazardPathProbs) {
                List<String> tmp = new ArrayList<>();
                for (Integer p : path) {
                    tmp.add(p.toString());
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

    //TODO: warum zur Hölle Pfade??? AHHH
    private List<Integer> generateProbRelatedPaths(NuSMVCounterExample ce, SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID){
        SMTInterpolConnector con = new SMTInterpolConnector(activeSamlSystem, probID);
        return con.retrieveProbAssignments(ce);
    }
}
