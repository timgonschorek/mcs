package de.ovgu.cse.montecarlosimulator.simulator.decisionstrategy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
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
            
            List<ProbabilisticAssignment> allContentsOfType = EcoreUtil2.getAllContentsOfType(curUpdate, 
            		ProbabilisticAssignment.class);
            List<ProbabilisticAssignment> filteredContentsOfType = new ArrayList<>();
            
            for (ProbabilisticAssignment temp : allContentsOfType) {
            	if(!temp.isIgnored()){
            		filteredContentsOfType.add(temp);
            	}
            }
			int numberProbAssignments = filteredContentsOfType.size();
            
            double random = Math.random();
            double stepSize = (double)1/(double)numberProbAssignments;
            int step = 0;
            double currentValue = 0;
            System.out.println("random: " + random + " numberProbAssignmets: " + numberProbAssignments);
            while( currentValue < random ){
                currentValue += stepSize;
                step++;
            }
           System.out.println(stepSize);
           System.out.println(step);
           returnDecision.putComponentAssignments(component, filteredContentsOfType.get(step - 1).getNextStateAssignments());
        }
            
        return returnDecision;
    }

}
