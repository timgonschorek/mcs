package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.opencsv.CSVReader;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * \brief Loads a file containing a counter example file related to a saml model
 */
public class LoadPaths implements ISamplePathGenerator {
    /** path to file containing the paths*/
    private String m_inFile;
    private List<String[]> m_input;

    /**
     * \brief basic constructor
     * @param _inputFile file path to counter example file
     */
    public LoadPaths(String _inputFile) throws IOException {
        this.m_inFile = _inputFile;
        this.m_input = readCsvInput(_inputFile);
    }


    /**
     *
     * @param activeSamlSystem  <code>SamlSystem</code> representing the original saml model ast
     * @param transformed  <code>SamlSystem</code> representing the transformed saml model for simulation
     * @param probID  array mapping the probabilistic assignments to the corresponding model id
     * @param debug  debug output string builder
     * @param printPath  flag activating the printing of the path
     * @return  the parsed counter example paths
     */
    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) throws IOException {
        List<int[]> ret = new LinkedList<>();

        JsonReader jsonReader = new JsonReader(new FileReader(m_inFile));

        Gson gson = new GsonBuilder().create();
        JsonPathGenResult p = gson.fromJson(jsonReader, JsonPathGenResult.class);
        printPath(p.getPaths());
        SMTInterpolConnector con;
        for(HashMap<String, HashMap<Integer, String>> path : p.getPaths()){
            int[] retPath = new int[probID.length];
            con = new SMTInterpolConnector(transformed, probID);
            List<Integer> tmpPT = con.retrieveProbAssignments(path);

            for (int i=0; i < retPath.length; i++){
                retPath[i] = tmpPT.get(i);
            }
            ret.add(retPath);
        }
        return ret;
    }

    /**
     * \brief prints all variables of a path representing a failed state of a failure component
     * @param _paths
     */
    public void printPath(List<HashMap<String, HashMap<Integer, String>>> _paths){
        int cnt_path  = 1;
        for(HashMap<String, HashMap<Integer, String>> path : _paths) {
            Set<String> vars = path.keySet();
            Iterator<String> it = vars.iterator();
            while (it.hasNext()) {
                String tmpVarName = it.next();
                if(!tmpVarName.contains("fail")){
                    it.remove();
                }
            }
            System.out.println("***** Path: " + cnt_path++ + " *****");
            for (String v : vars){
                System.out.print(v + "\t");
            }
            System.out.print("\n");

            for (int i = 0; i < path.get(vars.iterator().next()).size(); i++){
                for (String varName : vars) {
                    System.out.print(path.get(varName).get(i) + "\t");
                }
                System.out.print("\n");
            }
        }
    }

    @Deprecated
    public List<int[]> getSamplePathsSimple(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) throws IOException {
        List<int[]> ret = new LinkedList<>();
        for (String[] tmp : this.m_input) {
            int[] path = new int[tmp.length];
            int ptr = 0;
            for (String proAss : tmp) {
                int t = new Integer(proAss);
                path[ptr++] = t;
            }
            ret.add(path);
        }

        return ret;
    }

    private List<String[]> readCsvInput(String _filePath) throws IOException {
        CSVReader reader = null;
        reader = new CSVReader(new FileReader(_filePath), ',');
        return reader.readAll();
    }

    protected List<String[]> getPaths() {
        return this.m_input;
    }
    protected void setPaths(List<String[]> _paths){
        this.m_input = _paths;
    }
}
