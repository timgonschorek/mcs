package de.ovgu.cse.montecarlosimulator.res.heuristics.path.util;

import java.util.HashMap;
import java.util.List;

public class Path {

    private List<Step> steps;

    /***
     *
     * @return Hashmap of the form Variable: [Step : Value]+
     */
    public HashMap<String, HashMap<Integer, String>> getSteps() {
        HashMap<String, HashMap<Integer, String>> ret = new HashMap<>();
        for(Step s : steps){
            for(Valuation valu : s.getValuations()){
                if (!ret.containsKey(valu.getId())){
                    ret.put(valu.getId(), new HashMap<>());
                }
                ret.get(valu.getId()).put(new Integer(s.getStep()), valu.getVal());
            }
        }
        return ret;
    }
}
