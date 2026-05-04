package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;


public class OptiPathGen implements ISamplePathGenerator {
    public enum Solver{
        z3, optiZ3, mathsat, optiMathsat
    }

    static {
        BwmcNativeLoader.load();
    }

    Solver m_solver;
    String m_cutset;
    String m_pathsAsJson;
    int m_pathLength, m_pathPerCutSet;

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

    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,
                                      StringBuilder debug, boolean printPath) throws IOException {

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
}
