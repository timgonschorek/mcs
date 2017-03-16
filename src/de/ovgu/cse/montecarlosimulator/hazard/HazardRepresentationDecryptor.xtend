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
				return hazard.stream().map(extractHazardValue()).collect(Collectors.toList())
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
					var SamlTranslator trans = new SamlTranslator(system)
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
					try {
						trans.translate(parsedCondition, conditionString)
					} catch (SamlTransformationException e1) {
						throw new RuntimeException(e1)
					}

					var filteredUpdate = searchForUpdatRuleByCondition(conditionString)
					var String assignmentString = deleteWhitespace(remove(substringAfter(entry, "->"), "choice:"))
					val stringDecl = substringBefore(assignmentString, "'=")
					val value = Integer.parseInt(substringAfter(assignmentString, "'="))
					var Declaration declaration = findByFQN(system.getAst(), stringDecl) as Declaration
					var List<ProbabilisticAssignment> updateProbAssigns = collectAllOfType(filteredUpdate,
						ProbabilisticAssignment)
					for (Entry<ProbabilisticAssignment, Integer> probAssignEntry : probAssignToIndex.entrySet()) {
						if (updateProbAssigns.contains(probAssignEntry.getKey()) &&
							isProbAssignment(probAssignEntry.getKey(), value, declaration)) {
							return probAssignEntry.getValue()
						}
					}
					return probAssignToIndex.get(value)
				}

			}
		]
	}
	
	protected def Update searchForUpdatRuleByCondition(StringBuffer conditionString) {
		var List<Update> updates = collectAllOfType(system.getAst(), Update)
		var Update filteredUpdate = updates.stream().filter([ update |
			{
				var StringBuffer out = new StringBuffer()
				try {
					new ExtendedSamlTranslator(system).translate(update.getCondition(), out)
				} catch (SamlTransformationException e) {
				}
		
				var String condition = conditionString.toString()
				out.toString().equals(condition)
			}
		]).findFirst().orElseThrow([
			new NoSuchElementException('''No element found for condition string «conditionString»''')
		])
		filteredUpdate
	}

	def private boolean isProbAssignment(ProbabilisticAssignment key, int value, Declaration declaration) {
		val nextStates = collectAllOfType(key, NextStateAssignment).stream().filter([next|next.getValue() !== null]).
			collect(Collectors.toList())
		if (nextStates.get(0).newState.ref.equals(declaration) &&
			getNumericValue(nextStates.get(0).value).equals(new BigDecimal(value))) {
			return true
		}
		return false
	}
}
