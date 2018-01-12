package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import de.ovgu.cse.montecarlosimulator.util.DCCALevel
import java.math.BigDecimal
import java.util.Arrays

class NuclearPowerSupplyRecoverDCCA {
	def static void main(String[] args) {


		val ffbPath = "nps-recover.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10_000).setDCCALevel(DCCALevel.ALL).setPathLogging(false).
			setPathLength(16).build();
//		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(1_000).setPathLogging(false).
//			setPathLength(16).setModifiedProbabilities(fixedPValuesForNps).build();
		val result = mcs.run();

		println(result.get)
	}
}
