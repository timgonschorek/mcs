package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.res.optimizer.cstubs.CeresStub;

import java.math.BigDecimal;
import java.util.List;

public class FrprmStub  implements IOptimizer{

    private int[][] m_paths;
    private int[] m_dist;
    BigDecimal probWeight;
    BigDecimal[] relPathProbWeight;
    List<BigDecimal> pp;
    List<int[]> witnessPaths;
    List<Integer> p_distMap;
    BigDecimal minBorder;
    BigDecimal epsilon;
    GoalVarFuncDefinition gvfd;
    static {
        // Both FrprmStub and CeresStub use libmcsopti; route lookup through the shared loader
        // so the multi-directory search heuristic (env, -D, target/, /opt/mcs/...) applies here too.
        CeresStub.loadNativeLibrary();
    }

    public FrprmStub(BigDecimal _probWeight, final BigDecimal[] _relPathWeigth, List<BigDecimal> _pp, List<int[]> _paths,
                     List<Integer> _p_distMap, BigDecimal _minBorder, BigDecimal _epsilon, GoalVarFuncDefinition _gvfd) {
        this.probWeight = _probWeight;
        this.relPathProbWeight = _relPathWeigth;
        this.pp = _pp;
        this.witnessPaths = _paths;
        this.p_distMap = _p_distMap;
        this.minBorder = _minBorder;
        this.epsilon= _epsilon;
        this.gvfd = _gvfd;

        m_paths = new int[_paths.size()][_paths.get(0).length];
        for(int i=0; i < _paths.size(); i++){
            for(int j=0; j < _paths.get(0).length; j++){
                m_paths[i][j] = _paths.get(i)[j];
            }
        }

        m_dist = new int[_p_distMap.size()];
        int idx = 0;
        for(int val : _p_distMap){
            m_dist[idx++] = val;
        }
        minBorder = _minBorder;
    }

    private native String[] get_optimized_probs(int[][] _paths, String probs, String _epsilon, String _min_border,
                                                int[] _dist, int _runs);

    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        String newProbs = _pNew[0].toPlainString();

        for(int i=1; i < _pNew.length; i++){
            newProbs += "," + _pNew[i].toPlainString();
        }

        String[] retVal = get_optimized_probs(m_paths, newProbs,  epsilon.toEngineeringString(), minBorder.toEngineeringString(), m_dist, _maxItCnt);

        int idx = 0;
        for(String val : retVal){
//            System.out.println(retVal[idx]);
            _pNew[idx++] = new BigDecimal(val);
        }

        return new BigDecimal(retVal[0]);
    }
}