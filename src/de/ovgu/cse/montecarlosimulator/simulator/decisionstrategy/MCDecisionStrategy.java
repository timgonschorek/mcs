package de.ovgu.cse.montecarlosimulator.simulator.decisionstrategy;

import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class MCDecisionStrategy implements DecisionStrategy{

    @Override
    public Decision makeDecision(Map<Component, Update> activeUpdates){
        Decision returnDecision = new Decision();
        
        for( Component component : activeUpdates.keySet() ){
            Update curUpdate = activeUpdates.get( component );
            int numberProbAssignments = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class).size();
            
            double random = Math.random();
            double stepSize = (double)1/(double)numberProbAssignments;
            int step = 0;
            double currentValue = 0;
            while( currentValue < random ){
                currentValue += stepSize;
                step++;
            }
           
           returnDecision.putComponentAssignments(component, EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class).get(step).getNextStateAssignments());
        }
            
        return returnDecision;
    }

}
