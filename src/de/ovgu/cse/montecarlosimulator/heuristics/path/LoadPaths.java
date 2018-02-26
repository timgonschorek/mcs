package de.ovgu.cse.montecarlosimulator.heuristics.path;

import com.opencsv.CSVReader;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.LinkedList;
import java.util.List;

public class LoadPaths implements ISamplePathGenerator {
    private String m_inFile = "";

    public LoadPaths(String inputFile) {
        this.m_inFile = inputFile;
    }

    @Override
    public List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
        List<List<Integer>> ret = new LinkedList<>();
        CSVReader reader = null;
        try {
            reader = new CSVReader(new FileReader(this.m_inFile), ',');
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        while (reader.iterator().hasNext()) {
            List<Integer> path = new LinkedList<>();
            String[] tmp = reader.iterator().next();
            for (String proAss : tmp) {
                path.add(new Integer(proAss));
            }
            ret.add(path);
        }

        return ret;
    }
}
