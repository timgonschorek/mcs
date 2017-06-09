package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import org.hamcrest.Matcher
import org.junit.Test
import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.number.OrderingComparison.*
import static org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matcher

class NewWhiteboardRuns {
		@Test
	public def testResultsSize() {
		val ffbPath = "testresources/new_whiteboard.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setPathLogging(true).setMaxHazardPathAmount(15).setSimulationLength(50_000).setPathLength(200).build();
		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get.expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}