package de.ovgu.cse.montecarlosimulator.res.sampling;

import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISamplingadapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.CSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.JavaSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;
import de.ovgu.cse.montecarlosimulator.scheduler.SeedScheduler;
import de.ovgu.cse.montecarlosimulator.utils.Timer;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.*;

public class MCSimulator {
    public enum SIM_OPT{
        java,
        cpp
    }

    private ModelTranslatorStub m_stub;
    private SIM_OPT m_simOpt;

    public MCSimulator(String _simFilePath,  SIM_OPT _simOpt, boolean _samlInput, boolean debug) throws IOException, SamlException {
        String filePath = "";
        String sourceFile = "";
        if(_samlInput){
            filePath = _simFilePath;
        }else
        {
            sourceFile = _simFilePath;
        }
        m_stub =  new ModelTranslatorStub(filePath, _simOpt==SIM_OPT.cpp ? Modifier.Names.MCSCTC : Modifier.Names.MCSJAVATC, sourceFile, debug);

        m_simOpt = _simOpt;
    }

    public boolean trainScheduler(List<BigDecimal> _probs, SeedScheduler _schd,  int _noRuns, int _simThreads, List<Integer> _noSamplesPerRun, int _pathLength, CILevel _ciLvl, Timer _t, boolean _v){

        ISamplingadapter sampler = null;
        if(m_simOpt == SIM_OPT.java){
            sampler = new JavaSamplingAdapter(_probs);
        }else if(m_simOpt == SIM_OPT.cpp){
            sampler = new CSamplingAdapter(_probs);
        }

        for (int i = 0; i < _noRuns; i++) {
            String retString = ((CSamplingAdapter) sampler).getTrainingPaths(_noSamplesPerRun, _pathLength, _probs, m_stub, _schd.toString(), _simThreads);
//        System.out.println(retString);

//        System.out.println(_schd);
            _schd = _schd.updateScheduler(retString, true);
//        System.out.println(_schd);
        }
        return true;
    }

    public synchronized List<List<List<SimulationResult>>> run(List<BigDecimal> _probs, IOracle _sigma, int _noRuns, int _simThreads, List<Integer> _noSamplesPerRun, int _pathLength, CILevel _ciLvl, Timer _t, boolean _v){
        ArrayList<List<List<SimulationResult>>> simulationResults = new ArrayList<>();

        List<Callable<List<List<SimulationResult>>>> tasks = new ArrayList<>();
        ISamplingadapter sampler = null;
        if(m_simOpt == SIM_OPT.java){
            sampler = new JavaSamplingAdapter(_probs);
        }else if(m_simOpt == SIM_OPT.cpp){
            sampler = new CSamplingAdapter(_probs);
        }

        for (int i = 0; i < _noRuns; i++) {
        	System.out.println("Run " + (i+1));
            int _i = i;
            final ISamplingadapter _samplingadapter = sampler;
            Callable<List<List<SimulationResult>>> c = () -> {
                _t.startSim();
                List<List<SimulationResult>> result = new LinkedList<>();
                simulationResults.add(_i, _samplingadapter.run(_noSamplesPerRun, _sigma, _pathLength, _ciLvl, _probs, m_stub, _simThreads));
                
               // trainScheduler(_probs, , _noRuns, _simThreads, _noSamplesPerRun, _pathLength, _ciLvl, _t, _v)
                
                return result;
            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);

        Integer[] batchSamSize = new Integer[_noSamplesPerRun.size()];
        _noSamplesPerRun.toArray(batchSamSize);
        try {
            List<Future<List<List<SimulationResult>>>> results = exec.invokeAll(tasks);
            for (Future<List<List<SimulationResult>>> fr : results) {
                    //simulationResults.add(fr.get());
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return simulationResults;
    }

        /**
     * \executes a parallel simulation
     *
     * This method is responsible for generating the simulation result. From the {@link ModelTranslatorStub} new
     * instances of the {@code ISampler} object from the {@code ModelTranslatorStub} are generated and the simulation
     * executed. For the simulation, {@code _simThreads} threads are generated for the simulation in parallel.
     *
     * @param _noSamplesPerRun
     * @param _lPath
     * @param _ciLvl
     * @param _sampled
     * @param _modelContructor
     * @param _simThreads
     * @return
     */
    private synchronized List<List<SimulationResult>> simulatePar(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl,
                                                                 List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                                                 int _simThreads) {

        List<List<SamplingEvaluator>> samplingEval = new LinkedList<>();
        int diffBatchSizes = _noSamplesPerRun.size();
        List<List<SimulationResult>> simResults = new LinkedList<>();

        // init all the lists of lists
        for (int i=0; i < diffBatchSizes; i++){
            samplingEval.add(new LinkedList<SamplingEvaluator>());
            samplingEval.get(i).add(new SamplingEvaluator(_sampled));
            simResults.add(new LinkedList<>());
        }

        List<Callable<SamplingResult>> tasks = new ArrayList<Callable<SamplingResult>>();
//        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
//        _sampled.toArray(tmp);
        int sampleNum = _noSamplesPerRun.get(diffBatchSizes-1);
        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        _sampled.toArray(tmp);
        for (int i = 0; i < sampleNum; i++) {
            Callable<SamplingResult> c = () -> {
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                SamplingResult ret = path.run(_lPath);
                return ret;
            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);
        int sno = 1;
        int[] ptrSEval = new int[samplingEval.size()]; // zeros as init entries a guaranteed by Java spec
        Integer[] batchSamSize = new Integer[_noSamplesPerRun.size()];
        _noSamplesPerRun.toArray(batchSamSize);
        try {
            List<Future<SamplingResult>> results = exec.invokeAll(tasks);
            for (Future<SamplingResult> fr : results) {
                try {
                    //check if the number of elements for the smallest batch is reached. Therefore, it is important that
                    //that the smallest batch size is a factor of the others
                    if(sno % batchSamSize[0] == 0){
                        samplingEval.get(0).add(new SamplingEvaluator(_sampled));
                        simResults.get(0).add(samplingEval.get(0).get(ptrSEval[0]).getSimResult(_ciLvl));
                        ptrSEval[0]++;
                        for (int i = 1; i < diffBatchSizes-1; i++){
                            if(sno % batchSamSize[i] == 0){
                                simResults.get(i).add(samplingEval.get(i).get(ptrSEval[i]).getSimResult(_ciLvl));
                                samplingEval.get(i).add(new SamplingEvaluator(_sampled));
                                ptrSEval[i]++;
                            }
                        }
                    }
                    for(int i=0; i < diffBatchSizes; i++){
                        samplingEval.get(i).get(ptrSEval[i]).addResult(fr.get());
                    }
                    sno++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            }
            simResults.get(diffBatchSizes-1).add(samplingEval.get(diffBatchSizes-1).get(ptrSEval[diffBatchSizes-1]).getSimResult(_ciLvl));
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return simResults;
    }

}
