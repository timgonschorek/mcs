package de.ovgu.cse.montecarlosimulator.tests.simulation

import org.junit.Test
import static extension org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import java.io.File
import org.junit.Ignore
import java.math.BigDecimal

class PZBRuns {
	@Test
	public def testResultsSize() {
		val mcs = new MontecarloSimulation.Builder("C:/Users/Ben Rabeler/Documents/saml_pzb_model/pzb_saml/pzb.saml")
			.setCounterexamples(
				Arrays.asList(new File("C:/Users/Ben Rabeler/Desktop/test.nusmv.out"))).setSimulationLength(200).setPathLogging(false).setPathLength(100).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).expectationValue.expectation, not(is(BigDecimal.ZERO)))
	}

}
