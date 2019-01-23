package de.ovgu.cse.montecarlosimulator.heuristics.path;

import com.opencsv.CSVReader;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

/**
 * \brief Loads a file containing a counter example file related to a saml model
 */
public class LoadPaths implements ISamplePathGenerator {
    /** path to file containing the paths*/
    private String m_inFile;

    /**
     * \brief basic constructor
     * @param inputFile file path to counter example file
     */
    public LoadPaths(String inputFile) {
        this.m_inFile = inputFile;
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
        CSVReader reader = null;
        reader = new CSVReader(new FileReader(this.m_inFile), ',');

        for (String[] tmp : reader.readAll()) {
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
}
