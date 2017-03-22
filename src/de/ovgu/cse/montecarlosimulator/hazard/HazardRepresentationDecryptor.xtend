package de.ovgu.cse.montecarlosimulator.hazard

import de.ovgu.cse.vecs.saml.SamlSystem
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper
import de.ovgu.cse.vecs.saml.modification.translation.saml.ExtendedSamlTranslator
import de.ovgu.cse.vecs.saml.modification.translation.saml.SamlTranslator
import de.ovgu.cse.vecs.saml.saml.Declaration
import de.ovgu.cse.vecs.saml.saml.Expression
import de.ovgu.cse.vecs.saml.saml.NextStateAssignment
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment
import de.ovgu.cse.vecs.saml.saml.Update
import java.math.BigDecimal
import java.util.List
import java.util.Map
import java.util.Map.Entry
import java.util.NoSuchElementException
import java.util.function.Function
import java.util.stream.Collectors

import static extension de.ovgu.cse.vecs.saml.helper.SamlAstHelper.*
import static extension de.ovgu.cse.vecs.saml.helper.ValueParseHelper.*
import static extension de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper.*
import static extension org.apache.commons.lang.StringUtils.*
import java.util.Collections
import java.util.ArrayList
import org.apache.commons.lang.StringUtils

class HazardRepresentationDecryptor {
	val SamlSystem system
	val Map<ProbabilisticAssignment, Integer> probAssignToIndex

	new(SamlSystem sys, Map<ProbabilisticAssignment, Integer> probAssignToIndex) {
		this.system = sys
		this.probAssignToIndex = probAssignToIndex
	}

	def List<List<Integer>> parseHazard(List<List<String>> hazardPaths) {
		return hazardPaths.stream().map([ hazard |
			{
				return hazard.stream().map(extractHazardValue()).filter([value | value != null]).collect(Collectors.toList())
			}
		]).collect(Collectors.toList())
	}

	def private Function<? super String, Integer> extractHazardValue() {
		return [ entry |
			{
				try {
					return Integer.parseInt(entry)
				} catch (NumberFormatException exc) {
					var IParseHelper helper = getStandaloneInstance()
					var SamlTranslator trans = new ExtendedSamlTranslator(system)
					var StringBuffer translationResult = new StringBuffer()
					try {
						trans.translate(system.getAst(), translationResult)
					} catch (Exception e1) {
						throw new RuntimeException(e1)
					}

					var String newStringSystem = "component __EXTENDED_HELP_COMPONENT__" + System.lineSeparator() +
						entry + ";" + System.lineSeparator() + "endcomponent" + translationResult.toString()
					var SamlSystem newSystem = helper.parseStringAssumingNoImports(newStringSystem)
					var Expression parsedCondition = newSystem.ast.content.component.get(0).content.update.get(0).
						condition

					val StringBuffer conditionString = new StringBuffer
					trans.translate(parsedCondition, conditionString)

					var filteredUpdates = searchForUpdatRuleByCondition(conditionString)
					var String assignmentString = remove(deleteWhitespace(substringAfter(entry, "->")), "choice:")
					val assignmentsParsed = StringUtils.splitByWholeSeparator(assignmentString, "&").stream.
						map([ assign |
							val stringDecl = substringBefore(assign, "'=")
							val value = substringAfter(assign, "'=")
							try {
								var Declaration declaration = findByFQN(system.getAst(), stringDecl) as Declaration
								return Pair.of(declaration, value)
							} catch (Exception e) {
								return Pair.of(null, value)
							}

						]).collect(Collectors.toList())
//					val stringDecl = substringBefore(assignmentString, "'=")
//					val value = substringAfter(assignmentString, "'=")
//					var Declaration declaration = findByFQN(system.getAst(), stringDecl) as Declaration
					var List<ProbabilisticAssignment> updateProbAssigns = Collections.emptyList
					try {
						updateProbAssigns = filteredUpdates.stream.map([ update |
							collectAllOfType(update, ProbabilisticAssignment)
						]).flatMap([l|l.stream]).collect(Collectors.toList)

					} catch (Exception e) {
						new RuntimeException
					}

					for (Entry<ProbabilisticAssignment, Integer> probAssignEntry : probAssignToIndex.entrySet()) {
						if (updateProbAssigns.contains(probAssignEntry.getKey()) &&
							isProbAssignment(probAssignEntry.getKey(), assignmentsParsed)) {
							return probAssignEntry.getValue()
						}

					}
					return probAssignToIndex.get(0)
				}

			}
		]
	}

	protected def List<Update> searchForUpdatRuleByCondition(StringBuffer conditionString) {
		var List<Update> updates = collectAllOfType(system.getAst(), Update)
		var List<Update> filteredUpdate = updates.stream().filter([ update |
			{
				var StringBuffer out = new StringBuffer()
				try {
					new ExtendedSamlTranslator(system).translate(update.getCondition(), out)
				} catch (SamlTransformationException e) {
					new RuntimeException(e)
				}

				var String condition = conditionString.toString()
				out.toString().equals(condition)
			}
		]).collect(Collectors.toList)

		if (filteredUpdate.empty)
			new NoSuchElementException("No element found for condition string " + conditionString)

		filteredUpdate
	}

	def private boolean isProbAssignment(ProbabilisticAssignment key, List<Pair<Declaration, String>> assignments) {
		val nextStates = collectAllOfType(key, NextStateAssignment).stream().filter([next|next.getValue() !== null]).
			collect(Collectors.toList())

		for (NextStateAssignment nextStateAssign : nextStates) {
			for (Pair<Declaration, String> assignment : assignments) {
				if (nextStateAssign.newState.ref.equals(assignment.key)) {
					try {
						val num = Integer.parseInt(assignment.value);
						if (getNumericValue(nextStateAssign.value).equals(new BigDecimal(num))) {
							return true
						}
					} catch (NumberFormatException e) {
						var SamlTranslator trans = new ExtendedSamlTranslator(system)
						var StringBuffer translationResultNewState = new StringBuffer()
						try {
							trans.translate(nextStateAssign.value, translationResultNewState)
						} catch (Exception e1) {
							throw new RuntimeException(e1)
						}
						if (deleteWhitespace(translationResultNewState.toString).equals(assignment.value)) {
							return true
						}
					}
				}
			}
		}

		return false
	}
}
