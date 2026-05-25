package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs.CeresStub;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class CeresSamplingProbabilityOptimizer implements SamplingProbabilityOptimizer {
    @Override
    public List<BigDecimal> optimize(List<BigDecimal> originalProbabilities,
                                     List<int[]> residualPaths,
                                     List<Integer> correlations,
                                     BigDecimal minSamplingProbability) {
        if (residualPaths == null || residualPaths.isEmpty()) {
            return new ArrayList<>(originalProbabilities);
        }

        double[] probabilities = new double[originalProbabilities.size()];
        for (int i = 0; i < originalProbabilities.size(); i++) {
            probabilities[i] = originalProbabilities.get(i).doubleValue();
        }

        BigDecimal[] optimized = new BigDecimal[originalProbabilities.size()];
        CeresStub optimizer = new CeresStub(probabilities, residualPaths, correlations, minSamplingProbability);
        optimizer.optimize(optimized, -1);

        ArrayList<BigDecimal> result = new ArrayList<>(optimized.length);
        for (BigDecimal probability : optimized) {
            result.add(probability);
        }
        return result;
    }
}
