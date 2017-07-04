package de.ovgu.cse.montecarlosimulator.backwards

import com.google.common.collect.ArrayListMultimap
import com.google.common.collect.Multimap
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Component
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.uni_freiburg.informatik.ultimate.logic.Script
import de.uni_freiburg.informatik.ultimate.logic.Script.LBool
import java.util.Collection
import java.util.HashSet
import java.util.LinkedList
import java.util.List
import java.util.Set
import de.ovgu.cse.vecs.saml.saml.Comparison
import de.ovgu.cse.vecs.saml.saml.Expression

class UpdateRuleAnalyzer {
	extension Script s;
	extension SMTFormulaCreator c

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

	def Multimap<Component, Pair<Update, ProbabilisticAssignment>> calculateApplicableTransitionMultiMapForCurrentStep(
		Expression condition, StateMachine ast) {
		val Multimap<Component, Pair<Update, ProbabilisticAssignment>> applicableRules = ArrayListMultimap.create
		var components = SamlAstHelper.collectAllOfType(ast, Component)
		push(1)
		val conditionTerm = createTerm(condition)
		assertTerm(conditionTerm)
		
		components.forEach [ component |
			val c = component
			c.content.update.forEach [ u |
				val probassignments = SamlAstHelper.collectAllOfType(u, ProbabilisticAssignment)
				for (ProbabilisticAssignment pAssign : probassignments) {
					if (SamlAstHelper.collectAllOfType(pAssign.nextStateAssignments, ProbabilisticAssignment).empty) {
						push(1)
						val updateTerm = createTerm(u, pAssign)
						assertTerm(updateTerm)
						val res = checkSat
						if (res == LBool.SAT) {
							applicableRules.put(c, Pair.of(u, pAssign))
						}
						pop(1)
					}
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
		val List<Pair<Update, ProbabilisticAssignment>> resultList = new LinkedList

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
}
