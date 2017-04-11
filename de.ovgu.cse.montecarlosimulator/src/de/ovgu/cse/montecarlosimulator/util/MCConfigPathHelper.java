package de.ovgu.cse.montecarlosimulator.util;

import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;

public class MCConfigPathHelper extends ConfigPathHelper {
    public static String getElbtunnelPath(String filePath) {
        return getTypePath(filePath, "Elbtunnel");
    }

    public static String getFFBPath(String filePath) {
        return getTypePath(filePath, "Funkfahrbetrieb");
    }

    public static String getAirbagPath(String filePath) {
        return getTypePath(filePath, "AirbagModel");
    }

    public static String getAirbagSimple(String filePath) {
        return getTypePath(filePath, "AirbagSimple");
    }
    
    public static String getPZBPath(String filePath) { 
        return getTypePath(filePath, "PZB"); 
    } 
}
