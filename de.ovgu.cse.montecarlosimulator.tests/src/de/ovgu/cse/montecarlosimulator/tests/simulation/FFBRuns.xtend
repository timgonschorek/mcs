package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper
import java.io.File
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.number.OrderingComparison.*
import static org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matcher

class FFBRuns {
	@Test
	public def testResultsSize() {
		val ffbPath = MCConfigPathHelper.getFFBPath("config.xml");
		val mcs = new MontecarloSimulation.Builder(ffbPath)
			.setSimulationLength(1_000).setHazardFile(new File("testresources/ffb.hazard")).setPathLogging(false).setPathLength(200).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).paths, not(is(0)))
		assertThat(result.get(0).expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}
	
	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min),lessThan(max))
	}
	
}