package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import org.eclipse.xtext.xbase.lib.BigDecimalExtensions;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class CSamplingAdapter implements ISampler {

    StringBuilder m_probstring = new StringBuilder();
    List<BigDecimal>  m_sampleProbs;
    static{
        System.loadLibrary("csim");
    }
    public CSamplingAdapter(List<BigDecimal> _sampled){
        int i = 0;
        this.m_sampleProbs = _sampled;
        m_probstring.append(_sampled.get(i++).toPlainString());

        for (; i<_sampled.size(); i++){
            m_probstring.append(";").append(_sampled.get(i).toPlainString());
        }
    }

    @Override
    public SamplingResult run(int _pathLength) {
        //System.out.println(m_probstring);
        String ret = computeSamplePaths(m_probstring.toString(),_pathLength, 1);

        return new Gson().fromJson(ret, SamplingResult.class);
    }

    public SimulationResult run(int _pathLength, int _runs) {
        //System.out.println(m_probstring);
        String retstr = computeSamplePaths(m_probstring.toString(),_pathLength, _runs);
        SimulationResult ret = new Gson().fromJson(retstr, SimulationResult.class);
        ret.setSampleProbs(m_sampleProbs);
        ret.setTrainingPathProb(BigDecimal.ZERO);
        return ret;
    }

    @Override
    public int[][] getPath() {
        return new int[0][];
    }

    private native String computeSamplePaths(String _probs, int _pathLength, int _run);

}
