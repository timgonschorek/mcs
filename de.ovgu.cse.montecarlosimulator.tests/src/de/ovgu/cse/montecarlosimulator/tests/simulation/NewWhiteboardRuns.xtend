package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import org.hamcrest.Matcher
import org.junit.Test
import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.number.OrderingComparison.*
import static org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matcher
import java.util.Arrays

class NewWhiteboardRuns {
	@Test
	public def testResultsSize() {
		val paths = Arrays.asList(
			Arrays.asList("1", "2", "3", "3", "3", "5", "4", "6"), Arrays.asList("1", "3", "3", "3", "3", "3", "3", "2", "5", "6")
		)
		val ffbPath = "testresources/new_whiteboard.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setPathLogging(true).setMaxHazardPathAmount(20).
			setSimulationLength(1000).setPathLength(100).build();
		//val mcs1 = new MontecarloSimulation.Builder(ffbPath).setPathLogging(true).setMaxHazardPathAmount(20).
			//setSimulationLength(100).setPathLength(200).setHazardPaths(paths).build();

		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get.expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
