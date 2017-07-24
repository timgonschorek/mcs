package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.vecs.saml.saml.SamlFactory
import de.ovgu.cse.vecs.saml.modification.translation.SamlDetailFormatter
import de.ovgu.cse.vecs.saml.helper.SamlFactoryHelper
import de.ovgu.cse.vecs.saml.saml.RelationalOperator
import static extension org.eclipse.emf.ecore.util.EcoreUtil.*
/**
 * Structure of the switch templates and how to derive components
 * @author Ludwig Bedau
 */
class SwitchFactory {
	extension SamlFactory factory = SamlFactory.eINSTANCE;

	new() {

		print(SamlDetailFormatter.prettyPrint(switchTemplate))
	}

	// Template Code
	val switchTemplate = createStateMachine =>
		[
			content = createInsideComponent =>
				[

					// states of switches
					val lockStates = createEnumeration => [
						name = "lockStates"
						element += createEnumerationElement => [
							name = "unlocked"
						]
						element += createEnumerationElement => [
							name = "locked"
						]
					]
					enumeration += lockStates
					val positionStates = createEnumeration => [
						name = "positionStates"
						element += createEnumerationElement => [
							name = "normal"
						]
						element += createEnumerationElement => [
							name = "reverse"
						]
					]
					enumeration += positionStates

					// begin template
					template +=
						createTemplate =>
							[
								name = "SwitchTemplate"
								var note = "Template for function of switches.<br>\n"
								note += "Switches can be in two states concerning there position.\n"
								note += "They are often named in different ways.<br>\n"
								note += "&nbsp;&nbsp;&bull; straightforward &wedgeq; normal &wedgeq; positive (+)<br>\n"
								note += "&nbsp;&nbsp;&bull; fork off &wedgeq; reverse &wedgeq; negative (-)<br>\n"
								note += "To avert derailments by shifting an switch under a train, they can be locked."
								annotation = note
								content = createInsideComponent =>
									[

										// state variable
										val lockState = createDeclaration => [
											name = "lock"
											init = SamlFactoryHelper.createVarQualifier(lockStates.element.get(0))
											range = SamlFactoryHelper.createEnumQualifier(lockStates)
										]
										declaration += lockState
										val positionState = createDeclaration => [
											name = "position"
											init = SamlFactoryHelper.createVarQualifier(positionStates.element.get(0))
											range = SamlFactoryHelper.createEnumQualifier(positionStates)
										]
										declaration += positionState

										// formulas
										val formulaNormalRequest = SamlFactoryHelper.createFormula("normalRequest")
										formula += formulaNormalRequest
										val formulaReverseRequest = SamlFactoryHelper.createFormula("reverseRequest")
										formula += formulaReverseRequest
										val formulaUnlockContract = SamlFactoryHelper.createFormula("unlockContract")
										formula += formulaUnlockContract
										val formulaNormalLocked = SamlFactoryHelper.createFormula("normalLocked")
										formulaNormalLocked.expression = createAnd =>
											[
												left = createComparison =>
													[
														left = SamlFactoryHelper.createVarQualifier(lockState)
														relation = RelationalOperator.EQUALS
														right = SamlFactoryHelper.createVarQualifier(
															lockStates.element.get(1))
													]
												right = createComparison =>
													[
														left = SamlFactoryHelper.createVarQualifier(positionState)
														relation = RelationalOperator.EQUALS
														right = SamlFactoryHelper.createVarQualifier(
															positionStates.element.get(0))
													]
											]
										formula += formulaNormalLocked
										val formulaReverseLocked = SamlFactoryHelper.createFormula("reverseLocked")
										formulaReverseLocked.expression = createAnd =>
											[
												left = createComparison =>
													[
														left = SamlFactoryHelper.createVarQualifier(lockState)
														relation = RelationalOperator.EQUALS
														right = SamlFactoryHelper.createVarQualifier(
															lockStates.element.get(1))
													]
												right = createComparison =>
													[
														left = SamlFactoryHelper.createVarQualifier(positionState)
														relation = RelationalOperator.EQUALS
														right = SamlFactoryHelper.createVarQualifier(
															positionStates.element.get(1))
													]
											]
										formula += formulaReverseLocked

										// update rules
										val c1 = createAnd => [
											left = createComparison => [
												left = SamlFactoryHelper.createVarQualifier(lockState)
												relation = RelationalOperator.EQUALS
												right = SamlFactoryHelper.createVarQualifier(lockStates.element.get(0))
											]
											right = createAnd => [
												left = SamlFactoryHelper.createVarQualifier(formulaNormalRequest)
												right = createNot => [
													expr = SamlFactoryHelper.createVarQualifier(formulaReverseRequest)
												]
											]
										]
										update +=
											createUpdate =>
												[
													condition = c1
													assignments = SamlFactoryHelper.createPlainNondetAssigns(
														#[
															SamlFactoryHelper.createNextStateAssignment(positionState,
																positionStates.element.get(0)),
															SamlFactoryHelper.
																createSelfReflectionNextStateAssign(lockState)
														]
													)
												]
										val c2 = createAnd => [
											left = createComparison => [
												left = SamlFactoryHelper.createVarQualifier(lockState)
												relation = RelationalOperator.EQUALS
												right = SamlFactoryHelper.createVarQualifier(lockStates.element.get(0))
											]
											right = createAnd => [
												left = createNot => [
													expr = SamlFactoryHelper.createVarQualifier(formulaNormalRequest)
												]
												right = SamlFactoryHelper.createVarQualifier(formulaReverseRequest)
											]
										]
										update +=
											createUpdate =>
												[
													condition = c2
													assignments = SamlFactoryHelper.createPlainNondetAssigns(
														#[
															SamlFactoryHelper.createNextStateAssignment(positionState,
																positionStates.element.get(1)),
															SamlFactoryHelper.
																createSelfReflectionNextStateAssign(lockState)
														]
													)
												]
										val c3 = createAnd =>
											[
												left = createAnd =>
													[
														left = createComparison =>
															[
																left = SamlFactoryHelper.createVarQualifier(lockState)
																relation = RelationalOperator.EQUALS
																right = SamlFactoryHelper.createVarQualifier(
																	lockStates.element.get(1))
															]
														right = SamlFactoryHelper.createVarQualifier(
															formulaUnlockContract)
													]
												right = createAnd =>
													[
														left = createNot =>
															[
																expr = SamlFactoryHelper.createVarQualifier(
																	formulaNormalRequest)
															]
														right = createNot =>
															[
																expr = SamlFactoryHelper.createVarQualifier(
																	formulaReverseRequest)
															]
													]
											]
										update +=
											createUpdate =>
												[
													condition = c3.copy
													assignments = SamlFactoryHelper.createPlainNondetAssigns(
														#[
															SamlFactoryHelper.
																createSelfReflectionNextStateAssign(positionState),
															SamlFactoryHelper.createNextStateAssignment(lockState,
																lockStates.element.get(0))
														]
													)
												]

										update +=
											createUpdate =>
												[
													condition = createAnd => [
														left = createAnd => [
															left = createNot => [expr = c1.copy]
															right = createNot => [expr = c2.copy]
														]
														right = createNot => [expr = c3.copy]
													]
													assignments = SamlFactoryHelper.createPlainNondetAssigns(
														#[
															SamlFactoryHelper.
																createSelfReflectionNextStateAssign(positionState),
															SamlFactoryHelper.
																createSelfReflectionNextStateAssign(lockState)
														]
													)
												]
									]

							]
				]
		]

	def static void main(String[] args) {
		new SwitchFactory();
	}
}
