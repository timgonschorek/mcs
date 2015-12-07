package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class DecisionForForwardIteration implements DecisionStrategy{
	
	private int choice;
	private Component actualComponent;
	
	void setChoice(int i){
		this.choice = i;
	}
	
	Component getActualComponent(){
		return actualComponent;
	}
	

	@Override
	public Decision makeDecision(Map<Component, Update> activeUpdates) {
        Decision returnDecision = new Decision();
        
        for( Component component : activeUpdates.keySet() ){
            Update curUpdate = activeUpdates.get( component );
            
            List<ProbabilisticAssignment> allContentsOfType = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class);
            Iterator<ProbabilisticAssignment> iter = allContentsOfType.iterator();
            
            while(iter.hasNext()){
            	ProbabilisticAssignment temp = iter.next();
            	if(temp.isIgnored()){
            		iter.remove();
            	}
            }
            
            //TODO: Problem, ist immer der das letzte Component aus activeUpdates.keySet()
            this.actualComponent = component;
            returnDecision.putComponentAssignments(component, allContentsOfType.get(choice).getNextStateAssignments());
        }
            
        return returnDecision;
	}

}
