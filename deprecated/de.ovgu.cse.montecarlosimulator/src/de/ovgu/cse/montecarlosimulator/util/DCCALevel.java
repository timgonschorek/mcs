package de.ovgu.cse.montecarlosimulator.util;

public enum DCCALevel {
	NONE, ALL, MINIMAL;
	
	public static DCCALevel lookup(String input) {
		if (input.equals("all")) {
			return ALL;
		} else if (input.equals(MINIMAL)) {
			return MINIMAL;
		} else {
			return NONE;
		}
	}
}
