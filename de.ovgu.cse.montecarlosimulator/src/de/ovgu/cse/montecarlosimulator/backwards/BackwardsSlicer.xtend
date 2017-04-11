package de.ovgu.cse.montecarlosimulator.backwards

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
import java.util.Collection
import java.util.LinkedList
import java.util.List
import java.util.Set
import java.util.HashSet
import de.ovgu.cse.vecs.saml.helper.SamlLogger

class BackwardsSlicer {
	StateMachine ast;
	SMTFormulaCreator creator;
	Term spec;

	new(StateMachine sm) {
		ast = sm
		creator = new SMTFormulaCreator();
		spec = parseSpec(0)

	}

	protected def List<Term> parseDeclarations(int step) {
		SamlAstHelper.collectAllOfType(ast, Declaration).map [ d |
			creator.createTerm(d, step)
		].toList
	}

	protected def Term parseSpec(int step) {
		if (ast.spec.get(0).content instanceof Next) {
			creator.step = step
			creator.createTerm((ast.spec.get(0).content as Next).formula)
		} else {
			creator.createTerm(ast.spec.get(0).content)
		}
	}

	protected def Collection<Collection<Pair<Update, ProbabilisticAssignment>>> collectApplicableRules(
		UpdateRuleAnalyzer analyzer) {
		analyzer.collectApplicableProbabilisticAssignment(ast)
	}

	def List<List<ProbabilisticAssignment>> doSteps1(int k) {
		val List<List<ProbabilisticAssignment>> returnList = new LinkedList

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val declarations0 = parseDeclarations(0)
		declarations0.forEach [ d |
			creator.s.assertTerm(d)
		]
		creator.s.assertTerm(spec)

		for (var int currentStep = 0; currentStep < k; currentStep++) {
			val declarations = parseDeclarations(currentStep + 1)
			declarations.forEach [ d |
				creator.s.assertTerm(d)
			]

			creator.step = currentStep
			val Multimap<Component, Update> applicableTransitions = analyzer.
				calculateApplicableTransitionMultiMapForCurrentStep(ast)
			val returnProbAssignsOnPath = analyzer.collectApplicableProbasssignmentsRules(applicableTransitions)
			returnList.add(returnProbAssignsOnPath)
			
			applicableTransitions.asMap.forEach [ component, updates |
				var disjunctionTerm = creator.s.term("false")
				for (Update update : updates) {
					val updateTerm = creator.createTerm(update)
					disjunctionTerm = creator.s.term("or", disjunctionTerm, updateTerm)
				}
				creator.s.assertTerm(disjunctionTerm)
			]
			SamlLogger.SIMULATOR.info("step " + currentStep + " finished")
		}

		return returnList
	}

	def Set<ProbabilisticAssignment> doSteps(int k) {
		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val declarations0 = parseDeclarations(0)
		declarations0.forEach [ d |
			creator.s.assertTerm(d)
		]
		creator.s.assertTerm(spec)

		val returnProbAssignsOnPath = new HashSet

		for (var int currentStep = 0; currentStep < k; currentStep++) {
			val declarations = parseDeclarations(currentStep + 1)
			declarations.forEach [ d |
				creator.s.assertTerm(d)
			]

			creator.step = currentStep
			val Multimap<Component, Update> applicableTransitions = analyzer.
				calculateApplicableTransitionMultiMapForCurrentStep(ast)
			returnProbAssignsOnPath += analyzer.collectApplicableProbasssignmentsRules(applicableTransitions)

			applicableTransitions.asMap.forEach [ component, updates |
				var disjunctionTerm = creator.s.term("false")
				for (Update update : updates) {
					val updateTerm = creator.createTerm(update)
					disjunctionTerm = creator.s.term("or", disjunctionTerm, updateTerm)
				}
				creator.s.assertTerm(disjunctionTerm)
			]
		}

		return returnProbAssignsOnPath
	}

}
