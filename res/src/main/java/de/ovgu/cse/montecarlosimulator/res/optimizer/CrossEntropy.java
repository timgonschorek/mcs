package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class CrossEntropy implements IOptimizer {

    private int[][] m_paths;
    private BigDecimal[] probablity;

//    static {
//        System.loadLibrary("mcsopti");
//    }

    public CrossEntropy(List<int[]> _paths, BigDecimal[] orig_probality) {
        this.probablity = orig_probality;
        m_paths = new int[_paths.size()][_paths.get(0).length];
        for (int i = 0; i < _paths.size(); i++) {
            for (int j = 0; j < _paths.get(0).length; j++) {
                m_paths[i][j] = _paths.get(i)[j];
            }
        }
    }

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        BigDecimal calculatedProb;
        BigDecimal newProbability;
        BigDecimal denominator = BigDecimal.ZERO;
        BigDecimal neumarator = BigDecimal.ZERO; ;
        BigDecimal[] numerator_array = new BigDecimal[probablity.length];


        for (int i = 0; i < probablity.length; i++) {
            calculatedProb = BigDecimal.ZERO;
            neumarator = BigDecimal.ZERO;
            for (int j = 0; j < m_paths.length; j++) {
                if(j == m_paths.length-1){
                    calculatedProb = calculatedProb.add(probablity[i].multiply(new BigDecimal(m_paths[j][i])));
                    neumarator = neumarator.add(new BigDecimal(m_paths[j][i]));
                    numerator_array[i] = (neumarator);
                    denominator = denominator.add(calculatedProb);

                }else {
                    calculatedProb = calculatedProb.add(probablity[i].multiply(new BigDecimal(m_paths[j][i])));
                    neumarator = neumarator.add(new BigDecimal(m_paths[j][i]));
                    continue;
                }

            }


        }


        for(int i=0; i<numerator_array.length; i++){
            newProbability = numerator_array[i].divide(denominator,22, RoundingMode.UP);
            _pNew[i] = newProbability;
        }
        BigDecimal[] _pNew_cloned = _pNew.clone();

        for(int i=0; i<_pNew.length; i++){
            if(i%2 == 0){
                _pNew[i] = _pNew_cloned[i].divide(_pNew_cloned[i].add(_pNew_cloned[i+1]), RoundingMode.HALF_DOWN);
            }else{
                _pNew[i] = _pNew_cloned[i].divide(_pNew_cloned[i].add(_pNew_cloned[i-1]), RoundingMode.HALF_DOWN);
            }
        }

        return _pNew[0];
    }
}
