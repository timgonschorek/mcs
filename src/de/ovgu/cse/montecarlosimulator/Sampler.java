package de.ovgu.cse.montecarlosimulator;

import de.ovgu.cse.montecarlosimulator.simulator.SamlSimulatorConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.ValidationException;

public class Sampler {
	SamlSimulatorConnector simulator;
	
	public Sampler(SamlSystem system) throws ValidationException {
		simulator = new SamlSimulatorConnector(system);
	}

	public SimulationResult getResult() {
		// TODO Auto-generated method stub
		return null;
	}
}
