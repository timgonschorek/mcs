package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment;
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
            //System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            //System.out.println(NodeModelUtils.getTokenText(NodeModelUtils.getNode(curUpdate)));
            List<ProbabilisticAssignment> probAssigns = EcoreUtil2.getAllContentsOfType(curUpdate, ProbabilisticAssignment.class);
           /* Iterator<ProbabilisticAssignment> iter = probAssigns.iterator();
            // proxy probAssigns have no probability -> nullpointer exception
            
            if(probAssigns.size() > 1){
            	while(iter.hasNext()){
            		ProbabilisticAssignment temp = iter.next();
            		if(temp.isIgnored()){
            			iter.remove();
            		}
            	}
            }
            */
            this.actualComponent.add(component);
            
            EList<Declaration> list = component.getContent().getDeclaration();
//            System.out.println("listSize: " + list.size());
//            System.out.println("probAssignsSize: " + probAssigns.size());
//            System.out.println(probAssigns.get(0).getNextStateAssignments().getNextStateAssignment().get(0).getValue());
            
            	//for(Declaration dec : list)
            	//{	
            
            // prevent running endless (only one is used, the others are incremented)
            for(Declaration dec : list){
            	probAssigns.get(choice.get(dec));
            }
            		Declaration dec = list.get(0);
            		// TODO: vergleich mit State vllt einfach in die Decision packen -> spart das zurück gehen etc, sofert man auf die Declaration etc zugreifen kann
            		// dann einfach hier gucken welche passen und setzen... 
            		
            		/*
            		EList<NextStateAssignment> list2 = probAssigns.get(choice.get(dec)).getNextStateAssignments().getNextStateAssignment();
            		if(list2.get(0).getNewState() != null){
            			if(list2.size() > 1){
            				System.out.println("****");
            				System.out.println("More then one nextStateAssignment");
            				for(NextStateAssignment nsa : list2){
                    			Declaration decl = nsa.getNewState().getRef();
                    			System.out.println("Decl: " + decl.getName() + " " +  decl.getNumericValue());
            				}
            					
            				System.out.println("****");
            			}
            			else{
            				Declaration decl = list2.get(0).getNewState().getRef();
            				System.out.println("Decl: " + decl.getName() + " " +  decl.getNumericValue());
            			}

            		}
            		else{
            			System.out.println("NULL");
            		}
            		//System.out.println("ProbAssign " + probAssigns.get(choice.get(dec)));
            		System.out.println("Choice.get(dec): " + choice.get(dec));*/
            		returnDecision.putComponentAssignments(component, probAssigns.get(choice.get(dec)).getNextStateAssignments());
            	//}
        }
        System.out.println("___");    
        return returnDecision;
	}

}
