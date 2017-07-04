package de.ovgu.cse.montecarlosimulator.backwards

import com.google.common.collect.Multimap
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.helper.SamlLogger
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
import de.ovgu.cse.vecs.saml.saml.Comparison
import java.util.Set
import de.ovgu.cse.vecs.saml.saml.VariableQualifier
import java.util.ArrayList
import de.ovgu.cse.vecs.saml.saml.NewState
import de.ovgu.cse.vecs.saml.saml.Expression
import java.util.Arrays
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment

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
		val List<List<ProbabilisticAssignment>> returnList = new LinkedList

		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		val declarations0 = parseDeclarations(0)
		declarations0.forEach [ d |
			creator.s.assertTerm(d)
		]

		val specExpression = ast.spec.get(0).content
		val rules = calcForCondition(analyzer, (ast.spec.get(0).content as Next).formula)
		val probAssignList = rules.map [ rule |
			Arrays.asList(rule.value)
		].toList
		val allRules = rules.map [ rule |
			rule.value
		].toSet
		calcForProbAssigns(analyzer, rules, probAssignList, allRules)
		rules.forEach [ rule |
			val rules1 = calcForCondition(analyzer, rule.key.condition)
		]

		for (var int currentStep = 0; currentStep < k; currentStep++) {
			val declarations = parseDeclarations(currentStep + 1)
			declarations.forEach [ d |
				creator.s.assertTerm(d)
			]

			creator.step = currentStep
			val Multimap<Component, Update> applicableTransitions = analyzer.
				calculateApplicableTransitionMultiMapForCurrentStep(ast)
			val returnProbAssignsOnPath = analyzer.collectApplicableProbasssignmentsRules(applicableTransitions)
			returnList.add(returnProbAssignsOnPath.map[pair|pair.value])

			var disjunctionTerm = creator.s.term("false")
			for (Pair<Update, ProbabilisticAssignment> pair : returnProbAssignsOnPath) {
				val updateTerm = creator.createTerm(pair.key, pair.value)
				disjunctionTerm = creator.s.term("or", disjunctionTerm, updateTerm)
			}
			creator.s.assertTerm(disjunctionTerm)
			SamlLogger.SIMULATOR.info("step " + currentStep + " finished")
		}

		return returnList
	}

	def List<List<ProbabilisticAssignment>> calcForProbAssigns(UpdateRuleAnalyzer analyzer,
		List<Pair<Update, ProbabilisticAssignment>> rules, List<List<ProbabilisticAssignment>> probassigns,
		Set<ProbabilisticAssignment> allRules) {

		val splittedProbAssigns = new ArrayList
		rules.forEach [ rule |
			val calculatedRules = calcForCondition(analyzer, rule.key.condition)
			val filteredCalculatedRules = calculatedRules.filter [ calculatedRule |
				!allRules.contains(calculatedRule.value)
			].toList
			probassigns.forEach [ oldAssigns |
				filteredCalculatedRules.forEach [ calculatedRule |
					val newList = new ArrayList
					newList.addAll(oldAssigns)
					newList.add(calculatedRule.value)
					splittedProbAssigns.add(newList)
					allRules.add(calculatedRule.value)
				]
			]
		]
		return splittedProbAssigns

	}

	def List<Pair<Update, ProbabilisticAssignment>> calcForCondition(UpdateRuleAnalyzer analyzer,
		Expression condition) {
		val result = analyzer.calculateApplicableTransitionMultiMapForCurrentStep(condition, ast)
		val varQualis = SamlAstHelper.collectAllOfType(condition, VariableQualifier)

		val rules = new ArrayList

		varQualis.forEach [ quali |
			val variable = quali.element.ref
			if (variable instanceof Declaration) {
				val declaration = variable as Declaration
				val updateRules = result.get(declaration.eContainer.eContainer as Component)
				val filteredUpdates = updateRules.filter [ rule |
					val decls = SamlAstHelper.collectAllOfType(rule.value, NewState)
					return decls.get(0).ref.equals(declaration) &&
						decls.get(0).ref != (decls.get(0).eContainer as NextStateAssignment).value
				].toList

				rules.addAll(filteredUpdates)
			}
		]
		rules
	}
	
	//TODO
	// Bringe Abhängikeiten zu Components in calcForCondition
	// Merge by Component

}
