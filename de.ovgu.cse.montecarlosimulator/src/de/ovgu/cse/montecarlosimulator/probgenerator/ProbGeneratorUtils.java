package de.ovgu.cse.montecarlosimulator.probgenerator;

import java.math.BigDecimal;

public class ProbGeneratorUtils {
    public static BigDecimal[] getNewArray(BigDecimal[] currentArray, int currentProb, BigDecimal p_i) {
        BigDecimal[] newArray = new BigDecimal[currentArray.length];
        for (int i = 0; i < currentProb; i++) {
            newArray[i] = currentArray[i];
        }
        newArray[currentProb] = p_i;
        return newArray;
    }
}
