package de.ovgu.cse.montecarlosimulator.backwards

import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Comparison
import de.ovgu.cse.vecs.saml.saml.Component
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Expression
import de.ovgu.cse.vecs.saml.saml.NewState
import de.ovgu.cse.vecs.saml.saml.Next
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.ovgu.cse.vecs.saml.saml.VariableQualifier
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.util.ArrayList
import java.util.Arrays
import java.util.Collection
import java.util.Collections
import java.util.HashSet
import java.util.List
import java.util.Set
import java.math.BigDecimal

class BackwardsAnalyzer {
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

	def Set<Set<ProbabilisticAssignment>> collect(Comparison c) {
	}

	def List<List<ProbabilisticAssignment>> doSteps1(int k) {

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val declarations0 = parseDeclarations(0)
		declarations0.forEach [ d |
			creator.s.assertTerm(d)
		]

		val rules = calcForCondition(analyzer, (ast.spec.get(0).content as Next).formula, Collections.emptyList)
		val probAssignList = rules.head.map [ rule |
			Arrays.asList(rule.newAssignment)
		].toList
		val a = new ArrayList
		a.addAll(probAssignList)
		val allRules = rules.head.map [ rule |
			rule.newAssignment
		].toSet
		return calcForProbAssigns(analyzer, rules, 1, 2)
	}

	def List<List<ProbabilisticAssignment>> calcForProbAssigns(UpdateRuleAnalyzer analyzer,
		Set<List<TransitionState>> applicableRules, int currentStep, int bound) {

		val probassigns_ = new ArrayList
		applicableRules.forEach [ rules |
			rules.forEach [ rule |
				val calculatedApplicableRulesPerComponent = calcForCondition(analyzer, rule.update.condition,
					rule.preOccuringRules)
				val filteredCalculatedRules = calculatedApplicableRulesPerComponent
//				val filteredCalculatedRules = calculatedApplicableRulesPerComponent.map [ elem |
//					elem.filter [ calculatedRule |
//						!allRules.contains(calculatedRule.newAssignment)
//					].toList
//				].toSet
				print(filteredCalculatedRules)

				if (currentStep + 1 == bound) {
					val x = calcForProbAssigns(analyzer, calculatedApplicableRulesPerComponent, 2, 2)
					print(x)
					probassigns_.addAll(x)
				} else {
					val List<List<ProbabilisticAssignment>> res = new ArrayList
					filteredCalculatedRules.forEach [ filteredCalculatedRule |
						val List<List<ProbabilisticAssignment>> newRes = new ArrayList
						filteredCalculatedRule.forEach [ filteredTransitionRule |
							print(res)
							if (res.empty) {
								newRes.add(filteredTransitionRule.preOccuringRules)
							} else {
								res.forEach [ oldResultRule |
									if (filteredTransitionRule.newAssignment.probability != null &&
										!filteredTransitionRule.newAssignment.probability.equals(BigDecimal.ONE)) {
										val newResultRule = new ArrayList
										newResultRule.addAll(oldResultRule)
										newResultRule.addAll(filteredTransitionRule.preOccuringRules)
										newRes.add(newResultRule)
									} else {
										newRes.add(oldResultRule)
									}
								]
							}
						]
						res.clear
						res.addAll(newRes)
					]
					probassigns_.addAll(res)
				}
			]

		]
		return probassigns_

	}

	def Set<List<TransitionState>> calcForCondition(UpdateRuleAnalyzer analyzer, Expression condition,
		List<ProbabilisticAssignment> preOccuringRules) {
		val result = analyzer.calculateApplicableTransitionMultiMapForCurrentStep(condition, ast, preOccuringRules)
		val varQualis = SamlAstHelper.collectAllOfType(condition, VariableQualifier)

		val rules = new HashSet

		varQualis.forEach [ quali |
			val variable = quali.element.ref
			if (variable instanceof Declaration) {
				val declaration = variable as Declaration
				val updateRules = result.get(declaration.eContainer.eContainer as Component)
				val filteredUpdates = updateRules.filter [ rule |
					val decls = SamlAstHelper.collectAllOfType(rule.newAssignment, NewState)
					return decls.get(0).ref.equals(declaration)
				].toList

				rules.add(filteredUpdates)
			}
		]
		rules
	}
}
