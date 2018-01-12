package de.ovgu.cse.montecarlosimulator.backwards

import com.google.common.collect.Multimap
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper
import de.ovgu.cse.vecs.saml.helper.SamlLogger
import de.ovgu.cse.vecs.saml.modification.KeywordHelper
import de.ovgu.cse.vecs.saml.modification.smt.SMTFormulaCreator
import de.ovgu.cse.vecs.saml.saml.Component
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Next
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.SamlFactory
import de.ovgu.cse.vecs.saml.saml.StateMachine
import de.ovgu.cse.vecs.saml.saml.Update
import de.ovgu.cse.vecs.saml.saml.VariableQualifier
import de.uni_freiburg.informatik.ultimate.logic.Term
import java.math.BigDecimal
import java.util.Collection
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedList
import java.util.List
import java.util.Map
import java.util.Map.Entry
import java.util.Set
import java.util.BitSet
import java.util.ArrayList

class BackwardsAnalyzer2 {
	StateMachine ast;
	SMTFormulaCreator creator;
	Term spec;

	extension SamlFactory f = SamlFactory.eINSTANCE

	new(StateMachine sm) {
		ast = sm
		creator = new SMTFormulaCreator();
		spec = parseSpec(0)
	}

	def Term parseFailureMode(Map<Component, Boolean> mode, int step) {
		val old_step = creator.step
		creator.force = true
		creator.step = step
		var resultTerm = creator.s.term("true")
		for (Entry<Component, Boolean> entry : mode.entrySet) {
			val componentDeclarationQualifier = createVariableQualifier => [
				element = createVariableReference => [
					ref = entry.key.content.declaration.last
				]
			]

			val componentDeclarationTerm = creator.createTerm(componentDeclarationQualifier)
			var componentTerm = creator.s.term("=", creator.s.decimal("1"), componentDeclarationTerm)
			if (!entry.value) {
				componentTerm = creator.s.term(">", creator.s.decimal("1"), componentDeclarationTerm)
			}
			resultTerm = creator.s.term("and", resultTerm, componentTerm)
		}
		creator.step = old_step
		creator.force = false
		return resultTerm
	}

	protected def List<Term> parseDeclarations(Set<Declaration> decls, int step) {
		val filteredDecls = SamlAstHelper.collectAllOfType(ast, Declaration).filter [ d |
			!decls.contains(d)
		].toList
		val mappedDecls = filteredDecls.map [ d |
			val name = creator.s.term(creator.declare(d, "Real", step));
			val infinityNumber = creator.s.decimal(Integer.MAX_VALUE.toString)
			creator.s.term("=", name, infinityNumber)
		]
		return mappedDecls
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
		val components = SamlAstHelper.collectAllOfType(ast, Component)
		val failures = components.filter [ component |
			!component.content.declaration.empty &&
				component.content.declaration.get(0).name.equals(KeywordHelper.FAIL_STATE)
		].toList

		val bitSetMask = generateBitSetMasks(failures.size)

		val resultList = new ArrayList
		for (BitSet mode : bitSetMask) {
			val failureMode = new HashMap
			failures.forEach [ failure, index |
				failureMode.put(failure, false)
			]
			
			mode.stream.forEach(stateForFailure |
				failureMode.put(failures.get(stateForFailure), true)
			)
			
			print(failureMode)
			
			//resultList.addAll(doSteps1(k, failureMode))
		}
		return resultList
	}

	def List<List<ProbabilisticAssignment>> doSteps1(int k, Map<Component, Boolean> mode) {
		creator.s.push(1)
		val List<List<ProbabilisticAssignment>> returnList = new LinkedList
		val analyzer = new UpdateRuleAnalyzer(creator.s, creator)

		var referencedDeclarations = analyzeQualifier(
			SamlAstHelper.collectAllOfType(this.ast.spec.get(0), VariableQualifier))
		creator.s.assertTerm(spec)

		val declarations0 = parseDeclarations(referencedDeclarations, 0)
		declarations0.forEach [ d |
			creator.s.assertTerm(d)
		]

		// val failureModeTerm0 = parseFailureMode(mode, 0)
		// creator.s.assertTerm(failureModeTerm0)
		for (var int currentStep = 0; currentStep < k; currentStep++) {
			val declarations = parseDeclarations(currentStep + 1)
			creator.s.push(1)
			declarations.forEach [d |
				//creator.s.assertTerm(d)
			]

			creator.step = currentStep
			val Multimap<Component, Update> applicableTransitions = analyzer.
				calculateApplicableTransitionMultiMapForCurrentStep(ast)
			val returnProbAssignsOnPath = analyzer.collectApplicableProbasssignmentsRules(applicableTransitions)
			val isSuccess = analyzer.checkApplicableRulesForFailureMode(returnProbAssignsOnPath, mode, currentStep)

			returnList.add(returnProbAssignsOnPath.map[pair|pair.value].filter [ probassign |
				probassign.probability != null && probassign.numericValue != BigDecimal.ONE
			].toList)

			if (isSuccess) {
				print("SUCCESS")
				return returnList
			}

			creator.s.pop(1)
			var disjunctionTerm = creator.s.term("false")
			referencedDeclarations = new HashSet
			for (Pair<Update, ProbabilisticAssignment> pair : returnProbAssignsOnPath) {
				referencedDeclarations = analyzeQualifier(SamlAstHelper.collectAllOfType(pair.key, VariableQualifier))
				val declarationsNextState = parseDeclarations(referencedDeclarations, currentStep + 1)
				var declarationTerm = creator.s.term("true")
				for (Term d : declarationsNextState) {
					declarationTerm = creator.s.term("and", declarationTerm, d)
				}
				val updateTerm = creator.createTerm(pair.key, pair.value)
				val updateAndDeclarationTerm = creator.s.term("and", declarationTerm, updateTerm)
				disjunctionTerm = creator.s.term("or", disjunctionTerm, updateAndDeclarationTerm)
			}
			creator.s.assertTerm(disjunctionTerm)

			SamlLogger.SIMULATOR.info("step " + currentStep + " finished")

		// val failureModeTerm = parseFailureMode(mode, currentStep + 1)
		// creator.s.assertTerm(failureModeTerm)
		}

		creator.s.pop(1)

		return returnList
	}

	def Set<Declaration> analyzeQualifier(List<VariableQualifier> qualifiers) {
		val Set<Declaration> referencedDeclarations = new HashSet

		qualifiers.forEach [ qualifier |
			if (qualifier.element.ref instanceof Declaration)
				referencedDeclarations.add(qualifier.element.ref as Declaration)
		]

		return referencedDeclarations
	}

	def private static List<BitSet> generateBitSetMasks(int num_failures) {
		var int upper_boundary = (Math.pow(2, num_failures) as int)
		var List<BitSet> ret = new ArrayList()

		for (var int i = 0; i < upper_boundary; i++) {
			var BitSet s = new BitSet(num_failures)
			var String binary = Integer.toBinaryString(i)
			var int offset = num_failures - binary.length()
			for (var int j = 0; j < num_failures; j++) {
				var int k = j - offset
				if (k > -1 && binary.charAt(k) === Character.valueOf('1').charValue) {
					s.set(j)
				}
			}
			ret.add(s)
		}
		return ret
	}
}
