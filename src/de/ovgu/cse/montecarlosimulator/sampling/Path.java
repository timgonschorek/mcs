package de.ovgu.cse.montecarlosimulator.sampling;

import com.sun.org.apache.xpath.internal.operations.Bool;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Spec;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistory;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Path {

    private List<PathStep> m_pathSteps;
    private SimulatorHistory m_simulatorHistory;
    private BigDecimal m_originalPathProb;
    private BigDecimal m_samplingPathProb;
    private BigDecimal m_ratio;
    private Boolean m_pathClosed = false;
    private Boolean m_isHazardPath = false;

    public Path(){
        m_pathSteps = new ArrayList<PathStep>();
        m_originalPathProb = new BigDecimal(1);
        m_samplingPathProb = new BigDecimal(1);
    }


    public BigDecimal getOriginalPathProb() {
        return m_originalPathProb;
    }


    public BigDecimal getSamplingPathProb() {
        return m_samplingPathProb;
    }


    public BigDecimal getRatioOfProbs(){  return getPathProb().divide(m_samplingPathProb, RoundingMode.FLOOR); }


    public void addStep(SimulatorHistoryState state, Decision decision){
        PathStep curStep = new PathStep(state, decision);
        m_originalPathProb = m_originalPathProb.multiply(curStep.getOriginalProbability());
        m_samplingPathProb = m_samplingPathProb.multiply(curStep.getSamplingProbability());
        m_pathSteps.add(curStep);
    }


    /**
     * This method is used to close the path, i.e., no more steps are added and the calculation of probabilities etc. can
     * be started.
     */
    public void closePath(SpecificationEvaluator evaluator){

        m_pathClosed = true;
        int step = evaluatePath(evaluator);
        if(step < m_pathSteps.size()-1){
            m_originalPathProb = new BigDecimal(1);
            m_samplingPathProb = new BigDecimal(1);
            for (int i = 0; i <= step; i++){
                m_originalPathProb = m_originalPathProb.multiply(m_pathSteps.get(i).getOriginalProbability());
                m_samplingPathProb = m_samplingPathProb.multiply(m_pathSteps.get(i).getSamplingProbability());
            }
        }

        m_ratio = m_originalPathProb.divide(m_samplingPathProb, RoundingMode.FLOOR);
    }

    public BigDecimal getPathProb() {
        if(m_isHazardPath)
            return m_originalPathProb;
        else
            return new BigDecimal(0);
    }

    /**
     * At the moment we only check for reachability of a simple state function given in propositional logic hazard formula contained in spec.
     * TODO: extend to more complec PCTL formulas ==> Has to be done within SpecificationEvaluator
     * @param evaluator smt script for verifying Spec and Path
     */
    private int evaluatePath(SpecificationEvaluator evaluator){
        int idx = 0;
        for (; idx < m_pathSteps.size(); idx++){
            if(evaluator.checkState(m_pathSteps.get(idx).getState())) {
                m_isHazardPath = true;
                return idx;
            }

        }
        return idx;
    }
}
