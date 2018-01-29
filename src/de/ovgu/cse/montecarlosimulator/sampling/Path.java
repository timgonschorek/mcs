package de.ovgu.cse.montecarlosimulator.sampling;

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignments;
import de.ovgu.cse.vecs.saml.simulator.Simulator;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryState;
import org.eclipse.xtext.EcoreUtil2;

import java.util.List;

public class Path {
    /**
     * Wrapper class for the mapping of SimulatorHistoryState and the corresponding decision lead to this state. We put
     * this in a seperated list to avoid to access a map with a class key.
     */
    class PathStep{
        private SimulatorHistoryState m_state;
        private Decision m_decision;

        PathStep(SimulatorHistoryState state, Decision decision){

            this.m_decision = decision;

            this.m_state = state;
        }

        /**
         * Due to the fact that the used decision stratedy has problems with evaluation updates with nondeterminisitc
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
    private List<Path> m_pathSteps;
}
