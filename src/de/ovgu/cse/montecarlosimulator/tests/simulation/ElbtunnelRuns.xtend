package de.ovgu.cse.montecarlosimulator.tests.simulation

import org.junit.Test
import static extension org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation

class ElbtunnelRuns {
	@Test
	public def testResultsSize() {
		val mcs = new MontecarloSimulation.Builder("C:/Users/Ben Rabeler/Documents/saml_elbtunnel/elbtunnel.saml")
			.setSimulationLength(1000).setPathLogging(false).setPathLength(50).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).paths, not(is(0)))
	}
}