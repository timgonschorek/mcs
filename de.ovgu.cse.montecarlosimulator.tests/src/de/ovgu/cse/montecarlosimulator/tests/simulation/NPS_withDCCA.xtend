package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import org.hamcrest.Matcher
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import static org.hamcrest.number.OrderingComparison.*
import java.math.BigDecimal

class NPS_withDCCA {
	@Test
	public def testResultsSize() {

		val ffbPath = "testresources/nps.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10_000).setPathLogging(false).
			setPathLength(15).build();
		val result = mcs.run();

		println(result.get)
		assertThat(result.get().paths, not(is(0)))
		assertThat(0.000233376421535352, between(result.get.confidenceInt.min.doubleValue, result.get.confidenceInt.max .doubleValue))
	}
	

	def Matcher<? super Double> between(double min, double max) {
		allOf(greaterThan(min), lessThan(max))
	}
}
