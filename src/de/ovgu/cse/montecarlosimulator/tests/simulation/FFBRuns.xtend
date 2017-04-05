package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper
import java.io.File
import org.junit.Test

import static org.hamcrest.CoreMatchers.*
import static org.hamcrest.MatcherAssert.assertThat

class FFBRuns {
	@Test
	public def testResultsSize() {
		val elbtunnelPath = MCConfigPathHelper.getFFBPath("config.xml");
		val mcs = new MontecarloSimulation.Builder(elbtunnelPath)
			.setSimulationLength(1000).setHazardFile(new File("src/testfiles/ffb.hazard")).setPathLogging(false).setPathLength(200).build();
		val result = mcs.run();

		println(result.get(0))
		assertThat(result.get(0).paths, not(is(0)))
	}
}