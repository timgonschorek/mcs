package de.ovgu.cse.montecarlosimulator.simulator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.helper.ValueParseHelper;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class MCDecisionStrategy implements DecisionStrategy{

    @Override
    public Decision makeDecision(Map<Component, Update> activeUpdates){
        Decision returnDecision = new Decision();
        
        for(Component component : activeUpdates.keySet() ) {
            Update curUpdate = activeUpdates.get( component );
            
            List<ProbabilisticAssignment> allContentsOfType = EcoreUtil2.getAllContentsOfType(curUpdate, 
            		ProbabilisticAssignment.class);
            List<ProbabilisticAssignment> filteredContentsOfType = new ArrayList<>();
            
            for (ProbabilisticAssignment temp : allContentsOfType) {
            	if(!temp.isIgnored()){
            		filteredContentsOfType.add(temp);
            	}
            }
            
            int step = selectStep(allContentsOfType);
            returnDecision.putComponentAssignments(component, allContentsOfType.get(step).getNextStateAssignments());
        }
            
        return returnDecision;
    }

	private int selectStep(List<ProbabilisticAssignment> filteredContentsOfType) {
		double random = Math.random(); //TODO choose another Random Number Generator?!
		BigDecimal currentProb = BigDecimal.ZERO;
		int step = -1;
		while(currentProb.doubleValue() < random){
			BigDecimal proBigDecimal;
			if (filteredContentsOfType.get(step + 1).getModifiedProbability() != null) {
				proBigDecimal = filteredContentsOfType.get(step + 1).getModifiedProbability();
			} else if (filteredContentsOfType.get(step + 1).getProbability() != null){
		    	proBigDecimal = ValueParseHelper.getNumericValue(filteredContentsOfType.get(step + 1).getProbability());
			}
			else {
		    	proBigDecimal = new BigDecimal("1.0");
			}
			
			currentProb = currentProb.add(proBigDecimal);
		    step++;
		}
		return step;
	}

}
