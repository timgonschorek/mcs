package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class DecisionForForwardIteration implements DecisionStrategy{
	
	private HashMap<Declaration, Integer> choice;
	private List<Component> actualComponent;
	
	public DecisionForForwardIteration(){
		this.actualComponent = new LinkedList<Component>();
		choice = new HashMap<Declaration, Integer>();
	}
	
	void setChoice(HashMap<Declaration, Integer> choice){
		this.choice = choice;
	}
	
	/*
	 * returns the LAST used componends
	 */
	List<Component> getActualComponent(){
		return actualComponent;
	}
	
	void clearComponentList(){
		this.actualComponent.clear();
	}
	

	@Override
	public Decision makeDecision(Map<Component, Update> activeUpdates) {
        Decision returnDecision = new Decision();
        for( Component component : activeUpdates.keySet()){
   
            Update curUpdate = activeUpdates.get( component );
            List<ProbabilisticAssignment> probAssigns = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class);
            Iterator<ProbabilisticAssignment> iter = probAssigns.iterator();
            
            while(iter.hasNext()){
            	ProbabilisticAssignment temp = iter.next();
            	if(temp.isIgnored()){
            		iter.remove();
            	}
            }
            
            this.actualComponent.add(component);

            EList<Declaration> list = component.getContent().getDeclaration();
            for(Declaration dec : list){
            	returnDecision.putComponentAssignments(component, probAssigns.get(choice.get(dec)).getNextStateAssignments());
            }
            
            
        }
            
        return returnDecision;
	}

}
