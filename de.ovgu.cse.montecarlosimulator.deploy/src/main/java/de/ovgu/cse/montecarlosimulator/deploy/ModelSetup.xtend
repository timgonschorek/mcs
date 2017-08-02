package de.ovgu.cse.montecarlosimulator.deploy

import java.util.ArrayList
import java.util.List

class ModelSetup {

	def static void setUpTestScripts(EvaluationProperties properties,
		List<Pair<StringBuilder, Integer>> ipsumModelScripts, String foldername) {

		properties.models.forEach [ model |
			val pathLength = properties.properties.get(model + ".pathLength").toString
			val runsModels = extractInheritableValue(properties, model, properties.runs, "runs")
			val hazardModels = extractInheritableValue(properties, model, properties.hazards, "hazards")
			val repeatModels = extractInheritableValue(properties, model, properties.repeat, "repeat")

			for (var i = 0; i < Integer.parseInt(repeatModels.get(0)); i++) {
				runsModels.forEach [ run |
					hazardModels.forEach [ hazardPathLength |
						val minimalIpsum = getMinimalIpsum(ipsumModelScripts)
						val outputFile = properties.getIpsumFolder(properties.ipsums.get(minimalIpsum)) + "/results.csv"
						val ipsumScript = ipsumModelScripts.get(minimalIpsum).key
						val ipsumRuns = ipsumModelScripts.get(minimalIpsum).value + Integer.parseInt(run)
						ipsumScript.append(
							String.format("java -jar %s/%s -f \"%s/%s.saml\" -n %s -r %s -l %s -o %s -p %s; %s",
								properties.testfolder, properties.montecarlojar, properties.testfolder, model,
								hazardPathLength, run, pathLength, outputFile, properties.pathLogging,
								System.lineSeparator))
							ipsumModelScripts.set(minimalIpsum, Pair.of(ipsumScript, ipsumRuns))
						]
					]
				}
			]
		}

		def static void setUpTestScriptsPathLength(EvaluationProperties properties,
			List<Pair<StringBuilder, Integer>> ipsumModelScripts, String foldername) {

			properties.models.forEach [ model |
				print(model + ".pathLength")
				val pathLength = properties.properties.get(model + ".pathLength").toString
				
				val runsModels = extractInheritableValue(properties, model, properties.runs, "runs")
				val hazardModels = extractInheritableValue(properties, model, properties.hazards, "hazards")
				val repeatModels = extractInheritableValue(properties, model, properties.repeat, "repeat")

				for (var i = 0; i < Integer.parseInt(repeatModels.get(0)); i++) {
					runsModels.forEach [ run |
						hazardModels.forEach [ hazardPathLength |
							val minimalIpsum = getMinimalIpsum(ipsumModelScripts)
							val outputFile = properties.getIpsumFolder(properties.ipsums.get(minimalIpsum)) +
								"/results.csv"
							val ipsumScript = ipsumModelScripts.get(minimalIpsum).key
							val ipsumRuns = ipsumModelScripts.get(minimalIpsum).value + Integer.parseInt(run)
							for (var int length = 2; length < Integer.parseInt(pathLength); length++) {
								ipsumScript.append(
									String.format("java -jar %s/%s -f \"%s/%s.saml\" -n %s -r %s -l %s -o %s -p %s; %s",
										properties.testfolder, properties.montecarlojar, properties.testfolder, model,
										hazardPathLength, run, length, outputFile, properties.pathLogging,
										System.lineSeparator))
									ipsumModelScripts.set(minimalIpsum, Pair.of(ipsumScript, ipsumRuns))
								}
							]
						]
					}
				]
			}

			protected def static String[] extractInheritableValue(EvaluationProperties properties, String model,
				String[] runs, String type) {
				if (properties.properties.get(model + "." + type).toString == "inherit")
					runs
				else
					properties.properties.get(model + "." + type).toString.split(",")
			}

			def static int getMinimalIpsum(List<Pair<StringBuilder, Integer>> ipsums) {
				val List<Integer> minimumValues = new ArrayList
				minimumValues += Integer.MAX_VALUE // minimum
				minimumValues += 0 // minimum index
				ipsums.forEach [ ipsum, index |
					if (ipsum.value < minimumValues.get(0)) {
						minimumValues.set(0, ipsum.value)
						minimumValues.set(1, index)
					}
				]
				return minimumValues.get(1)
			}
		}
		