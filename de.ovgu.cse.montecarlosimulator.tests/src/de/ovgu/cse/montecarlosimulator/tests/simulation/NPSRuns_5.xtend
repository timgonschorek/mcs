package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*
import java.math.BigDecimal

public class NPSRuns_5 {

	@Test
	public def testResultsSize() {
		val fixedPValuesForNps = Arrays.asList(
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			1,
			5.0E-6,
			0.999995,
			5.0E-6,
			0.999995,
			5.0E-6,
			0.999995,
			0.9,
			0.1,
			5.0E-6,
			0.999995,
			1,
			0,
			5.0E-6,
			0.999995,
			0.9,
			0.1,
			0.001,
			0.999,
			0.001,
			0.999,
			0.001,
			0.999,
			0.9,
			0.1,
			0.001,
			0.999,
			1,
			0,
			0.001,
			0.999,
			0.9,
			0.1,
			0.001,
			0.999,
			0.001,
			0.999,
			0.001,
			0.999,
			0.9,
			0.1,
			1.0E-11,
			1,
			1.0E-11,
			1,
			1.0E-11,
			1,
			0.9,
			0.1,
			1.0E-11,
			1,
			1.0E-11,
			1,
			1.0E-11,
			1,
			0.9,
			0.1,
			1.0E-11,
			1,
			1,
			0,
			1.0E-11,
			1,
			0.9,
			0.1
		).map [ value |
			new BigDecimal(value.toString)
		]

		val ffbPath = "testresources/nps_4.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(500).setPathLogging(false).
			setMaxHazardPathAmount(2).setPathLength(200).setModifiedProbabilities(fixedPValuesForNps).build();
		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get.expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
