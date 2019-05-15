package de.ovgu.cse.montecarlosimulator.heuristics.path.util;

import java.awt.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class PathHelper {
    public static BigDecimal calcProbWeight(List<int[]> _paths, BigDecimal[] _probs, BigDecimal[] _relPathProb) {
        BigDecimal ret = BigDecimal.ZERO;
        BigDecimal highestPathWeight = BigDecimal.ZERO;
        BigDecimal[] pathWeights = new BigDecimal[_paths.size()];
        int ptrPathWeights = 0;
        for (int[] path : _paths) {
            pathWeights[ptrPathWeights] = calcPathWeight(path, _probs);
            if(pathWeights[ptrPathWeights].compareTo(highestPathWeight) == 1){
                highestPathWeight = pathWeights[ptrPathWeights];
            }
            ret = ret.add(pathWeights[ptrPathWeights++]);
        }

        //calc the relative portion of one path of the complete path weight
        while(--ptrPathWeights >= 0){
           _relPathProb[ptrPathWeights] = pathWeights[ptrPathWeights].divide(highestPathWeight, MathContext.DECIMAL128);
//           _relPathProb[ptrPathWeights] = pathWeights[ptrPathWeights].divide(ret, MathContext.DECIMAL128);
        }

        return ret;
    }
    public static BigDecimal calcPathWeight(int[] _path, BigDecimal[] _probs){
        BigDecimal pathWeight = BigDecimal.ONE;
        for (int i = 0; i < _path.length; i++) {//_path.length
            pathWeight = pathWeight.multiply(_probs[i].pow(_path[i]));
        }

        return pathWeight;
    }
}
