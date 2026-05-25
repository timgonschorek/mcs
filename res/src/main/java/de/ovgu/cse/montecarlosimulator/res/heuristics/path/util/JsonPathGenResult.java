package de.ovgu.cse.montecarlosimulator.res.heuristics.path.util;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

public class JsonPathGenResult {
    List<Path> paths;

    public List<HashMap<String, HashMap<Integer, String>>> getPaths() {
        List<HashMap<String, HashMap<Integer, String>>> ret = new LinkedList<>();
        if (paths == null) {
            return ret;
        }
        for(Path p : paths)
        {
            ret.add(p.getSteps());
        }
        return ret;
    }
}
