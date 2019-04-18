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

@Deprecated
public class Path {

    private List<PathStep> m_pathSteps;
    private SimulatorHistory m_simulatorHistory;
    private BigDecimal m_originalPathProb;
    private BigDecimal m_samplingPathProb;
    private BigDecimal m_ratio;
    private Boolean m_pathClosed = false;
    private Boolean m_isHazardPath = false;
    private SpecificationEvaluator m_evaluator;

    public Path(SpecificationEvaluator evaluator){
        this.m_pathSteps = new ArrayList<PathStep>();
        this.m_originalPathProb = new BigDecimal(1);
        this.m_samplingPathProb = new BigDecimal(1);
        this.m_evaluator = evaluator;
    }


    public BigDecimal getOriginalPathProb() {
        return m_originalPathProb;
    }


    public BigDecimal getSamplingPathProb() {
        return m_samplingPathProb;
    }


    public BigDecimal getRatioOfProbs(){  return getPathProb().divide(m_samplingPathProb, RoundingMode.FLOOR); }

    public SpecificationEvaluator getEvaluator(){return this.m_evaluator;}

    public boolean isHazardPath(){return this.m_isHazardPath;}

    public boolean addStep(SimulatorHistoryState state, Decision decision){
        if(!m_evaluator.checkState(state)) {
            PathStep curStep = new PathStep(state, decision);
            this.m_originalPathProb = this.m_originalPathProb.multiply(curStep.getOriginalProbability());
            this.m_samplingPathProb = this.m_samplingPathProb.multiply(curStep.getSamplingProbability());
            System.out.println(curStep.getState().toString());
            this.m_pathSteps.add(curStep);
            return true;
        }else{
            this.m_pathClosed = true;
            this.m_isHazardPath = true;
            return false;
        }
    }


    /**
     * This method is used to close the path, i.e., no more steps are added and the calculation of probabilities etc. can
     * be started.
     */
    @Deprecated
    public boolean closePath(SpecificationEvaluator evaluator){

        this.m_pathClosed = true;
        int step = evaluatePath(evaluator);
        if(step < m_pathSteps.size()-1){
            this.m_originalPathProb = new BigDecimal(1);
            this.m_samplingPathProb = new BigDecimal(1);
            for (int i = 0; i <= step; i++){
                this.m_originalPathProb = this.m_originalPathProb.multiply(this.m_pathSteps.get(i).getOriginalProbability());
                this.m_samplingPathProb = this.m_samplingPathProb.multiply(this.m_pathSteps.get(i).getSamplingProbability());
            }
        }

        m_ratio = m_originalPathProb.divide(m_samplingPathProb, RoundingMode.FLOOR);
        return this.m_isHazardPath;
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
    @Deprecated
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
