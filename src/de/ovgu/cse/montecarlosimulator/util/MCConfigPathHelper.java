package de.ovgu.cse.montecarlosimulator.util;

import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;

public class MCConfigPathHelper extends ConfigPathHelper {
	public static String getElbtunnelPath(String filePath) {
		return getTypePath(filePath, "Elbtunnel");
	}

	public static String getFFBPath(String filePath) {
		return getTypePath(filePath, "Funkfahrbetrieb");
	}
}
