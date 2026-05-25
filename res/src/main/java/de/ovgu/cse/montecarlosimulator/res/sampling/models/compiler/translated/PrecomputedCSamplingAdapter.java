package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedSamplingPolicy;
import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * C adapter for the precomputed importance-sampling simulator.
 *
 * <p>The original probability vector is still passed as {@code _probs}; the generated simulator
 * uses it for likelihood ratios. The policy string supplies the step-dependent sampling vector
 * {@code q} keyed by abstract failure state and remaining horizon.</p>
 */
public class PrecomputedCSamplingAdapter extends CSamplingAdapter {
    private final PrecomputedSamplingPolicy policy;
    private final String policyString;

    public PrecomputedCSamplingAdapter(List<BigDecimal> sampled, PrecomputedSamplingPolicy policy) {
        super(sampled);
        this.policy = Objects.requireNonNull(policy, "policy");
        if (policy.getTransitionCount() != sampled.size()) {
            throw new IllegalArgumentException("Policy transition count does not match sampled probability count");
        }
        this.policyString = policy.serialize();
    }

    public PrecomputedSamplingPolicy getPolicy() {
        return policy;
    }

    @Override
    public String getTrainingPaths(final List<Integer> _noSamplesPerRun, final int _lPath, List<BigDecimal> _sampled,
                                   ModelTranslatorStub _modelContructor, String _sigma, int _simThreads) {
        throw new UnsupportedOperationException("Precomputed sampling does not support scheduler training yet.");
    }

    @Override
    public List<List<SimulationResult>> run(final List<Integer> _noSamplesPerRun, IOracle _sigma, final int _lPath,
                                            CILevel _ciLvl, List<BigDecimal> _sampled,
                                            ModelTranslatorStub _modelContructor, int _simThreads) {
        int[] samples = toSampleArray(_noSamplesPerRun);
        String[] retstr = computeSamplePathsPrecomputed(
                _sigma == null ? "" : _sigma.toString() + ";",
                m_probstring.toString(),
                policyString,
                _lPath,
                samples,
                1,
                false);
        return parseSimulationResults(retstr);
    }

    private native String[] computeSamplePathsPrecomputed(String _sigma, String _probs, String _policy, int _pathLength,
                                                          int[] _noSamples, int _runs, boolean _train);
}
