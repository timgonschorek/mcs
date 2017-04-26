package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Next
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.util.Collection
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedList
import java.util.List
import java.util.Map
import java.util.stream.IntStream
import java.util.Random

class BackwardsSimulator2 {
	StateMachine ast;
	SMTFormulaCreator creator;
	Term spec;
	Random randomGenerator;

	new(StateMachine sm) {
		ast = sm
		creator = new SMTFormulaCreator();
		spec = parseSpec
		randomGenerator = new Random();

		val declarations = parseDeclarations
		declarations.forEach [ d |
			creator.s.assertTerm(d)
		]
	}

	protected def List<Term> parseDeclarations() {
		SamlAstHelper.collectAllOfType(ast, Declaration).map [ d |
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

	def Collection<ProbabilisticAssignment> doSteps(int k) {
		creator.s.push(1)
		
		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)
		
		var Collection<ProbabilisticAssignment> applicableAssignments = new HashSet
		val Map<Declaration, Integer> currentState = new HashMap
		for (var step = 0; step < k; step++) {
			creator.s.push(1)
			if (step == 0) {
				creator.s.assertTerm(spec)
			} else {
				
			}
			var applicableTransitions = analyzer.calculateApplicableProbAssignsMultiMapForCurrentStep(ast)
			
			//select transition and probassign for every component
			
			applicableTransitions.asMap.forEach[component, updates|
				
			]
			
			creator.s.pop(1)
		}
		
		creator.s.pop(1)
		
		return applicableAssignments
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
