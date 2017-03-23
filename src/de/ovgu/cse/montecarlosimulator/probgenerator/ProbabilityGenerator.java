package de.ovgu.cse.montecarlosimulator.probgenerator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import com.google.common.primitives.Ints;

import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

/**
 * The Algorithm provided by this class generates several new Probability
 * Vectors by using a given width (<1.0) like 0.1.
 * 
 * @author Ben Rabeler
 *
 */
public class ProbabilityGenerator {
    final BigDecimal width;
    final int[] pv;
    final int maxDistribution;
    final int pvLength;
    final HashMap<ProbabilisticAssignment, Integer> probAssignToIndex;

    public ProbabilityGenerator(int[] pv, HashMap<ProbabilisticAssignment, Integer> probAssignToIndex, BigDecimal width,
            SamlSystem system) {
        this.pv = pv;
        this.width = width;

        this.probAssignToIndex = probAssignToIndex;
        maxDistribution = Collections.max(Ints.asList(pv));
        pvLength = pv.length;
    }

    public GeneratedProbabilityResult calculateResult() {
        List<BigDecimal[]> result = new ArrayList<>();
        result.addAll(calculateResult(0, 1, BigDecimal.ZERO, new BigDecimal[pvLength]));

        return new GeneratedProbabilityResult(probAssignToIndex, result);
    }

    public Collection<? extends BigDecimal[]> calculateResult(int currentProb, int currentDistribution,
            BigDecimal usedProb, BigDecimal[] currentArray) {
        List<BigDecimal[]> result = new ArrayList<>();

        if (currentProb < pvLength - 1) {
            if (pv[currentProb + 1] != currentDistribution) {
                currentArray[currentProb] = BigDecimal.ONE.subtract(usedProb);
                currentDistribution++;
                result.addAll(calculateResult(currentProb + 1, currentDistribution, BigDecimal.ZERO, currentArray));
            } else {
                BigDecimal p_i = BigDecimal.ZERO;
                currentArray[currentProb] = p_i;

                while (usedProb.add(p_i)
                        .compareTo(BigDecimal.ONE) <= 0) {
                    BigDecimal[] newArray = ProbGeneratorUtils.getNewArray(currentArray, currentProb, p_i);
                    result.addAll(calculateResult(currentProb + 1, currentDistribution, usedProb.add(p_i), newArray));
                    p_i = p_i.add(width);
                }
            }
        } else {
            currentArray[currentProb] = BigDecimal.ONE.subtract(usedProb);
            result.add(currentArray);
        }

        return result;
    }

    public static class builder {
        ProbabilityExtractor extractor;
        BigDecimal width = new BigDecimal("0.1");
        private SamlSystem system;

        public builder setExtractor(ProbabilityExtractor extractor, SamlSystem system) {
            this.extractor = extractor;
            this.system = system;
            return this;
        }

        public builder setWidth(BigDecimal d) {
            width = d;
            return this;
        }

        public ProbabilityGenerator build() {
            extractor.initPvectors(system);
            return new ProbabilityGenerator(extractor.pv(), extractor.getProbAssignToIndex(), width, system);
        }

    }
}
