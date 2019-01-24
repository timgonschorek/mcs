package de.ovgu.cse.montecarlosimulator.sampling;

import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import org.eclipse.xtext.EcoreUtil2;

import java.math.BigDecimal;

/**
 * \brief Wrapper class for the mapping of SimulatorHistoryState and the corresponding decision lead to this state.
 *
 * We put this in a separated list to avoid to access a map with a class key.
 */
@Deprecated
public class PathStep{
    private SimulatorHistoryState m_state;
    private Decision m_decision;
    private BigDecimal m_originalStateProb;
    private BigDecimal m_samplingStateProb;

    PathStep(SimulatorHistoryState state, Decision decision){

        this.m_decision = decision;
        checkIntegritiy();
        this.m_state = state;
        calcProbability();
    }

    SimulatorHistoryState getState(){   return m_state;    }

    Decision getDecision(){ return m_decision;  }

    BigDecimal getOriginalProbability(){  return m_originalStateProb;  }
    BigDecimal getSamplingProbability(){  return m_samplingStateProb;  }

    private void calcProbability(){
        m_originalStateProb = new BigDecimal(1);
        m_samplingStateProb = new BigDecimal(1);

        for (ProbabilisticAssignment prob : m_decision.getProbabilisticAssignments()) {
            m_originalStateProb = m_originalStateProb.multiply(ValueParseHelper.getProbabilityValue(prob));
            if(prob.getModifiedProbability() != null){
                m_samplingStateProb = m_samplingStateProb.multiply(prob.getModifiedProbability());
            }//else nothing happens since 1 is returned which is the neutral element for the multiplication
        }
    }

    /**
     * Due to the fact that the used decision strategy has problems with evaluation updates with nondeterministic
     * assignments as grammar parenthesis wrappers we must check whether on of the prob assigns is in fact interpreted
     * as a nondeterministic assignment and therefore no probabilistic decision was chosen.
     * At the moment we find such a problem we throw an exception. At the moment, this erroneous situation has to be
     * covered in the model by not using unnecessary parenthesis around assignments.
     *
     * @return  whether the model is valid
     */
    boolean checkIntegritiy(){
        for (ProbabilisticAssignment prob : this.m_decision.getProbabilisticAssignments()) {
            for (ProbabilisticAssignments paS : EcoreUtil2.getAllContentsOfType(prob, ProbabilisticAssignments.class)){
                if(paS.getProbabilisticAssignment().size()>1) {
                    System.err.println("Invalid decision due to a unevaluated probassignments wrapped within a nondeterministic assignment");
                    return false;
                }
            }
        }
        return true;
    }
}