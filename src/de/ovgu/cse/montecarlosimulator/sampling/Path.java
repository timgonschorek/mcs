package de.ovgu.cse.montecarlosimulator.sampling;

import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Path {

    private List<PathStep> m_pathSteps;
    private SimulatorHistory m_simulatorHistory;
    private BigDecimal m_originalPathProb;
    private BigDecimal m_samplingPathProb;


    public Path(){
        m_pathSteps = new ArrayList<PathStep>();
        m_originalPathProb = new BigDecimal(1);
        m_samplingPathProb = new BigDecimal(1);
    }

    public void addStep(SimulatorHistoryState state, Decision decision){
        PathStep curStep = new PathStep(state, decision);
        m_originalPathProb = m_originalPathProb.multiply(curStep.getOriginalProbability());
        m_samplingPathProb = m_samplingPathProb.multiply(curStep.getSamplingProbability());

        m_pathSteps.add(curStep);
    }
}
