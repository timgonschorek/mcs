package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class DecisionForForwardIteration implements DecisionStrategy {

	private HashMap<Component, Integer> choice;
	private List<Component> actualComponent;

	public DecisionForForwardIteration() {
		this.actualComponent = new ArrayList<Component>();
		choice = new HashMap<Component, Integer>();
	}

	public void setChoice(HashMap<Component, Integer> choice) {
		this.choice = choice;
	}

	// returns the LAST used componends
	public List<Component> getActualComponent() {
		return actualComponent;
	}

	public void clearComponentList() {
		this.actualComponent.clear();
	}

	@Override
	public Decision makeDecision(Map<Component, Update> activeUpdates) {
		Decision returnDecision = new Decision();
		for (Entry<Component, Update> entry : activeUpdates.entrySet()) {
			Update curUpdate = entry.getValue();
			Component component = entry.getKey();

			actualComponent.add(component);
			List<ProbabilisticAssignment> allProbAssignments = EcoreUtil2.getAllContentsOfType(curUpdate,
					ProbabilisticAssignment.class);
			List<ProbabilisticAssignment> probAssigns = filterValidAssignments(allProbAssignments);
			// List<ProbabilisticAssignment> probAssigns = allProbAssignments;
			if (choice.get(component) != null && probAssigns.get(choice.get(component)) != null) {
				returnDecision.putComponentAssignments(component,
						probAssigns.get(choice.get(component)).getNextStateAssignments());
			}

		}
		return returnDecision;
	}

	/**
	 * For every valid {@link ProbabilisticAssignment}
	 * {@link EcoreUtil2#getAllContents(java.util.Collection)} returns an
	 * invalid one. The invalid {@link ProbabilisticAssignment} is specified by
	 * a probability is set to null.
	 * 
	 * @TODO outsource this to an util class & try to generalize
	 * @return
	 */
	private List<ProbabilisticAssignment> filterValidAssignments(List<ProbabilisticAssignment> allProbAssignments) {
		List<ProbabilisticAssignment> validAssignments = new ArrayList<>();
		for (ProbabilisticAssignment probAssignment : allProbAssignments) {
			if (probAssignment.getNextStateAssignments().getNextStateAssignment().size() > 0) {
				validAssignments.add(probAssignment);
			}
		}
		return validAssignments;
	}

}
