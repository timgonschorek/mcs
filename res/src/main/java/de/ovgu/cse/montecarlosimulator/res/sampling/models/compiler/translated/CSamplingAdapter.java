package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISamplingadapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

public class CSamplingAdapter implements ISamplingadapter {

    StringBuilder m_probstring = new StringBuilder();
    List<BigDecimal>  m_sampleProbs;

    public CSamplingAdapter(List<BigDecimal> _sampled){
        int i = 0;
        this.m_sampleProbs = _sampled;
        m_probstring.append(_sampled.get(i++).toPlainString());

        for (; i<_sampled.size(); i++){
            m_probstring.append(";").append(_sampled.get(i).toPlainString());
        }
    }


    public String getTrainingPaths(final List<Integer> _noSamplesPerRun, final int _lPath, List<BigDecimal> _sampled,
                                   ModelTranslatorStub _modelContructor, String _sigma, int _simThreads) {

        int[] samples = new int[_noSamplesPerRun.size()];

        for (int i = 0; i < _noSamplesPerRun.size(); i++) {
            samples[i] = _noSamplesPerRun.get(i);
        }

        System.out.println("SCHEDULER STRING");
        System.out.println(_sigma+";");
//        String t = "1;2=0:2;1:3|0;0=0:0;1:1|1;0=0:2;1:3|1;1=0:2,4;0:2,5;0:3,5;1:3,4";
        String[] retstr = computeSamplePaths(_sigma+";", m_probstring.toString(), _lPath, samples, 1, true);
//

        int b = retstr[0].indexOf("{");
        return retstr[0].substring(b);
    }

    public List<List<SimulationResult>> run(final List<Integer> _noSamplesPerRun, IOracle _sigma, final int _lPath,
                                            CILevel _ciLvl, List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                            int _simThreads) {
        List<List<SimulationResult>> retList = new LinkedList<>();
        retList.add(new LinkedList<SimulationResult>());
        int[] samples = new int[_noSamplesPerRun.size()];

        for (int i = 0; i < _noSamplesPerRun.size(); i++) {
            samples[i] = _noSamplesPerRun.get(i);
        }


        String[] retstr = computeSamplePaths(_sigma==null ? "" : _sigma.toString()+";", m_probstring.toString(), _lPath, samples, 1, false);
        try {
            //System.out.println("retstr: " + retstr[1]);
            retList = new Gson().fromJson(retstr[1], new TypeToken<List<List<SimulationResult>>>() {}.getType());

        }catch (Exception e){
            e.printStackTrace();
        }
        
        if (_sigma != null) {
        	int b = retstr[0].indexOf("{");
            String trainPaths =  retstr[0].substring(b);
            _sigma.updateOracle(trainPaths, false);
        }


//        ret.setSampleProbs(m_sampleProbs);
//        ret.setTrainingPathProb(BigDecimal.ZERO);
//        retList.get(0).add(ret);
//        System.out.println(retstr[0]);

//        System.out.println(retstr[1]);
        return retList;
    }

    private native String[] computeSamplePaths(String _sigma, String _probs, int _pathLength, int[] _noSamples, int _runs,
                                               boolean _train);

}
