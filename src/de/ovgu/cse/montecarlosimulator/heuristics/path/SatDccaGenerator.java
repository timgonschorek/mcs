package de.ovgu.cse.montecarlosimulator.heuristics.path;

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

import java.util.LinkedList;
import java.util.List;

public class SatDccaGenerator implements ISamplePathGenerator {



    @Override
    public List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID, StringBuilder debug) {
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

        for (NuSMVCounterExample ce : hazardPaths){
            hazardPathProbs.add(generateProbRelatedPaths(ce, activeSamlSystem, probID));
        }
        return hazardPathProbs;
    }

    private List<Integer> generateProbRelatedPaths(NuSMVCounterExample ce, SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID){
        SMTInterpolConnector con = new SMTInterpolConnector(activeSamlSystem, probID);
        return con.retrieveProbAssignments(ce);
    }
}
