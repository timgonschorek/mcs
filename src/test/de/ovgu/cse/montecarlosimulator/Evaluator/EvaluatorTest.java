package de.ovgu.cse.montecarlosimulator.Evaluator;

import de.ovgu.cse.montecarlosimulator.sampling.BigDecimalUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EvaluatorTest {

    @Test
    void incrementProbArray() {
        BigDecimal[] testArray = new BigDecimal[] {new BigDecimal("0.1"),new BigDecimal("0.1")};

        do {
            System.out.print("[");
            for (BigDecimal temp : testArray) {
                System.out.print(temp.toEngineeringString() + " ; ");
            }
            System.out.print("]\n");
        }while(Evaluator.incrementProbArray(testArray));
    }
}