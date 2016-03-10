package de.ovgu.cse.montecarlosimulator.probgenerator;

public class ProbGeneratorUtils {
	public static Double[] getNewArray(Double[] currentArray, int currentProb, double p_i) {
		Double[] newArray = new Double[currentArray.length];
		for (int i = 0; i < currentProb; i++) {
			newArray[i] = currentArray[i];
		}
		newArray[currentProb] = p_i;
		return newArray;
	}
}
