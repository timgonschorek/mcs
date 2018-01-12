package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.DCCALevel

class AirbagSimpleDCCA {
	def static void main(String[] args) {
		val ffbPath = "airbag_simple.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(100_000).setDCCALevel(DCCALevel.ALL).setPathLogging(false).
			setPathLength(16).build();
		val result = mcs.run();

		println(result.get)
	}
}
