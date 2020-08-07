package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.util.List;

public class SimAnnAdamC implements IOptimizer{

    private int[][] m_paths;
    static {
        System.loadLibrary("mcsopti");
    }

    public SimAnnAdamC(List<int[]> _paths){
        m_paths = new int[_paths.size()][_paths.get(0).length];
        for(int i=0; i < _paths.size(); i++){
            for(int j=0; j < _paths.get(0).length; j++){
                m_paths[i][j] = _paths.get(i)[j];
            }
        }
    }

    private native String[] get_optimized_probs(int[][] _paths, double[] probs);

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        double[] newProbs = new double[_pNew.length];
        for(int i=0; i < _pNew.length; i++){
            newProbs[i] = _pNew[i].doubleValue();
        }
        String[] retVal = get_optimized_probs(m_paths, newProbs);
        System.out.println(retVal[0]);

        return new BigDecimal(retVal[0]);
    }
}
