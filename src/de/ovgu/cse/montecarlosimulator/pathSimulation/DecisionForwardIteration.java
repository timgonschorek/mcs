package de.ovgu.cse.montecarlosimulator.pathSimulation;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.eclipse.xtext.EcoreUtil2;

import de.ovgu.cse.montecarlosimulator.util.SamlUtil;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.NextStateAssignments;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.decision.Decision;
import de.ovgu.cse.vecs.saml.simulator.decision.DecisionStrategy;

public class DecisionForwardIteration implements DecisionStrategy {

	Map<Component, ProbabilisticAssignment> selectedAssignments = new HashMap<>();

	@Override
	public Decision makeDecision(Map<Component, Update> activeUpdates) {
		if (selectedAssignments.isEmpty()) {
			initFirstAssignments(activeUpdates.values());
		}
		final Decision decision = new Decision();
		for (Entry<Component, Update> entry : activeUpdates.entrySet()) {
			NextStateAssignments nextAssignments = selectedAssignments.get(entry.getValue()).getNextStateAssignments();
			decision.putComponentAssignments(entry.getKey(), nextAssignments);
		}
		return decision;
	}

	/**
	 * Initializes {@link #selectedAssignments} by putting first
	 * {@link ProbabilisticAssignment} to {@link Update}.
	 * 
	 * @param updates
	 *            current active {@link Update} rules
	 */
	private void initFirstAssignments(Collection<Update> updates) {
		for (Update update : updates) {
			List<ProbabilisticAssignment> probs = EcoreUtil2.getAllContentsOfType(update,
					ProbabilisticAssignment.class);
			ProbabilisticAssignment firstAssign = SamlUtil.filterAssignments(probs).get(0);
			Component component = (Component) update.eContainer().eContainer();
			selectedAssignments.put(component, firstAssign);
		}
	}

	public Map<Component, ProbabilisticAssignment> getSelectedAssignments() {
		return selectedAssignments;
	}

	public void setSelectedAssignments(Map<Component, ProbabilisticAssignment> assignments) {
		selectedAssignments = assignments;
	}

	public void clearSelectedAssignments() {
		selectedAssignments.clear();
	}

}
