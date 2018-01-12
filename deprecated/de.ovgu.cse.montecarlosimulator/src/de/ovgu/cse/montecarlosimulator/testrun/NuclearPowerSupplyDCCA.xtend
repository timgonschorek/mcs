package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.DCCALevel

class NuclearPowerSupplyDCCA {
	def static void main(String[] args) {
		val ffbPath = "nps.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10_000).setDCCALevel(DCCALevel.ALL).setPathLogging(false).
			setPathLength(16).build();
		val result = mcs.run();

		println(result.get)
	}
}
