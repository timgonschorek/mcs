package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated;

import de.ovgu.cse.montecarlosimulator.res.optimizer.CrossEntropyNew;
import de.ovgu.cse.montecarlosimulator.res.optimizer.ZeroVarianceApproach;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingEvaluator;
import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISamplingadapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.*;

public class JavaSamplingAdapter implements ISamplingadapter {
    public JavaSamplingAdapter(List<BigDecimal> _p){

    }
    public List<List<SimulationResult>> run(final List<Integer> _noSamplesPerRun, final int _lPath, CILevel _ciLvl,
                                List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                int _simThreads) {
//
//        BigDecimal[] tmp2 = ZeroVarianceApproach.addProbability();
//        tmp2 = CrossEntropyNew.normalise(tmp2);
//        _sampled.clear();
//        _sampled.addAll(List.of(tmp2));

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
        int sampleNum = _noSamplesPerRun.get(diffBatchSizes-1);
        BigDecimal[] tmp = new BigDecimal[_sampled.size()];
        _sampled.toArray(tmp);
        for (int i = 0; i < sampleNum; i++) {
            Callable<SamplingResult> c = () -> {
                ISampler path = _modelContructor.getPathSamplerClass(_sampled);
                EightStateModel eightStateModel = new EightStateModel(ZeroVarianceApproach.addProbability());

                SamplingResult ret = eightStateModel.run(_lPath);
               // SamplingResult ret = path.run(_lPath);
                // path.getPath();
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
