package de.ovgu.cse.montecarlosimulator.evaluation;

import de.ovgu.cse.montecarlosimulator.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedList;

public class SamplingEvaluatorEx extends SamplingEvaluator {
    public class PathDist{
        private int m_cnt;
        private BigDecimal m_prob;
        private BigDecimal m_probRatio;
        public PathDist(BigDecimal _prob, BigDecimal _probRatio){
            this.m_cnt = 1;
            this.m_prob = _prob;
            this.m_probRatio = _probRatio;
        }

        void inc(){
            this.m_cnt++;
        }

        int getCnt(){
            return this.m_cnt;
        }

        BigDecimal getProb(){
            return this.m_prob;
        }

        BigDecimal getProbRatio(){
            return this.getProbRatio();
        }
    }

    LinkedHashMap<int[][], PathDist> m_pathDist = new LinkedHashMap<>();
    /**
     * \brief Constructor of the <code>SamplingEvaluator</code> class.
     *
     * @param _sampledProbs
     */
    public SamplingEvaluatorEx(BigDecimal[] _sampledProbs) {
        super(_sampledProbs);
    }

    public void addResult(SamplingResult _result){
        super.addResult(_result);
        PathDist pathDist;
        if ((pathDist = m_pathDist.get(_result.getStatVals())) != null){
            pathDist.inc();
        } else{
            m_pathDist.put(_result.getStatVals(), new PathDist(_result.getProb(), _result.getProbRatio()));
        }
    }

    public LinkedHashMap<int[][], PathDist> getPathDist() {
        return m_pathDist;
    }
}
