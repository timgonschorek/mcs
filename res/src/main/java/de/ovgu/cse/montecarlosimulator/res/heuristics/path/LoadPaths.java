package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.opencsv.CSVReader;
import de.ovgu.cse.montecarlosimulator.res.heuristics.path.util.JsonPathGenResult;
import de.ovgu.cse.montecarlosimulator.utils.SMTInterpolConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang.ArrayUtils;

/**
 * \brief Loads a file containing a counter example file related to a saml model
 */
public class LoadPaths implements ISamplePathGenerator {
    /** path to file containing the paths*/
    private String m_inFile;
    private List<String[]> m_input;
    private String m_jsonInput;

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
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,
                                      StringBuilder debug, boolean printPath) throws IOException {
        List<int[]> ret = new LinkedList<>();

        JsonReader jsonReader = new JsonReader(new FileReader(m_inFile));
        Gson gson = new GsonBuilder().create();
        JsonPathGenResult p = gson.fromJson(jsonReader, JsonPathGenResult.class);
        SMTInterpolConnector con;
        for(HashMap<String, HashMap<Integer, String>> path : p.getPaths()){
        	//System.out.println(JsonPathToSchedulerString(path));
        	//System.out.println(path.toString());
            int[] retPath = new int[probID.length];
            con = new SMTInterpolConnector(transformed, probID);
            List<Integer> tmpPT = con.retrieveProbAssignments(path);

            debug.append("[");

            String pathString;
            for (int i=0; i < retPath.length; i++){
                retPath[i] = tmpPT.get(i);
                debug.append(tmpPT.get(i)).append(",");
            }
            debug.append("]").append(System.lineSeparator());
            ret.add(retPath);
            //System.out.println(ArrayUtils.toString(retPath));
        }
        return ret;
    }

    @Override
    public String getSamplePathsAsJson() {
        return this.m_inFile;
    }

    String JsonPathToSchedulerString(HashMap<String, HashMap<Integer, String>> path /*, ModelOrder*/) {
    	String pathString = "";
    	int pathLength = 0;
    	TreeMap<String, TreeMap<Integer, String>> sortedPath = new TreeMap<String, TreeMap<Integer, String>>();
    	for (Entry<String, HashMap<Integer, String>> entry : path.entrySet()) {
    		pathLength = entry.getValue().size();
    		//Todo: Use ModelOrder to get correct order
    		sortedPath.put(entry.getKey().toString(), new TreeMap<Integer, String>(entry.getValue()));
    	}
    	
    	for (int i = 0; i < pathLength; i++) {
    		for (TreeMap<Integer, String> value : sortedPath.values()) {
    			pathString += value.get(i);
    			pathString += ";";
    		}
    		pathString = pathString.substring(0, pathString.length()-1);
    		pathString += "-";
    	}
    	pathString = pathString.substring(0, pathString.length()-1);
    	return pathString;
    	
    }

    
    @Deprecated
    public List<int[]> getSamplePathsSimple(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[]
                                            probID, StringBuilder debug, boolean printPath) throws IOException {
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
