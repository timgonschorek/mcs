package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
//import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
//import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
//import de.ovgu.cse.vecs.saml.SamlSystem;
//import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.util.HashMap;
//import java.util.LinkedList;
//import java.util.List;


public class OptiPathGen{// implements ISamplePathGenerator {
//    public enum Solver{
//        z3, optiZ3, mathsat, optiMathsat
//    }
//
//    static {
//        System.loadLibrary("bwmclib");
//    }
//
//    Solver m_solver;
//    String m_cutset;
//
//    public OptiPathGen(Solver _s, String _cutsetPath) throws IOException {
//        m_solver = _s;
//        m_cutset = new String(Files.readAllBytes(Paths.get(_cutsetPath)));
//    }
//
//    public OptiPathGen(Solver _s) {
//        m_solver = _s;
//        //TODO: start SATDCCA
//    }
//
//    @Override
//    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,
//                                      StringBuilder debug, boolean printPath) throws IOException {
//
//        String samlModelAsJson = SamlFileHelper.prepareSamlSystemAsJSON(transformed);
//
//        String pathAsJSON = computeSamplePaths(samlModelAsJson, m_cutset, m_solver.name());
//        List<int[]> ret = new LinkedList<>();
//
//        Gson gson = new GsonBuilder().create();
//        JsonPathGenResult p = gson.fromJson(pathAsJSON, JsonPathGenResult.class);
//
//        SMTInterpolConnector con;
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
//
//        return null;
//    }

    private native String computeSamplePaths(String _json_model, String _json_cutsets, String _solver, int _nPaths, int _pathLength);

}
