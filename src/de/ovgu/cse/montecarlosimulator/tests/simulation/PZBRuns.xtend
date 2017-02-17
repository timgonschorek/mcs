package de.ovgu.cse.montecarlosimulator.tests.simulation

import org.junit.Test
import static extension org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.util.Arrays
import java.io.File
import org.junit.Ignore

class PZBRuns {
	@Test
	@Ignore
	public def testResultsSize() {
		val mcs = new MontecarloSimulation.Builder("C:/Users/Ben Rabeler/Documents/saml_pzb_model/pzb_saml/pzb.saml")
			.setCounterexamples(
				Arrays.asList(new File("C:/Users/Ben Rabeler/Desktop/test.nusmv.out"),
					new File("C:/Users/Ben Rabeler/Desktop/test1.nusmv.out"))).setSimulationLength(20).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).paths, is(0))
	}

}
