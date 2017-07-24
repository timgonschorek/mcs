package de.ovgu.cse.montecarlosimulator.testrun

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation
import java.math.BigDecimal
import java.util.Arrays

class NuclearPowerSupplyRecoverDCCA {
	def static void main(String[] args) {
		val fixedPValuesForNps = Arrays.asList(
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0,
			1.0E-17,
			1.0,
			1.0,
			0.9,
			0.1,
			9.999999999999998E-18,
			1.0,
			1.0,
			0.9,
			0.1,
			1.0E-11,
			0.99999999999,
			1.0,
			0.9,
			0.1,
			0.02,
			0.98,
			1.0,
			0.4519937630859253,
			0.5480062369140747,
			1.0E-17,
			1.0,
			1.0,
			0.9,
			0.1,
			9.999999999999998E-18,
			1.0,
			1.0,
			0.9,
			0.1,
			1.0E-11,
			0.99999999999,
			1.0,
			0.9,
			0.1
		).map [ value |
			new BigDecimal(value.toString)
		]

		val ffbPath = "nps-recover.saml";
		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(10_000).activateDCCA.setPathLogging(false).
			setPathLength(16).build();
//		val mcs = new MontecarloSimulation.Builder(ffbPath).setSimulationLength(1_000).setPathLogging(false).
//			setPathLength(16).setModifiedProbabilities(fixedPValuesForNps).build();
		val result = mcs.run();

		println(result.get)
	}
}
