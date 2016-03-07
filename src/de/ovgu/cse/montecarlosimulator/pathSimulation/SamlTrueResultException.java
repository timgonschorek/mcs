package de.ovgu.cse.montecarlosimulator.pathSimulation;

import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVResult;

public class SamlTrueResultException extends RuntimeException {
	final NuSMVResult result;
	
	public SamlTrueResultException(NuSMVResult currentResult) {
		result = currentResult;
	}

	private static final long serialVersionUID = 7825514524797780496L;
	
	public NuSMVResult getResult() {
		return result;
	}

}
