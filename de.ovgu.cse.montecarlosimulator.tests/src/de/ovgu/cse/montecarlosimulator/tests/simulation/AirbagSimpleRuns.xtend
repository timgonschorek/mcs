package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*

class AirbagSimpleRuns {
	@Test
	public def testResultsSize() {
		val ffbPath = MCConfigPathHelper.getAirbagSimple("config.xml");
		val mcs = new MontecarloSimulation.Builder(ffbPath).setMaxHazardPathAmount(25).setSimulationLength(2_000).setPathLogging(false).setPathLength(200).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).paths, not(is(0)))
		assertThat(0.000000000149444444053526, between(result.get(0).confidenceInt.min.doubleValue, result.get(0).confidenceInt.max.doubleValue))
	}

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
