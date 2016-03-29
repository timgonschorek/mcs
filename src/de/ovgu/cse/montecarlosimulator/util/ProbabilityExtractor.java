package de.ovgu.cse.montecarlosimulator.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;

public class ProbabilityExtractor {
	
	/**
	 * all available probabilities from transition rules
	 */
	private double p[] = null;
	
	/**
	 * interconnections between probabilities, i.e., which props are within the
	 * same probAssignments
	 * */
	private int pv[] = null;
	
	/**
	 * 1 for probs that can be changed, 0 for non-changeable
	 */
	private int pl[] = null;
	
	private List<Component> componentList;
	
	private HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;
	
	private int transitionCount = 0;
	
	public int getTransitionCount(){
		if(transitionCount == 0){
			throw new IllegalArgumentException("TransitionCount not set!");
		}
		return transitionCount;
	}
	
	public HashMap<ProbabilisticAssignment, Integer> getProbAssignToIndex(){
		return probAssignToIndex;
	}

	public double[] p() {
		return p;
	}
	
	public int[] pv() {
		return pv;
	}
	
	public int[] pl() {
		return pl;
	}
	
	/**
	 * Sets the p vectors: P holds the probabilities of every update of the
	 * model pv holds the distributions of every probability (probabilities of
	 * one update are in one distribution) pl holds the
	 * @param system 
	 */
	public void initPvectors(SamlSystem system) {
		componentList = EcoreUtil2.getAllContentsOfType(system.getAst(), Component.class);
		probAssignToIndex = new HashMap<>();
		
		transitionCount = countTransitions();

		// initialize p, pv and pl
		p = new double[transitionCount];
		pv = new int[transitionCount];
		pl = new int[transitionCount];
		
		int index = 0;
		int distr = 0;
		
		for(Component component : componentList)
		{
			EList<Update> updateListOfCompI = component.getContent().getUpdate();

			// put values in p, pv and pl
			for(int i = 0; i < updateListOfCompI.size(); ++i)
			{
				// get all probAssigns of the Update of one component
				List<ProbabilisticAssignment> PAList = EcoreUtil2.getAllContentsOfType(updateListOfCompI.get(i), ProbabilisticAssignment.class);
				distr++;

				// delete the "isIgnored" if it is not the only one
				List<ProbabilisticAssignment> filteredPAList = new ArrayList<>();
				if(PAList.size() >= 2){
					for(ProbabilisticAssignment tempPa : PAList)
					{
						if(!tempPa.isIgnored())
						{
							filteredPAList.add(tempPa);
						}
					}
				}
				else{
					filteredPAList = PAList;
				}
				
				for(ProbabilisticAssignment pa : filteredPAList)
				{
				
					// if more then 1 probabilities are in the list, they are allowed to be changed -> 1
					if(filteredPAList.size() == 1)
					{
						pl[index] = 0;
						
						// each Transition gets a new distribution
						pv[index] = distr;
						
						if(pa.isIgnored())
						{
							p[index] = 1.0;
						}
						else
						{
							p[index] = pa.getNumericValue().doubleValue();
						}
						
						// save the index of every ProbabilisticAssignment (for pt)
						probAssignToIndex.put(pa, index);
						
						index++;
						
					}
					// except it is ignored
					else
					{
						if(pa.getNumericValue().doubleValue() == 0.0)
						{
							throw new IllegalArgumentException("Has Probs with 0.0: " + NodeModelUtils.getTokenText(NodeModelUtils.getNode(updateListOfCompI.get(i))) + " i: " + i);
						}
							
						pl[index] = 1;
						
						// each Transition gets a new distribution
						pv[index] = distr;
						
						// put the probabilities
						p[index] = pa.getNumericValue().doubleValue();
						
						// save the index of every ProbabilisticAssignment (for pt)
						probAssignToIndex.put(pa, index);
						
						index++;
					}
				}
			}
		}
	}
	
	/**
	 * counts the transitions (number of probabilisticAssignment out of every
	 * Update) if there are more then one, it is checked, if there is a
	 * probAssign with a doubleValue of 0.0 (which the Optimizer can't handle if
	 * it's used)
	 * 
	 * @return number of transitions
	 */
	private int countTransitions() {

		int transitionCount = 0;
		for (Component comp : componentList) {
			EList<Update> updateListOfCompI = comp.getContent().getUpdate();

			for (Update update : updateListOfCompI) {
				// count all probAssigns (if they are ignored they only get
				// counted, if they are the only one)
				// transitionCount += EcoreUtil2.getAllContentsOfType(update,
				// ProbabilisticAssignment.class).size();
				List<ProbabilisticAssignment> probAssignsOfUpdate = EcoreUtil2.getAllContentsOfType(update,
						ProbabilisticAssignment.class);
				if (probAssignsOfUpdate.size() > 1) {
					for (ProbabilisticAssignment pa : probAssignsOfUpdate) {
						if (!pa.isIgnored() && pa.getNumericValue().doubleValue() != 0.0) // TODO: 0.0 rauslassen?
						{
							transitionCount++;
						}
					}
				} else {
					transitionCount++;
				}
			}
		}
		return transitionCount;
	}
}
