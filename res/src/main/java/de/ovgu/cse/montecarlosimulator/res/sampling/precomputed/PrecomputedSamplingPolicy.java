package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Runtime policy for the precomputed simulator.
 *
 * <p>The wire format is intentionally simple because it is parsed from generated C code without a
 * JSON dependency:</p>
 *
 * <pre>
 * MCS_PRECOMPUTED_V1;transitions=2;default=0.3,0.7;entry=0,5:0.4,0.6
 * </pre>
 */
public final class PrecomputedSamplingPolicy {
    public static final String WIRE_VERSION = "MCS_PRECOMPUTED_V1";

    private final int transitionCount;
    private final List<BigDecimal> defaultProbabilities;
    private final Map<PrecomputedPolicyKey, List<BigDecimal>> entries;

    private PrecomputedSamplingPolicy(List<BigDecimal> defaultProbabilities,
                                      Map<PrecomputedPolicyKey, List<BigDecimal>> entries) {
        this.defaultProbabilities = validateProbabilities(defaultProbabilities, -1, "default");
        this.transitionCount = this.defaultProbabilities.size();

        LinkedHashMap<PrecomputedPolicyKey, List<BigDecimal>> copy = new LinkedHashMap<>();
        for (Map.Entry<PrecomputedPolicyKey, List<BigDecimal>> entry : entries.entrySet()) {
            copy.put(Objects.requireNonNull(entry.getKey(), "entry key"),
                    validateProbabilities(entry.getValue(), transitionCount, entry.getKey().serialize()));
        }
        this.entries = Collections.unmodifiableMap(copy);
    }

    public static Builder builder(List<BigDecimal> defaultProbabilities) {
        return new Builder(defaultProbabilities);
    }

    public static PrecomputedSamplingPolicy identity(List<BigDecimal> probabilities) {
        return builder(probabilities).build();
    }

    public int getTransitionCount() {
        return transitionCount;
    }

    public List<BigDecimal> getDefaultProbabilities() {
        return defaultProbabilities;
    }

    public Map<PrecomputedPolicyKey, List<BigDecimal>> getEntries() {
        return entries;
    }

    public List<BigDecimal> getProbabilitiesOrDefault(PrecomputedPolicyKey key) {
        List<BigDecimal> value = entries.get(key);
        return value == null ? defaultProbabilities : value;
    }

    public String serialize() {
        StringBuilder builder = new StringBuilder();
        builder.append(WIRE_VERSION)
                .append(";transitions=").append(transitionCount)
                .append(";default=").append(serializeProbabilities(defaultProbabilities));
        for (Map.Entry<PrecomputedPolicyKey, List<BigDecimal>> entry : entries.entrySet()) {
            builder.append(";entry=")
                    .append(entry.getKey().serialize())
                    .append(":")
                    .append(serializeProbabilities(entry.getValue()));
        }
        return builder.toString();
    }

    public static PrecomputedSamplingPolicy parse(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            throw new IllegalArgumentException("serialized policy must not be empty");
        }

        String[] tokens = serialized.split(";");
        if (tokens.length < 3 || !WIRE_VERSION.equals(tokens[0])) {
            throw new IllegalArgumentException("Unsupported policy format: " + serialized);
        }

        Integer transitionCount = null;
        List<BigDecimal> defaults = null;
        LinkedHashMap<PrecomputedPolicyKey, List<BigDecimal>> entries = new LinkedHashMap<>();

        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i];
            if (token.startsWith("transitions=")) {
                transitionCount = Integer.parseInt(token.substring("transitions=".length()));
            } else if (token.startsWith("default=")) {
                defaults = parseProbabilities(token.substring("default=".length()));
            } else if (token.startsWith("entry=")) {
                String entry = token.substring("entry=".length());
                int separator = entry.indexOf(':');
                if (separator < 0) {
                    throw new IllegalArgumentException("Invalid policy entry: " + token);
                }
                PrecomputedPolicyKey key = PrecomputedPolicyKey.parse(entry.substring(0, separator));
                entries.put(key, parseProbabilities(entry.substring(separator + 1)));
            } else {
                throw new IllegalArgumentException("Unknown policy token: " + token);
            }
        }

        if (transitionCount == null) {
            throw new IllegalArgumentException("Missing transitions token");
        }
        if (defaults == null) {
            throw new IllegalArgumentException("Missing default token");
        }
        if (defaults.size() != transitionCount) {
            throw new IllegalArgumentException("Default vector size does not match transition count");
        }
        return new PrecomputedSamplingPolicy(defaults, entries);
    }

    private static List<BigDecimal> validateProbabilities(List<BigDecimal> probabilities, int expectedSize, String label) {
        if (probabilities == null || probabilities.isEmpty()) {
            throw new IllegalArgumentException("Probability vector must not be empty: " + label);
        }
        if (expectedSize >= 0 && probabilities.size() != expectedSize) {
            throw new IllegalArgumentException("Probability vector has wrong size for " + label);
        }
        ArrayList<BigDecimal> copy = new ArrayList<>(probabilities.size());
        for (BigDecimal probability : probabilities) {
            if (probability == null) {
                throw new IllegalArgumentException("Probability must not be null: " + label);
            }
            if (probability.compareTo(BigDecimal.ZERO) <= 0 || probability.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException("Probability must be in (0,1]: " + probability);
            }
            copy.add(probability.stripTrailingZeros());
        }
        return Collections.unmodifiableList(copy);
    }

    private static String serializeProbabilities(List<BigDecimal> probabilities) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < probabilities.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(probabilities.get(i).toPlainString());
        }
        return builder.toString();
    }

    private static List<BigDecimal> parseProbabilities(String value) {
        String[] parts = value.split(",", -1);
        ArrayList<BigDecimal> probabilities = new ArrayList<>(parts.length);
        for (String part : parts) {
            probabilities.add(new BigDecimal(part));
        }
        return probabilities;
    }

    public static final class Builder {
        private final List<BigDecimal> defaultProbabilities;
        private final LinkedHashMap<PrecomputedPolicyKey, List<BigDecimal>> entries = new LinkedHashMap<>();

        private Builder(List<BigDecimal> defaultProbabilities) {
            this.defaultProbabilities = defaultProbabilities;
        }

        public Builder put(int failureMask, int remainingSteps, List<BigDecimal> probabilities) {
            entries.put(new PrecomputedPolicyKey(failureMask, remainingSteps), probabilities);
            return this;
        }

        public Builder put(PrecomputedPolicyKey key, List<BigDecimal> probabilities) {
            entries.put(key, probabilities);
            return this;
        }

        public PrecomputedSamplingPolicy build() {
            return new PrecomputedSamplingPolicy(defaultProbabilities, entries);
        }
    }
}
