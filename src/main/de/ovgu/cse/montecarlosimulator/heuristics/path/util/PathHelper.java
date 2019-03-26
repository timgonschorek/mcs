package de.ovgu.cse.montecarlosimulator.heuristics.path.util;

import java.math.BigDecimal;
import java.util.List;

public class PathHelper {
    public static BigDecimal calcProbWeight(List<int[]> _paths, BigDecimal[] _probs) {
        BigDecimal ret = BigDecimal.ZERO;

        for (int[] path : _paths) {
            ret = ret.add(calcPathWeight(path, _probs));
        }

        return ret;
    }
    public static BigDecimal calcPathWeight(int[] _path, BigDecimal[] _probs){
        BigDecimal pathWeight = BigDecimal.ONE;
        for (int i = 0; i < _path.length; i++) {
            pathWeight = pathWeight.multiply(_probs[i].pow(_path[i]));
        }
        return pathWeight;
    }
}
