package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.Update
import java.util.ArrayList
import java.util.List
import de.ovgu.cse.vecs.saml.modification.translation.SamlDetailFormatter
import java.math.BigDecimal

class TransitionState {
	public Update update;
	public List<ProbabilisticAssignment> preOccuringRules
	public ProbabilisticAssignment newAssignment

	private new(Update u, List<ProbabilisticAssignment> preOccuringRules, ProbabilisticAssignment newAssignment) {
		this.update = u
		this.preOccuringRules = preOccuringRules
		this.newAssignment = newAssignment
	}

	def static TransitionState of(Update u, List<ProbabilisticAssignment> preOccuringRules,
		ProbabilisticAssignment newAssignment) {
		val newOccuringRules = new ArrayList
		newOccuringRules.addAll(preOccuringRules)
		if (newAssignment.probability != null && !newAssignment.probability.equals(BigDecimal.ONE)) {
			newOccuringRules.add(newAssignment)
		}
		
		return new TransitionState(u, newOccuringRules, newAssignment)
	}
	
	override String toString() {
		return SamlDetailFormatter.prettyPrint(update)
	}
}
