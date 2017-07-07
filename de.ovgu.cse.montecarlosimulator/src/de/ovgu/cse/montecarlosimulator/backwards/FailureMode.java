package de.ovgu.cse.montecarlosimulator.backwards;

import java.util.Map;

import de.ovgu.cse.vecs.saml.saml.Component;

public class FailureMode {
	Map<Component, Boolean> mode;
	
	public FailureMode(Map<Component, Boolean> mode) {
		this.mode = mode;
	}
	
	public Map<Component, Boolean> getMode() {
		return mode;
	}
}
