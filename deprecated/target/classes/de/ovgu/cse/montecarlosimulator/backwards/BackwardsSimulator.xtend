package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.util.Collection
import java.util.Collections
import java.util.HashSet
import java.util.LinkedList
import java.util.List
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Next

class BackwardsSimulator {
	StateMachine ast;
	SMTFormulaCreator creator;
	Term spec;

	new(StateMachine sm) {
		ast = sm
		creator = new SMTFormulaCreator();
		spec = parseSpec

		val declarations = parseDeclarations
		declarations.forEach[d |
			creator.s.assertTerm(d)
		]
	}

	protected def List<Term> parseDeclarations() {
		SamlAstHelper.collectAllOfType(ast, Declaration).map[d | 
			creator.createTerm(d)
		].toList
	}

	protected def Term parseSpec() {
		 if (ast.spec.get(0).content instanceof Next) {
		 	creator.createTerm((ast.spec.get(0).content as Next).formula)
		 } else {
		 	creator.createTerm(ast.spec.get(0).content)
		 }
	}

	protected def Collection<Collection<Pair<Update, ProbabilisticAssignment>>> collectApplicableRules(
		UpdateRuleAnalyzer analyzer) {
		analyzer.collectApplicableProbabilisticAssignment(ast)
	}

	def List<List<ProbabilisticAssignment>> doSteps(int k) {
		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)
		var Collection<Collection<Pair<Update, ProbabilisticAssignment>>> applicableRules = new HashSet

		if (k == 0) {
			return Collections.emptyList
		} else {
			creator.s.push(1)
			creator.s.assertTerm(spec)
			applicableRules = collectApplicableRules(analyzer)
			creator.s.pop(1)

			return doSteps(1, k, new LinkedList, applicableRules)
		}
	}

	private def List<List<ProbabilisticAssignment>> doSteps(int i, int k, List<ProbabilisticAssignment> hazard,
		Collection<Collection<Pair<Update, ProbabilisticAssignment>>> applicableRules) {
		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)
		val newHazard = new LinkedList

		if (applicableRules.findFirst[e|e.isEmpty] != null) {
			newHazard.add(hazard)
			return newHazard
		}

		applicableRules.forEach [ entry |
			creator.s.push(1)

			val List<ProbabilisticAssignment> probAssignHazard = new LinkedList
			probAssignHazard.addAll(hazard)
			entry.forEach [ updatePair |
				val updateTermCondition = creator.createTerm(updatePair.key.condition)
				creator.s.assertTerm(updateTermCondition)
				probAssignHazard += updatePair.value
			]

			if (i == k) {
				newHazard.add(probAssignHazard)
				creator.s.pop(1)
			} else {
				val newApplicableRules = collectApplicableRules(analyzer)
				creator.s.pop(1)
				newHazard += doSteps(i + 1, k, probAssignHazard, newApplicableRules)
			}
			val asdasd = newHazard
			print(asdasd)

		]

		return newHazard;

	}

}
