package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.satdcca.SatDcca;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

import java.util.LinkedList;
import java.util.List;

public class SatDccaGenerator implements ISamplePathGenerator {

    @Override
    public void getSamplePaths(String fileName) {
        SatDcca dccaAnalyzer = new SatDcca();
        List<NuSMVCounterExample> hazardPaths = new LinkedList<>();
        try {
            hazardPaths = dccaAnalyzer.executeDcca(fileName);
        } catch (SamlValidationException e) {
            e.printStackTrace();
        } catch (SamlTransformationException e) {
            e.printStackTrace();
        }


    }

    private List<Integer> generateProbRelatedPaths(NuSMVCounterExample ce){
        List<Integer> path = new LinkedList<>();
        SimulatorHistory history = ce.getHistory();
        history.getCurrentState();


        return path;
    }
}
