package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;

public class SimAnnAdamC implements IOptimizer{

    private int[][] m_paths;
    static {
        System.loadLibrary("mcsopti");
    }

    SimAnnAdamC(int[][] _paths){
        m_paths = _paths.clone();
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
