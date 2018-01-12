package de.ovgu.cse.montecarlosimulator.backwards

import com.google.common.collect.ArrayListMultimap
import com.google.common.collect.Multimap
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Component
import de.ovgu.cse.vecs.saml.saml.Expression
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.SamlFactory
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.uni_freiburg.informatik.ultimate.logic.Script
import de.uni_freiburg.informatik.ultimate.logic.Script.LBool
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.util.ArrayList
import java.util.Collection
import java.util.HashSet
import java.util.List
import java.util.Map
import java.util.Map.Entry
import de.ovgu.cse.vecs.saml.modification.translation.SamlDetailFormatter

class UpdateRuleAnalyzer {
	extension Script s;
	extension SMTFormulaCreator c
	extension SamlFactory f = SamlFactory.eINSTANCE

	new(Script script, SMTFormulaCreator creator) {
		s = script
		c = creator
	}

	def Collection<Collection<Pair<Update, ProbabilisticAssignment>>> collectApplicableProbabilisticAssignment(
		StateMachine ast) {
		val updates = collectApplicableUpdateRules(ast)
		return collectApplicableProbabilisticAssignment(updates)
	}

	def Multimap<Component, Update> calculateApplicableTransitionMultiMapForCurrentStep(StateMachine ast) {
		val Multimap<Component, Update> applicableRules = ArrayListMultimap.create
		var components = SamlAstHelper.collectAllOfType(ast, Component)

		components.forEach [ component |
			val c = component
			c.content.update.forEach [ u |
				push(1)
				val updateTerm = createTerm(u)
				assertTerm(updateTerm)
				val res = checkSat
				if (res == LBool.SAT) {
					applicableRules.put(c, u)
				}
				pop(1)
			]
			if (applicableRules.get(c).empty) {
				new IllegalStateException
			}
		]
		applicableRules
	}

	def Multimap<Component, TransitionState> calculateApplicableTransitionMultiMapForCurrentStep(Expression condition,
		StateMachine ast, List<ProbabilisticAssignment> preOccuringRules) {
		val Multimap<Component, TransitionState> applicableRules = ArrayListMultimap.create
		var components = SamlAstHelper.collectAllOfType(ast, Component)
		push(1)
		val conditionTerm = createTerm(condition)
		assertTerm(conditionTerm)

		components.forEach [ component |
			val c = component
			c.content.update.forEach [ u |
				val probassignments = ProbabilityExtractor.extractFilteredProbabilisticAssignments(u)
				for (ProbabilisticAssignment pAssign : probassignments) {
					push(1)
					val updateTerm = createTerm(u, pAssign)
					assertTerm(updateTerm)
					val res = checkSat
					if (res == LBool.SAT) {
						applicableRules.put(c, TransitionState.of(u, preOccuringRules, pAssign))
					}
					pop(1)
				}
			]
		]
		pop(1)
		applicableRules
	}

	def Multimap<Component, Pair<Update, ProbabilisticAssignment>> calculateApplicableProbAssignsMultiMapForCurrentStep(
		StateMachine ast) {
		val Multimap<Component, Pair<Update, ProbabilisticAssignment>> applicableRules = ArrayListMultimap.create
		var components = SamlAstHelper.collectAllOfType(ast, Component)

		components.forEach [ component |
			val c = component
			c.content.update.forEach [ u |

				SamlAstHelper.collectAllOfType(u, ProbabilisticAssignment).forEach [ probAssign |
					if (!SamlAstHelper.findParentOfType(probAssign, ProbabilisticAssignment).isPresent) {
						push(1)
						val pAssignTerm = createTerm(u, probAssign)
						assertTerm(pAssignTerm)
						val res = checkSat
						if (res == LBool.SAT) {
							applicableRules.put(c, Pair.of(u, probAssign))
						}
						pop(1)
					}

				]
			]
			if (applicableRules.get(c).empty) {
				new IllegalStateException
			}
		]
		applicableRules
	}

	def Collection<Collection<Update>> collectApplicableUpdateRules(StateMachine ast) {
		val Multimap<Component, Update> applicableRules = calculateApplicableTransitionMultiMapForCurrentStep(ast)

		val Collection<Collection<Update>> headSet = new HashSet
		val Collection<Update> initialSet = new HashSet
		headSet.add(initialSet)

		applicableRules.asMap.entrySet.forEach [ component |
			val oldHeadSet = new HashSet(headSet)
			headSet.clear

			component.value.forEach [ updateRule |
				oldHeadSet.forEach [ updateSet |
					val newUpdateSet = new HashSet(updateSet)
					newUpdateSet.add(updateRule)
					headSet.add(newUpdateSet)
				]
			]
		]

		return headSet
	}

	def List<Pair<Update, ProbabilisticAssignment>> collectApplicableProbasssignmentsRules(
		Multimap<Component, Update> applicableRules) {
		val List<Pair<Update, ProbabilisticAssignment>> resultList = new ArrayList

		applicableRules.asMap.entrySet.forEach [ component |
			component.value.forEach [ updateRule |
				val probassignments = SamlAstHelper.collectAllOfType(updateRule, ProbabilisticAssignment)
				for (ProbabilisticAssignment pAssign : probassignments) {
					if (!SamlAstHelper.findParentOfType(pAssign, ProbabilisticAssignment).isPresent) {
						push(1)
						val updateTerm = createTerm(updateRule, pAssign)
						assertTerm(updateTerm)
						val res = checkSat
						if (res == LBool.SAT) {
							resultList += Pair.of(updateRule, pAssign)
						}
						pop(1)
					}
				}
			]
		]

		return resultList
	}

	def Collection<Collection<Pair<Update, ProbabilisticAssignment>>> collectApplicableProbabilisticAssignment(
		Collection<Collection<Update>> applicableUpdates) {
		val Collection<Collection<Pair<Update, ProbabilisticAssignment>>> applicableProbAssigns = new HashSet

		for (Collection<Update> updateCollectionSet : applicableUpdates) {
			val probAssignCollection = new HashSet
			for (Update u : updateCollectionSet) {
				val probassignments = SamlAstHelper.collectAllOfType(u, ProbabilisticAssignment)
				for (ProbabilisticAssignment pAssign : probassignments) {
					if (!SamlAstHelper.findParentOfType(pAssign, ProbabilisticAssignment).isPresent) {
						push(1)
						val updateTerm = createTerm(u, pAssign)
						assertTerm(updateTerm)
						val res = checkSat
						if (res == LBool.SAT) {
							probAssignCollection += Pair.of(u, pAssign)
						}
						pop(1)

					}
				}
			}
			applicableProbAssigns.add(probAssignCollection)
		}
		return applicableProbAssigns
	}

	def Term parseFailureMode(Map<Component, Boolean> mode, int step) {
		val old_step = c.step
		c.force = true
		c.step = step + 1
		var resultTerm = term("true")
		for (Entry<Component, Boolean> entry : mode.entrySet) {
			val componentDeclarationQualifier = createVariableQualifier => [
				element = createVariableReference => [
					ref = entry.key.content.declaration.last
				]
			]
			c.step = step
			c.step = step + 1
			val componentDeclarationTermNext = createTerm(componentDeclarationQualifier)
			var componentTerm = term("true")
			if (entry.value) {
				componentTerm = term(">", decimal("1"), componentDeclarationTermNext)
				//val termCurrent = term("=", decimal("1"), componentDeclarationTermCurrent)
				//componentTerm = term("or", termNext, term("and", term("not", termNext), termCurrent))
			// componentTerm = term("=", decimal("1"), componentDeclarationTerm)
			}
			resultTerm = term("and", resultTerm, componentTerm)
		}
		c.step = old_step
		c.force = false
		return resultTerm
	}

	def boolean checkApplicableRulesForFailureMode(List<Pair<Update, ProbabilisticAssignment>> returnProbAssignsOnPath,
		Map<Component, Boolean> mode, int step) {
		push(1)
		val modeTerm = parseFailureMode(mode, step)
		assertTerm(modeTerm)
		for (Pair<Update, ProbabilisticAssignment> pair : returnProbAssignsOnPath) {
			push(1)
			val assignmentTerm = createTerm(pair.key, pair.value)
			assertTerm(assignmentTerm)
			val res = checkSat
			if (res != LBool.SAT) {
				val componentForUpdate = SamlAstHelper.getParentOfType(pair.key.eContainer, Component)
				if (!componentForUpdate.name.contains("fail_")) {
					print(SamlDetailFormatter.prettyPrint(pair.key))
					return true
				}
			}
			pop(1)
		}
		pop(1)
		return false
	}

}
