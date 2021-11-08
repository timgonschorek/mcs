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
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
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

    static {
        try {
            String pathToAdd = System.getProperty("user.dir");
            MethodHandles.Lookup cl = MethodHandles.privateLookupIn(ClassLoader.class, MethodHandles.lookup());
            VarHandle sys_paths = cl.findStaticVarHandle(ClassLoader.class, "usr_paths", String[].class);
            //get array of paths
            final String[] paths = (String[]) sys_paths.get();
//            System.out.println(paths[0]);
            //add the new path
            final String[] newPaths = Arrays.copyOf(paths, paths.length + 1);
            newPaths[newPaths.length-1] = pathToAdd;
            sys_paths.set(newPaths);
//            System.out.println(System.getProperty("user.dir"));
//            System.out.println(System.getProperty("java.library.path"));
            System.setProperty("java.library.path", System.getProperty("java.library.path") + ";" + ".");
//            System.out.println(System.getProperty("java.library.path"));

        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        System.loadLibrary("bwmclib");
    }

    Solver m_solver;
    String m_cutset;
    String m_pathsAsJson;
    int m_pathLength, m_pathPerCutSet;

    public OptiPathGen(Solver _s, String _cutsetPath, int _pathLenght, int _pathPerCutSet) throws IOException {
        m_solver = _s;
        m_cutset = new String(Files.readAllBytes(Paths.get(_cutsetPath)));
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

    private native String computeSamplePaths(String _json_model, String _json_cutsets, String _solver, int _nPaths, int _pathLength);

}
