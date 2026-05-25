package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import java.math.BigDecimal;
import java.util.List;

public interface SamplingProbabilityOptimizer {
    List<BigDecimal> optimize(List<BigDecimal> originalProbabilities,
                              List<int[]> residualPaths,
                              List<Integer> correlations,
                              BigDecimal minSamplingProbability);
}
