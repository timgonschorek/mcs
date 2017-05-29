package de.ovgu.cse.montecarlosimulator.backwards

import com.google.common.collect.ArrayListMultimap
import com.google.common.collect.Multimap
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Component
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Next
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.util.ArrayList
import java.util.Collection
import java.util.List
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

	def List<List<ProbabilisticAssignment>> doSimulationSteps(int runs, int length) {
		val List<List<ProbabilisticAssignment>> result = new ArrayList
		for (var run = 0; run < runs; run++) {
			result += doSteps(length)
		}
		result
	}

	def List<ProbabilisticAssignment> doSteps(int k) {
		creator.s.push(1)

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val List<ProbabilisticAssignment> applicableAssignments = new ArrayList
		var Multimap<Component, Pair<Update, ProbabilisticAssignment>> applicableTransitions = ArrayListMultimap.create
		for (var step = 0; step < k; step++) {
			if (step == 0) {
				creator.s.push(1)
				creator.s.assertTerm(spec)
			}
			
			applicableTransitions = analyzer.calculateApplicableProbAssignsMultiMapForCurrentStep(ast)
			creator.s.pop(1)
			
			creator.s.push(1)
			applicableTransitions.asMap.forEach [ component, updates |
				val transition = getRandomObject(updates)
				val conditionTerm = creator.createTerm(transition.key.condition)
				creator.s.assertTerm(conditionTerm)
				applicableAssignments.add(transition.value)
			]
			
		}

		creator.s.pop(2)

		return applicableAssignments
	}

	def private <T> T getRandomObject(Collection<T> from) {
		var Random rnd = new Random()
		var int i = rnd.nextInt(from.size())
		from.toArray().get(i) as T
	}

}
