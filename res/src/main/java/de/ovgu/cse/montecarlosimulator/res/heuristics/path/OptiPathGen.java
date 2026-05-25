package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.apache.commons.lang.NotImplementedException;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;


public class OptiPathGen implements ISamplePathGenerator {
    public enum Solver{
        z3, optiZ3, mathsat, optiMathsat
    }

    public enum McsAlgorithm {
        CARDINALITY("cardinality"),
        MODEL_SHRINK("model-shrink"),
        ENVIRONMENT("environment");

        private final String nativeName;

        McsAlgorithm(String nativeName) {
            this.nativeName = nativeName;
        }

        public String nativeName() {
            return nativeName;
        }
    }

    public static class GeneratedMcsReport {
        public String algorithm;
        public long elapsed_ms;
        public int count;
        public Integer max_cutsets;
        public Integer max_cutset_size;
        @SerializedName("minimal-cut-sets")
        public List<List<String>> minimalCutSets;
    }

    public static class OptimizedCutsetPathsReport {
        public List<OptimizedCutsetPath> cutsets;
        public int cutsets_total;
        public int cutsets_complete;
    }

    public static class OptimizedCutsetPath {
        public int cutset_id;
        public String cutset_name;
        public List<String> cutset;
        public OptimizedPathExtreme longest;
        public OptimizedPathExtreme shortest;
        public boolean complete;
    }

    public static class OptimizedPathExtreme {
        public boolean found;
        public Integer hazard_step;
        public Integer transition_count;
        public List<Integer> transition_count_ids;
        public List<Integer> transition_counts;
        public List<List<Integer>> transition_count_group_ids;
        public List<Integer> transition_group_counts;
        public Integer path_index;
        public Integer cutset_path_index;
    }

    public static class OptimizedGeneratedMcsResult {
        public List<de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path> paths;
        public List<PathsByCutset> paths_by_cutset;
        public GeneratedMcsReport generated_mcs;
        public OptimizedCutsetPathsReport optimized_cutset_paths;
    }

    public static class PathsByCutset {
        public String cutset;
        public List<de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path> paths;
        public int paths_count;
    }

    public static class GeneratedMcsOptimizedPathConfig {
        public final int pathLength;
        public final int pathsPerCutSet;
        public final int maxCutsets;
        public final int maxCutsetSize;
        public final McsAlgorithm mcsAlgorithm;

        public GeneratedMcsOptimizedPathConfig(
                int pathLength,
                int pathsPerCutSet,
                int maxCutsets,
                int maxCutsetSize,
                McsAlgorithm mcsAlgorithm) {
            this.pathLength = pathLength;
            this.pathsPerCutSet = pathsPerCutSet;
            this.maxCutsets = maxCutsets;
            this.maxCutsetSize = maxCutsetSize;
            this.mcsAlgorithm = mcsAlgorithm;
        }
    }

    static {
        BwmcNativeLoader.load();
    }

    Solver m_solver;
    String m_cutset;
    String m_pathsAsJson;
    int m_pathLength, m_pathPerCutSet;
    GeneratedMcsOptimizedPathConfig m_generatedMcsOptimizedPathConfig;

    public OptiPathGen(Solver _s, String _cutsetPath, int _pathLenght, int _pathPerCutSet) throws IOException {
        m_solver = _s;
        m_cutset = new String(Files.readAllBytes(Paths.get(_cutsetPath)));
        System.out.println(m_cutset);
        m_pathLength = _pathLenght;
        m_pathPerCutSet = _pathPerCutSet;
    }

    public OptiPathGen(Solver _s) {
        m_solver = _s;
        //TODO: start SATDCCA
    }

    public OptiPathGen(Solver _s, GeneratedMcsOptimizedPathConfig generatedMcsOptimizedPathConfig) {
        m_solver = _s;
        m_generatedMcsOptimizedPathConfig = generatedMcsOptimizedPathConfig;
    }

    public OptiPathGen enableGeneratedMcsOptimizedPathCounts(
            int pathLength,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm) {
        return enableGeneratedMcsOptimizedPathCounts(pathLength, 2, maxCutsets, maxCutsetSize, mcsAlgorithm);
    }

    public OptiPathGen enableGeneratedMcsOptimizedPathCounts(
            int pathLength,
            int pathsPerCutSet,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm) {
        m_generatedMcsOptimizedPathConfig = new GeneratedMcsOptimizedPathConfig(
                pathLength,
                pathsPerCutSet,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm);
        return this;
    }

    public OptiPathGen disableGeneratedMcsOptimizedPathCounts() {
        m_generatedMcsOptimizedPathConfig = null;
        return this;
    }

    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,
                                      StringBuilder debug, boolean printPath) throws IOException {
        if (m_generatedMcsOptimizedPathConfig != null) {
            return computeOptimizedPathCountsWithGeneratedMcs(
                    transformed,
                    probID,
                    m_generatedMcsOptimizedPathConfig.pathLength,
                    m_generatedMcsOptimizedPathConfig.pathsPerCutSet,
                    m_generatedMcsOptimizedPathConfig.maxCutsets,
                    m_generatedMcsOptimizedPathConfig.maxCutsetSize,
                    m_generatedMcsOptimizedPathConfig.mcsAlgorithm,
                    debug,
                    printPath);
        }

        String samlModelAsJson = SamlFileHelper.prepareSamlSystemAsJSON(transformed);

        System.out.println(m_cutset);
        String pathAsJSON = computeSamplePaths(samlModelAsJson, m_cutset, m_solver.name(), m_pathPerCutSet, m_pathLength);
        List<int[]> ret = new LinkedList<>();
        if(printPath)
            System.out.println(pathAsJSON);

        Path outPath = Paths.get("/tmp/paths.json");
        if(Files.notExists(outPath)){
            outPath = Files.createFile(outPath);
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(outPath.toFile()));

        try {
            writer.write(pathAsJSON);

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            writer.close();
        }

        m_pathsAsJson = pathAsJSON;

        Gson gson = new GsonBuilder().create();
        JsonPathGenResult p = gson.fromJson(pathAsJSON, JsonPathGenResult.class);


        p.getPaths().parallelStream().forEach( path ->
            {
                int[] retPath = new int[probID.length];
                        SMTInterpolConnector con = new SMTInterpolConnector(transformed, probID);
                List<Integer> tmpPT = con.retrieveProbAssignments(path);

                for (int i=0; i < retPath.length; i++){
                    retPath[i] = tmpPT.get(i);
                }
                ret.add(retPath);
            }
        );

//        for(HashMap<String, HashMap<Integer, String>> path : p.getPaths()){
//            int[] retPath = new int[probID.length];
//            con = new SMTInterpolConnector(transformed, probID);
//            List<Integer> tmpPT = con.retrieveProbAssignments(path);
//
//            for (int i=0; i < retPath.length; i++){
//                retPath[i] = tmpPT.get(i);
//            }
//            ret.add(retPath);
//        }

        return ret;
    }

    @Override
    public String getSamplePathsAsJson() {
        return m_pathsAsJson;
    }

    public String computeSamplePathsWithGeneratedMcs(
            SamlSystem transformed,
            int nPaths,
            int pathLength,
            long perCutsetTimeMs,
            boolean collectPathTimings,
            int maxRecordedPathTimings,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm) throws IOException {
        String samlModelAsJson = SamlFileHelper.prepareSamlSystemAsJSON(transformed);
        m_pathsAsJson = computeSamplePathsGeneratedMcs(
                samlModelAsJson,
                m_solver.name(),
                nPaths,
                pathLength,
                perCutsetTimeMs,
                collectPathTimings,
                maxRecordedPathTimings,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm.nativeName());
        return m_pathsAsJson;
    }

    public OptimizedGeneratedMcsResult computeOptimizedPathsWithGeneratedMcs(
            SamlSystem transformed,
            int pathLength,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm) throws IOException {
        return computeOptimizedPathsWithGeneratedMcs(
                transformed,
                2,
                pathLength,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm);
    }

    public OptimizedGeneratedMcsResult computeOptimizedPathsWithGeneratedMcs(
            SamlSystem transformed,
            int pathsPerCutSet,
            int pathLength,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm) throws IOException {
        String samlModelAsJson = SamlFileHelper.prepareSamlSystemAsJSON(transformed);
        m_pathsAsJson = computeOptimizedPathsGeneratedMcs(
                samlModelAsJson,
                m_solver.name(),
                pathsPerCutSet > 0 ? pathsPerCutSet : 2,
                pathLength,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm.nativeName());
        return new GsonBuilder().create().fromJson(m_pathsAsJson, OptimizedGeneratedMcsResult.class);
    }

    public List<int[]> computeOptimizedPathCountsWithGeneratedMcs(
            SamlSystem transformed,
            ProbabilisticAssignment[] probID,
            int pathLength,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm,
            StringBuilder debug,
            boolean printPath) throws IOException {
        return computeOptimizedPathCountsWithGeneratedMcs(
                transformed,
                probID,
                pathLength,
                2,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm,
                debug,
                printPath);
    }

    public List<int[]> computeOptimizedPathCountsWithGeneratedMcs(
            SamlSystem transformed,
            ProbabilisticAssignment[] probID,
            int pathLength,
            int pathsPerCutSet,
            int maxCutsets,
            int maxCutsetSize,
            McsAlgorithm mcsAlgorithm,
            StringBuilder debug,
            boolean printPath) throws IOException {
        int effectivePathsPerCutSet = pathsPerCutSet > 0 ? pathsPerCutSet : 2;
        String pathsJson = computeSamplePathsWithGeneratedMcs(
                transformed,
                effectivePathsPerCutSet,
                pathLength,
                -1L,
                false,
                0,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm);
        if (printPath) {
            System.out.println(pathsJson);
        }

        OptimizedGeneratedMcsResult result = new GsonBuilder().create().fromJson(pathsJson, OptimizedGeneratedMcsResult.class);
        List<int[]> paths = extractGeneratedPathCounts(result, transformed, probID, debug);
        if (!paths.isEmpty()) {
            return paths;
        }

        if (debug != null) {
            debug.append("BWMC generated MCS path API returned no concrete paths; trying optimized transition-count API.")
                    .append(System.lineSeparator());
        }
        result = computeOptimizedPathsWithGeneratedMcs(
                transformed,
                effectivePathsPerCutSet,
                pathLength,
                maxCutsets,
                maxCutsetSize,
                mcsAlgorithm);
        if (printPath) {
            System.out.println(m_pathsAsJson);
        }
        paths = extractGeneratedPathCounts(result, transformed, probID, debug);
        if (paths.isEmpty()) {
            paths = extractOptimizedTransitionCountPaths(result, probID.length, debug);
        }
        if (paths.isEmpty() && debug != null) {
            debug.append("BWMC generated MCS optimized path API returned no paths.")
                    .append(System.lineSeparator());
        }
        return paths;
    }

    private List<int[]> extractGeneratedPathCounts(
            OptimizedGeneratedMcsResult result,
            SamlSystem transformed,
            ProbabilisticAssignment[] probID,
            StringBuilder debug) {
        List<int[]> ret = new LinkedList<>();
        List<de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path> generatedPaths =
                collectGeneratedPaths(result);
        if (generatedPaths.isEmpty()) {
            return ret;
        }

        SMTInterpolConnector connector = new SMTInterpolConnector(transformed, probID);
        for (de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path path : generatedPaths) {
            if (path == null) {
                continue;
            }

            HashMap<String, HashMap<Integer, String>> steps = path.getSteps();
            if (steps == null || steps.isEmpty()) {
                continue;
            }

            List<Integer> counts = connector.retrieveProbAssignments(steps);
            int[] retPath = new int[probID.length];
            for (int i = 0; i < retPath.length; i++) {
                retPath[i] = counts.get(i);
            }
            ret.add(retPath);
            if (debug != null) {
                debug.append("generated path ")
                        .append(Arrays.toString(retPath))
                        .append(System.lineSeparator());
            }
        }
        return ret;
    }

    private List<de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path> collectGeneratedPaths(
            OptimizedGeneratedMcsResult result) {
        List<de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.Path> paths = new LinkedList<>();
        if (result == null) {
            return paths;
        }

        if (result.paths_by_cutset != null && !result.paths_by_cutset.isEmpty()) {
            for (PathsByCutset pathsByCutset : result.paths_by_cutset) {
                if (pathsByCutset != null && pathsByCutset.paths != null) {
                    paths.addAll(pathsByCutset.paths);
                }
            }
            return paths;
        }

        if (result.paths != null) {
            paths.addAll(result.paths);
        }
        return paths;
    }

    private List<int[]> extractOptimizedTransitionCountPaths(
            OptimizedGeneratedMcsResult result,
            int expectedCountLength,
            StringBuilder debug) {
        List<int[]> ret = new LinkedList<>();
        if (result == null
                || result.optimized_cutset_paths == null
                || result.optimized_cutset_paths.cutsets == null) {
            return ret;
        }

        for (OptimizedCutsetPath cutset : result.optimized_cutset_paths.cutsets) {
            addOptimizedTransitionCounts(ret, debug, cutset, "longest", cutset.longest, expectedCountLength);
            addOptimizedTransitionCounts(ret, debug, cutset, "shortest", cutset.shortest, expectedCountLength);
        }
        return ret;
    }

    private void addOptimizedTransitionCounts(
            List<int[]> paths,
            StringBuilder debug,
            OptimizedCutsetPath cutset,
            String extremeName,
            OptimizedPathExtreme extreme,
            int expectedCountLength) {
        if (extreme == null || !extreme.found) {
            return;
        }

        int[] counts = toDenseTransitionCounts(extreme, expectedCountLength);
        paths.add(counts);
        if (debug != null) {
            debug.append(cutset.cutset_name)
                    .append(" ")
                    .append(extremeName)
                    .append(" ")
                    .append(Arrays.toString(counts))
                    .append(System.lineSeparator());
        }
    }

    private int[] toDenseTransitionCounts(OptimizedPathExtreme extreme, int expectedCountLength) {
        if (extreme.transition_counts == null || extreme.transition_counts.isEmpty()) {
            if (expectedCountLength == 1 && extreme.transition_count != null) {
                return new int[]{extreme.transition_count};
            }
            throw new IllegalStateException("Native BWMC result did not contain transition_counts.");
        }

        if (extreme.transition_count_ids != null
                && extreme.transition_count_ids.size() == extreme.transition_counts.size()) {
            int[] counts = new int[expectedCountLength];
            boolean mappedByOneBasedId = true;
            for (int i = 0; i < extreme.transition_counts.size(); i++) {
                int targetIndex = extreme.transition_count_ids.get(i) - 1;
                if (targetIndex < 0 || targetIndex >= expectedCountLength) {
                    mappedByOneBasedId = false;
                    break;
                }
                counts[targetIndex] = extreme.transition_counts.get(i);
            }
            if (mappedByOneBasedId) {
                return counts;
            }
        }

        if (extreme.transition_counts.size() == expectedCountLength) {
            int[] counts = new int[expectedCountLength];
            for (int i = 0; i < expectedCountLength; i++) {
                counts[i] = extreme.transition_counts.get(i);
            }
            return counts;
        }

        throw new IllegalStateException(
                "Native BWMC transition_counts length "
                        + extreme.transition_counts.size()
                        + " does not match expected probabilistic assignment count "
                        + expectedCountLength
                        + ".");
    }

    /**
     * JNI entry point for qualitative hazard-path generation on minimal cut sets (MCS).
     * <p>
     * The {@code cutset} argument is expected as JSON object with key {@code "minimal-cut-sets"},
     * e.g. {@code {"minimal-cut-sets":[["compA"],["compB","compC"]]}}.
     * </p>
     */
    /**
     * Computes qualitative hazard paths for the given model and MCS input.
     *
     * @param samlModel SAM-L model content as string.
     * @param cutset JSON string containing minimal cut sets.
     * @param solver solver backend name; currently only {@code "optiZ3"} is supported.
     * @param nPaths maximum number of paths per cut set; use a negative value for no limit.
     * @param pathLength maximal path length / unrolling depth.
     * @return JSON string with witness paths; for non-empty cut set lists it also contains
     *         {@code quali_cutset_analysis}. On errors, JSON contains an {@code error} field.
     */
    public native String computeSamplePaths(
            String samlModel,
            String cutset,
            String solver,
            int nPaths,
            int pathLength
    );

    /**
     * Computes qualitative hazard paths with optional per-cutset time budget and timing details.
     *
     * @param samlModel SAM-L model content as string.
     * @param cutset JSON string containing minimal cut sets.
     * @param solver solver backend name; currently only {@code "optiZ3"} is supported.
     * @param nPaths maximum number of paths per cut set; use a negative value for no limit.
     * @param pathLength maximal path length / unrolling depth.
     * @param perCutsetTimeMs time budget per cut set in milliseconds; use a negative value
     *                        to disable the time budget.
     * @param collectPathTimings whether per-path timing data should be collected.
     * @param maxRecordedPathTimings maximum number of per-path timing entries to keep;
     *                               values less than or equal to zero disable timing entries.
     * @return JSON string with witness paths and {@code quali_cutset_analysis}; on errors,
     *         JSON contains an {@code error} field.
     */
    public native String computeSamplePathsTimeboxed(
            String samlModel,
            String cutset,
            String solver,
            int nPaths,
            int pathLength,
            long perCutsetTimeMs,
            boolean collectPathTimings,
            int maxRecordedPathTimings
    );

    public native String computeSamplePathsGeneratedMcs(
            String samlModel,
            String solver,
            int nPaths,
            int pathLength,
            long perCutsetTimeMs,
            boolean collectPathTimings,
            int maxRecordedPathTimings,
            int maxCutsets,
            int maxCutsetSize,
            String mcsAlgorithm
    );

    public native String computeOptimizedPathsGeneratedMcs(
            String samlModel,
            String solver,
            int nPaths,
            int pathLength,
            int maxCutsets,
            int maxCutsetSize,
            String mcsAlgorithm
    );
}
