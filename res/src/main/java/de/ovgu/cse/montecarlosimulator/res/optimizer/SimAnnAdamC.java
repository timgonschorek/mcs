package de.ovgu.cse.montecarlosimulator.res.optimizer;

import java.math.BigDecimal;
import java.util.List;

public class SimAnnAdamC implements IOptimizer{

    private int[][] m_paths;
    private int[] m_dist;
    String alpha, beta1, beta2, minBorder, epsilon;
    static {
        System.loadLibrary("mcsopti");
    }

    public SimAnnAdamC(String _alpha, String _beta1, String _beta2, String _minBorder,
                         List<Integer> _dist, List<int[]> _paths,
                       String _convergenceEpsilon, boolean _v){
        m_paths = new int[_paths.size()][_paths.get(0).length];
        for(int i=0; i < _paths.size(); i++){
            for(int j=0; j < _paths.get(0).length; j++){
                m_paths[i][j] = _paths.get(i)[j];
            }
        }

        m_dist = new int[_dist.size()];
        int idx = 0;
        for(int val : _dist){
            m_dist[idx++] = val;
        }
        alpha = _alpha;
        beta1 = _beta1;
        beta2 = _beta2;
        minBorder = _minBorder;
        epsilon = _convergenceEpsilon;
    }

    private native String[] get_optimized_probs(int[][] _paths, String probs, String _alpha, String _beta1, String _beta2,
                                                String _epsilon, String _min_border, int[] _dist, int _runs);

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        String newProbs = _pNew[0].toPlainString();

        for(int i=1; i < _pNew.length; i++){
            newProbs += "," + _pNew[i].toPlainString();
        }
        System.out.println("Test1-1");
        System.out.println();
        String[] retVal = get_optimized_probs(m_paths, newProbs, alpha, beta1, beta2, epsilon, minBorder, m_dist, _maxItCnt);
        System.out.println("Test1-2");
        int idx = 0;
        for(String val : retVal){
            System.out.println(retVal[idx]);
            _pNew[idx++] = new BigDecimal(val);
        }

        return new BigDecimal(retVal[0]);
    }
}
