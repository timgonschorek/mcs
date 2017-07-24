package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation

class NuclearPowerSupplyDCCA {
	def static void main(String[] args) {
		val ffbPath = "nps.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10_000).activateDCCA.setPathLogging(false).
			setPathLength(16).build();
		val result = mcs.run();

		println(result.get)
	}
}
