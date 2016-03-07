package de.ovgu.cse.montecarlosimulator.pathSimulation.simulation;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class DecisionForForwardIteration implements DecisionStrategy{
	
	private HashMap<Component, Integer> choice;
	private List<Component> actualComponent;
	
	
	public DecisionForForwardIteration(){
		this.actualComponent = new LinkedList<Component>();
		choice = new HashMap<Component, Integer>();
	}
	
	public void setChoice(HashMap<Component, Integer> choice){
		this.choice = choice;
	}
	
	// returns the LAST used componends
	public List<Component> getActualComponent(){
		return actualComponent;
	}
	
	public void clearComponentList(){
		this.actualComponent.clear();
	}
	

	@Override
	public Decision makeDecision(Map<Component, Update> activeUpdates) {
        Decision returnDecision = new Decision();
        for( Component component : activeUpdates.keySet()){
   
            Update curUpdate = activeUpdates.get( component );
//            System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
//            System.out.println(NodeModelUtils.getTokenText(NodeModelUtils.getNode(curUpdate)));
            List<ProbabilisticAssignment> probAssigns = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class);

            this.actualComponent.add(component);
            
            returnDecision.putComponentAssignments(component, probAssigns.get(choice.get(component)).getNextStateAssignments());
        }
        System.out.println("___");    
        return returnDecision;
	}

}
