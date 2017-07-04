package de.ovgu.cse.montecarlosimulator.tests.simulation;

import org.eclipse.xtext.xbase.lib.InputOutput;

import de.ovgu.cse.montecarlosimulator.ExperimentResults;
import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;

public class asd {

	public static void main(String[] args) throws Exception {
		final String ffbPath = "testresources/nps.saml";
		MontecarloSimulation.Builder _builder = new MontecarloSimulation.Builder(ffbPath);
		MontecarloSimulation.Builder _setSimulationLength = _builder.setSimulationLength(100_000);
		MontecarloSimulation.Builder _setOptimize = _setSimulationLength.setOptimize(true);
		MontecarloSimulation.Builder _setPathLogging = _setOptimize.setPathLogging(false);
		MontecarloSimulation.Builder _setMaxHazardPathAmount = _setPathLogging.setMaxHazardPathAmount(200);
		MontecarloSimulation.Builder _setPathLength = _setMaxHazardPathAmount.setPathLength(50);
		final MontecarloSimulation mcs = _setPathLength.build();
		final ExperimentResults result = mcs.run();
		SimulationResult _get = result.get();
		InputOutput.<SimulationResult>println(_get);

	}

}
