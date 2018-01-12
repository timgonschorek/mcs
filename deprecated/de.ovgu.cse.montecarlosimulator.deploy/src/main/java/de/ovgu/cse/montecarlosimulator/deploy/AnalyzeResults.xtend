package de.ovgu.cse.montecarlosimulator.deploy

import com.google.common.collect.ArrayListMultimap
import com.google.common.collect.Multimap
import java.io.File
import java.io.FileReader
import java.io.Reader
import java.math.BigDecimal
import java.util.ArrayList
import java.util.HashMap
import java.util.List
import java.util.Map
import org.apache.commons.csv.CSVFormat
import java.math.MathContext

class AnalyzeResults {
	val Multimap<MontecarloResult, List<String>> experimentResults = ArrayListMultimap.create

	public enum Header {
		NAME,
		HAZARDS,
		LENGTH,
		RUNS,
		SUCCESS,
		EX,
		CMIN,
		CMAX,
		CLENGTH,
		RUNTIME_SIMULATION,
		RUNTIME_HAZARDS,
		ADDITIONAL_OUTPUT
	}

	public def void addResult(String file) {
		var Reader in = new FileReader(new File(file).absoluteFile)
		CSVFormat.newFormat(",").withHeader(Header).parse(in).forEach [ record |
			val montecarloResult = new MontecarloResult(record.get(Header.NAME),
				Integer.parseInt(record.get(Header.HAZARDS)), Integer.parseInt(record.get(Header.RUNS)), Integer.parseInt(record.get(Header.LENGTH)))
			val values = new ArrayList
			record.forEach [ value, index |
				if (index > 3) {
					values.add(value)
				}
			]
			experimentResults.put(montecarloResult, values)
		]
	}

	public def String analyze() {
		val Map<MontecarloResult, List<BigDecimal>> averagedResults = new HashMap
		experimentResults.asMap.forEach [ resultKey, values |
			val List<BigDecimal> sums = new ArrayList
			for (var int i = 0; i < 8; i++) {
				sums.add(BigDecimal.ZERO)
			}

			values.forEach [ valueEntry |
				valueEntry.forEach [ value, index |
					try {
						sums.set(index, sums.get(index).add(new BigDecimal(value)))
					} catch (Exception e) {
						print(System.lineSeparator + "with number: " + value  + System.lineSeparator)
						e.printStackTrace
					}
				]
			]

			val averages = new ArrayList

			sums.forEach [ sumElement |
				averages.add(sumElement.divide(new BigDecimal(values.size), MathContext.DECIMAL128))
			]
			averages.add(new BigDecimal(values.size))
			averagedResults.put(resultKey, averages)
		]

		val StringBuilder result = new StringBuilder
		Header.values.forEach [ value, index |
			if (index > 0) {
				result.append(";")
			}
			result.append(value)
		]
		result.append(";SAMPLES")
		result.append(System.lineSeparator)
		averagedResults.forEach [ montercarloKey, averagedResult |
			val averagedResultString = new StringBuilder
			averagedResult.forEach [ average |
				averagedResultString.append(";")
				averagedResultString.append(average)
			]
			result.append(montercarloKey.toCSV + averagedResultString)
			result.append(System.lineSeparator)
		]
		return result.toString
	}
}
