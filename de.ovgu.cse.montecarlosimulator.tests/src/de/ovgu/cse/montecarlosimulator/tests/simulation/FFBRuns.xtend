package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.DCCALevel
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*

class FFBRuns {
	@Test
	public def testResultsSize() {
		val ffbPath = MCConfigPathHelper.getFFBPath("config.xml");
		//val mcs = new MontecarloSimulation.Builder(ffbPath)
			//.setSimulationLength(2_000).setHazardFile(new File("testresources/ffb.hazard")).setPathLogging(false).setPathLength(200).build();
		val mcs = new MontecarloSimulation.Builder(ffbPath)
			.setSimulationLength(2_000).setDCCALevel(DCCALevel.ALL).setPathLogging(false).setPathLength(100).build();
		val result = mcs.run();

		println(result.get())
		assertThat(result.get().paths, not(is(0)))
		assertThat(result.get().expectationValue.expectation.doubleValue, between(0.0000005, 0.0000035))
	}
	
	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min),lessThan(max))
	}
	
}