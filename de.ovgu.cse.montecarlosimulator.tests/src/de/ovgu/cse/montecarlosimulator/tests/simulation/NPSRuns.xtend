package de.ovgu.cse.montecarlosimulator.tests.simulation

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation

public class NPSRuns {

	def static void main(String[] args) {
		val ffbPath = "testresources/whiteboard_original.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(100_000).setOptimize(false).
			setPathLogging(false).setMaxHazardPathAmount(3).setPathLength(50).build();
		val result = mcs.run();

		println(result.get)
	}
}
