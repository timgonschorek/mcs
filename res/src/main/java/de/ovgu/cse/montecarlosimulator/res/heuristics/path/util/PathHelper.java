package de.ovgu.cse.montecarlosimulator.res.heuristics.path.util;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class PathHelper {
    /**
     * This methods compute the probability weight of each hazard path relative to the sum of all probabilities. This
     * means, all probabilities get normalized relative to the sum of all path probabilities.
     *
     * @param _paths    hazard paths
     * @param _probs    probabilities of the probabilistic assignments
     * @param _relPathProb  output array containing the normalized probabilities of each path
     * @return  sum of all path probabilities
     */
    public static BigDecimal calcProbWeight(List<int[]> _paths, List<BigDecimal> _probs, BigDecimal[] _relPathProb, int[] _ptrHighestProbPath) {
        BigDecimal ret = BigDecimal.ZERO;
        BigDecimal highestPathWeight = BigDecimal.ZERO;
        BigDecimal[] pathWeights = new BigDecimal[_paths.size()];
        int ptrPathWeights = 0, ptrHighestPathWeight = 0;
        for (int[] path : _paths) {
            pathWeights[ptrPathWeights] = calcPathWeight(path, _probs);
            System.out.println("Path_" + ptrPathWeights  + ": "+ pathWeights[ptrPathWeights]);
            if(pathWeights[ptrPathWeights].compareTo(highestPathWeight) == 1){
                highestPathWeight = pathWeights[ptrPathWeights];
                ptrHighestPathWeight = ptrPathWeights;
            }
            ret = ret.add(pathWeights[ptrPathWeights++]);
        }

        //calc the relative pmcsopti.dll
        //mcsopti.exp
        //mcsopti.ilk
        //mcsopti.lib
        //mcsopti.pdbortion of one path of the complete path weight
        while(--ptrPathWeights >= 0){
           _relPathProb[ptrPathWeights] = pathWeights[ptrPathWeights].divide(ret, MathContext.DECIMAL128);
        }
         _ptrHighestProbPath[0] = new Integer(ptrHighestPathWeight).intValue();
        
        return ret;
    }
    public static BigDecimal calcPathWeight(int[] _path, List<BigDecimal> _probs){
        BigDecimal pathWeight = BigDecimal.ONE;
        for (int i = 0; i < _path.length; i++) {
            pathWeight = pathWeight.multiply(_probs.get(i).pow(_path[i]));
        }

        return pathWeight;
    }
}
