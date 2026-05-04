package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.PathHelper;
import de.ovgu.cse.montecarlosimulator.utils.ProbabilisticAssignmentRetriever;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class BwmcPathProbabilityService {

    public static class BwmcPathProbabilityRequest {
        public final String modelFilePath;
        public final String cutsetFilePath;
        public final OptiPathGen.Solver solver;
        public final int pathLength;
        public final int pathsPerCutSet;
        public final boolean normalize;

        public BwmcPathProbabilityRequest(String modelFilePath, String cutsetFilePath, OptiPathGen.Solver solver,
                                          int pathLength, int pathsPerCutSet, boolean normalize) {
            this.modelFilePath = modelFilePath;
            this.cutsetFilePath = cutsetFilePath;
            this.solver = solver;
            this.pathLength = pathLength;
            this.pathsPerCutSet = pathsPerCutSet;
            this.normalize = normalize;
        }
    }

    public static class PathProbabilityEntry {
        public int index;
        public String probability;
        public String normalizedProbability;
        public List<Integer> assignmentCounts;
        public Map<String, HashMap<Integer, String>> steps;
    }

    public static class BwmcPathProbabilityResult {
        public String model;
        public String solver;
        public int pathLength;
        public int pathsPerCutset;
        public boolean normalized;
        public int pathCount;
        public String totalPathProbability;
        public List<PathProbabilityEntry> paths = new LinkedList<>();
    }

    public BwmcPathProbabilityResult compute(BwmcPathProbabilityRequest request) throws IOException, SamlException {
        SamlSystem activeSamlSystem = SamlFileHelper.getSamlSystemFromFile(request.modelFilePath);
        SamlSystem transformed = SamlFileHelper.prepareSamlSystem(activeSamlSystem);

        ProbabilisticAssignmentRetriever retriever = new ProbabilisticAssignmentRetriever(transformed);
        retriever.retrieveProbabilisticAssignments();

        String samlModelAsJson = SamlFileHelper.prepareSamlSystemAsJSON(transformed);
        String cutsetJson = new String(Files.readAllBytes(Paths.get(request.cutsetFilePath)), StandardCharsets.UTF_8);

        OptiPathGen optiPathGen = new OptiPathGen(request.solver);
        String pathsJson = optiPathGen.computeSamplePaths(
                samlModelAsJson,
                cutsetJson,
                request.solver.name(),
                request.pathsPerCutSet,
                request.pathLength
        );

        JsonObject rawResult = new JsonParser().parse(pathsJson).getAsJsonObject();
        if (rawResult.has("error")) {
            throw new IllegalStateException("BWMC path generation failed: " + rawResult.get("error").toString());
        }

        Gson gson = new GsonBuilder().create();
        JsonPathGenResult parsedPaths = gson.fromJson(rawResult, JsonPathGenResult.class);
        List<HashMap<String, HashMap<Integer, String>>> generatedPaths =
                parsedPaths == null ? Collections.emptyList() : parsedPaths.getPaths();
        if (generatedPaths == null) {
            generatedPaths = Collections.emptyList();
        }

        SMTInterpolConnector connector = new SMTInterpolConnector(transformed, retriever.getProbID());
        BigDecimal totalPathProbability = BigDecimal.ZERO;
        List<PathProbabilityEntry> entries = new ArrayList<>();

        for (int i = 0; i < generatedPaths.size(); i++) {
            HashMap<String, HashMap<Integer, String>> path = generatedPaths.get(i);
            List<Integer> assignmentCountList = connector.retrieveProbAssignments(path);
            int[] assignmentCounts = toIntArray(assignmentCountList);
            BigDecimal probability = PathHelper.calcPathWeight(assignmentCounts, retriever.getProbabilities());

            PathProbabilityEntry entry = new PathProbabilityEntry();
            entry.index = i;
            entry.probability = asDecimalString(probability);
            entry.assignmentCounts = assignmentCountList;
            entry.steps = path;

            entries.add(entry);
            totalPathProbability = totalPathProbability.add(probability);
        }

        if (request.normalize) {
            for (PathProbabilityEntry entry : entries) {
                BigDecimal pathProbability = new BigDecimal(entry.probability);
                BigDecimal normalized = totalPathProbability.compareTo(BigDecimal.ZERO) == 0
                        ? BigDecimal.ZERO
                        : pathProbability.divide(totalPathProbability, MathContext.DECIMAL128);
                entry.normalizedProbability = asDecimalString(normalized);
            }
        }

        BwmcPathProbabilityResult result = new BwmcPathProbabilityResult();
        result.model = request.modelFilePath;
        result.solver = request.solver.name();
        result.pathLength = request.pathLength;
        result.pathsPerCutset = request.pathsPerCutSet;
        result.normalized = request.normalize;
        result.pathCount = entries.size();
        result.totalPathProbability = asDecimalString(totalPathProbability);
        result.paths = entries;

        return result;
    }

    public String toJson(BwmcPathProbabilityResult result, boolean pretty) {
        GsonBuilder gsonBuilder = new GsonBuilder();
        if (pretty) {
            gsonBuilder.setPrettyPrinting();
        }
        return gsonBuilder.create().toJson(result);
    }

    private static int[] toIntArray(List<Integer> values) {
        int[] ret = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            ret[i] = values.get(i);
        }
        return ret;
    }

    private static String asDecimalString(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
