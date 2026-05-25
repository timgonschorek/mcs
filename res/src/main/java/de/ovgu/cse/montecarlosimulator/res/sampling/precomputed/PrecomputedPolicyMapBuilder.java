package de.ovgu.cse.montecarlosimulator.res.sampling.precomputed;

import com.google.gson.GsonBuilder;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.OptiPathGen;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public final class PrecomputedPolicyMapBuilder {
    private final List<BigDecimal> originalProbabilities;
    private final List<Integer> correlations;
    private final BigDecimal minSamplingProbability;
    private final SamplingProbabilityOptimizer optimizer;

    public PrecomputedPolicyMapBuilder(List<BigDecimal> originalProbabilities,
                                       List<Integer> correlations,
                                       BigDecimal minSamplingProbability,
                                       SamplingProbabilityOptimizer optimizer) {
        this.originalProbabilities = immutableCopy(originalProbabilities, "originalProbabilities");
        this.correlations = immutableIntegerCopy(correlations, "correlations");
        this.minSamplingProbability = Objects.requireNonNull(minSamplingProbability, "minSamplingProbability");
        this.optimizer = Objects.requireNonNull(optimizer, "optimizer");
        if (this.originalProbabilities.isEmpty()) {
            throw new IllegalArgumentException("originalProbabilities must not be empty");
        }
        if (this.correlations.size() != this.originalProbabilities.size()) {
            throw new IllegalArgumentException("correlations size must match originalProbabilities size");
        }
    }

    public PrecomputedSamplingPolicy buildFromResidualPaths(Collection<ResidualPath> residualPaths) {
        LinkedHashMap<PrecomputedPolicyKey, List<int[]>> groupedPaths = new LinkedHashMap<>();
        if (residualPaths != null) {
            for (ResidualPath residualPath : residualPaths) {
                if (residualPath == null || isZeroPath(residualPath.getTransitionCounts())) {
                    continue;
                }
                groupedPaths
                        .computeIfAbsent(residualPath.getKey(), key -> new ArrayList<>())
                        .add(residualPath.getTransitionCounts());
            }
        }

        PrecomputedSamplingPolicy.Builder policy = PrecomputedSamplingPolicy.builder(originalProbabilities);
        for (Map.Entry<PrecomputedPolicyKey, List<int[]>> entry : groupedPaths.entrySet()) {
            List<BigDecimal> optimized = optimizer.optimize(
                    originalProbabilities,
                    copyPaths(entry.getValue()),
                    correlations,
                    minSamplingProbability);
            policy.put(entry.getKey(), sanitizeProbabilityVector(optimized));
        }
        return policy.build();
    }

    public PrecomputedSamplingPolicy buildFromPathJson(String pathJsonOrFile,
                                                       SamlSystem transformed,
                                                       ProbabilisticAssignment[] probID,
                                                       int pathLength) throws IOException {
        List<HashMap<String, HashMap<Integer, String>>> paths = readPathSteps(pathJsonOrFile);
        List<String> failureVariables = inferFailureVariables(paths);
        return buildFromPathSteps(paths, transformed, probID, failureVariables, pathLength);
    }

    public PrecomputedSamplingPolicy buildFromPathSteps(List<HashMap<String, HashMap<Integer, String>>> paths,
                                                        SamlSystem transformed,
                                                        ProbabilisticAssignment[] probID,
                                                        List<String> failureVariables,
                                                        int pathLength) {
        Objects.requireNonNull(transformed, "transformed");
        Objects.requireNonNull(probID, "probID");
        if (pathLength < 0) {
            throw new IllegalArgumentException("pathLength must be >= 0");
        }

        SMTInterpolConnector connector = new SMTInterpolConnector(transformed, probID);
        ArrayList<ResidualPath> residualPaths = new ArrayList<>();
        List<String> orderedFailureVariables = orderedFailureVariables(failureVariables);

        if (paths != null) {
            for (HashMap<String, HashMap<Integer, String>> path : paths) {
                residualPaths.addAll(extractResidualPaths(path, connector, orderedFailureVariables, pathLength));
            }
        }
        return buildFromResidualPaths(residualPaths);
    }

    public List<ResidualPath> extractResidualPaths(HashMap<String, HashMap<Integer, String>> path,
                                                   SMTInterpolConnector connector,
                                                   List<String> failureVariables,
                                                   int pathLength) {
        if (path == null || path.isEmpty()) {
            return Collections.emptyList();
        }
        int transitionSteps = Math.min(pathLength, Math.max(0, inferStepCount(path) - 1));
        if (transitionSteps == 0) {
            return Collections.emptyList();
        }

        int[][] cumulativeCounts = new int[transitionSteps + 1][originalProbabilities.size()];
        for (int step = 0; step < transitionSteps; step++) {
            HashMap<String, HashMap<Integer, String>> oneStep = slicePath(path, step, step + 1);
            List<Integer> stepCounts = connector.retrieveProbAssignments(oneStep);
            cumulativeCounts[step + 1] = add(cumulativeCounts[step], stepCounts);
        }

        ArrayList<ResidualPath> residualPaths = new ArrayList<>();
        int[] totalCounts = cumulativeCounts[transitionSteps];
        List<String> orderedFailureVariables = orderedFailureVariables(failureVariables);
        for (int prefix = 0; prefix < transitionSteps; prefix++) {
            int[] residualCounts = subtract(totalCounts, cumulativeCounts[prefix]);
            if (isZeroPath(residualCounts)) {
                continue;
            }
            int failureMask = failureMask(path, orderedFailureVariables, prefix);
            int remainingSteps = Math.max(0, pathLength - prefix);
            residualPaths.add(new ResidualPath(new PrecomputedPolicyKey(failureMask, remainingSteps), residualCounts));
        }
        return residualPaths;
    }

    public static List<HashMap<String, HashMap<Integer, String>>> readPathSteps(String pathJsonOrFile) throws IOException {
        if (pathJsonOrFile == null || pathJsonOrFile.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String content = pathJsonOrFile.trim();
        if (!content.startsWith("{") && !content.startsWith("[")) {
            Path path = Paths.get(pathJsonOrFile);
            if (!Files.isRegularFile(path)) {
                return Collections.emptyList();
            }
            content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        }

        JsonPathGenResult result = new GsonBuilder().create().fromJson(content, JsonPathGenResult.class);
        if (result == null) {
            return Collections.emptyList();
        }
        List<HashMap<String, HashMap<Integer, String>>> paths = result.getPaths();
        if (paths != null && !paths.isEmpty()) {
            return paths;
        }

        OptiPathGen.OptimizedGeneratedMcsResult optimized =
                new GsonBuilder().create().fromJson(content, OptiPathGen.OptimizedGeneratedMcsResult.class);
        return collectGeneratedPathSteps(optimized);
    }

    public static List<String> inferFailureVariables(Collection<HashMap<String, HashMap<Integer, String>>> paths) {
        TreeSet<String> variables = new TreeSet<>();
        if (paths != null) {
            for (HashMap<String, HashMap<Integer, String>> path : paths) {
                if (path == null) {
                    continue;
                }
                for (String variable : path.keySet()) {
                    if (isFailureVariable(variable)) {
                        variables.add(variable);
                    }
                }
            }
        }
        return new ArrayList<>(variables);
    }

    private List<BigDecimal> sanitizeProbabilityVector(List<BigDecimal> probabilities) {
        if (probabilities == null || probabilities.size() != originalProbabilities.size()) {
            return originalProbabilities;
        }

        ArrayList<BigDecimal> result = new ArrayList<>(probabilities.size());
        for (int i = 0; i < probabilities.size(); i++) {
            BigDecimal probability = probabilities.get(i);
            if (probability == null || probability.compareTo(minSamplingProbability) < 0) {
                probability = minSamplingProbability;
            }
            if (probability.compareTo(BigDecimal.ONE) > 0) {
                probability = BigDecimal.ONE;
            }
            result.add(probability.stripTrailingZeros());
        }
        return result;
    }

    private static boolean isFailureVariable(String variable) {
        if (variable == null) {
            return false;
        }
        return variable.contains("__fail__state") || variable.contains("fail__state");
    }

    private static int failureMask(HashMap<String, HashMap<Integer, String>> path,
                                   List<String> failureVariables,
                                   int step) {
        int mask = 0;
        for (int i = 0; i < failureVariables.size(); i++) {
            HashMap<Integer, String> values = path.get(failureVariables.get(i));
            if (values == null) {
                continue;
            }
            String value = values.get(step);
            if (value != null && !"0".equals(value)) {
                mask |= (1 << i);
            }
        }
        return mask;
    }

    private static int inferStepCount(HashMap<String, HashMap<Integer, String>> path) {
        int maxStep = -1;
        for (HashMap<Integer, String> values : path.values()) {
            if (values == null) {
                continue;
            }
            for (Integer step : values.keySet()) {
                if (step != null && step > maxStep) {
                    maxStep = step;
                }
            }
        }
        return maxStep + 1;
    }

    private static HashMap<String, HashMap<Integer, String>> slicePath(
            HashMap<String, HashMap<Integer, String>> path,
            int startStep,
            int endStep) {
        HashMap<String, HashMap<Integer, String>> sliced = new HashMap<>();
        for (Map.Entry<String, HashMap<Integer, String>> entry : path.entrySet()) {
            HashMap<Integer, String> values = entry.getValue();
            if (values == null) {
                continue;
            }
            HashMap<Integer, String> slicedValues = new HashMap<>();
            for (int step = startStep; step <= endStep; step++) {
                String value = values.get(step);
                if (value != null) {
                    slicedValues.put(step - startStep, value);
                }
            }
            if (!slicedValues.isEmpty()) {
                sliced.put(entry.getKey(), slicedValues);
            }
        }
        return sliced;
    }

    private int[] add(int[] base, List<Integer> increment) {
        if (increment.size() != base.length) {
            throw new IllegalArgumentException("path transition count length does not match probability vector length");
        }
        int[] result = base.clone();
        for (int i = 0; i < result.length; i++) {
            result[i] += increment.get(i);
        }
        return result;
    }

    private static int[] subtract(int[] left, int[] right) {
        int[] result = new int[left.length];
        for (int i = 0; i < left.length; i++) {
            result[i] = left[i] - right[i];
        }
        return result;
    }

    private static boolean isZeroPath(int[] transitionCounts) {
        if (transitionCounts == null) {
            return true;
        }
        for (int count : transitionCounts) {
            if (count != 0) {
                return false;
            }
        }
        return true;
    }

    private List<int[]> copyPaths(List<int[]> paths) {
        ArrayList<int[]> copy = new ArrayList<>(paths.size());
        for (int[] path : paths) {
            if (path == null || path.length != originalProbabilities.size()) {
                throw new IllegalArgumentException("residual path length must match probability vector length");
            }
            copy.add(path.clone());
        }
        return copy;
    }

    private static List<String> orderedFailureVariables(List<String> failureVariables) {
        if (failureVariables == null || failureVariables.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> ordered = new TreeSet<>(failureVariables);
        return new ArrayList<>(ordered);
    }

    private static List<HashMap<String, HashMap<Integer, String>>> collectGeneratedPathSteps(
            OptiPathGen.OptimizedGeneratedMcsResult result) {
        ArrayList<HashMap<String, HashMap<Integer, String>>> paths = new ArrayList<>();
        if (result == null) {
            return paths;
        }

        if (result.paths_by_cutset != null) {
            for (OptiPathGen.PathsByCutset pathsByCutset : result.paths_by_cutset) {
                if (pathsByCutset == null || pathsByCutset.paths == null) {
                    continue;
                }
                for (de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path path : pathsByCutset.paths) {
                    if (path != null) {
                        paths.add(path.getSteps());
                    }
                }
            }
        }

        if (result.paths != null) {
            for (de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path path : result.paths) {
                if (path != null) {
                    paths.add(path.getSteps());
                }
            }
        }
        return paths;
    }

    private static List<BigDecimal> immutableCopy(List<BigDecimal> values, String label) {
        Objects.requireNonNull(values, label);
        return Collections.unmodifiableList(new ArrayList<>(values));
    }

    private static List<Integer> immutableIntegerCopy(List<Integer> values, String label) {
        Objects.requireNonNull(values, label);
        return Collections.unmodifiableList(new ArrayList<>(values));
    }

    public static List<ResidualPath> residualPathsForInitialKey(List<int[]> paths, int pathLength) {
        if (paths == null || paths.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<ResidualPath> residualPaths = new ArrayList<>();
        PrecomputedPolicyKey initialKey = new PrecomputedPolicyKey(0, pathLength);
        for (int[] path : paths) {
            if (path != null) {
                residualPaths.add(new ResidualPath(initialKey, path));
            }
        }
        return residualPaths;
    }

    public static final class ResidualPath {
        private final PrecomputedPolicyKey key;
        private final int[] transitionCounts;

        public ResidualPath(PrecomputedPolicyKey key, int[] transitionCounts) {
            this.key = Objects.requireNonNull(key, "key");
            this.transitionCounts = Objects.requireNonNull(transitionCounts, "transitionCounts").clone();
        }

        public PrecomputedPolicyKey getKey() {
            return key;
        }

        public int[] getTransitionCounts() {
            return transitionCounts.clone();
        }
    }
}
