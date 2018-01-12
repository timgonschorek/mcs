package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*
import java.math.BigDecimal

class ExampleRuns {
	val paths = Arrays.asList(Arrays.asList(1, 20, 12, 8, 0), Arrays.asList(1, 20, 12, 8, 0),
		Arrays.asList(1, 23, 16, 5, 0), Arrays.asList(1, 25, 13, 5, 0), Arrays.asList(1, 19, 12, 5, 0),
		Arrays.asList(1, 5, 15, 19, 0), Arrays.asList(1, 5, 15, 22, 0), Arrays.asList(1, 8, 15, 19, 0),
			Arrays.asList(1, 9, 12, 19, 0), Arrays.asList(1, 6, 12, 22, 0))

	@Test
	public def testResultsSize() {

		val ffbPath = "testresources/example.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10000).setPathLogging(false).
			setMaxHazardPathAmount(2).setPathLength(10).setIntegerHazardPaths(paths).build();
		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get.expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
