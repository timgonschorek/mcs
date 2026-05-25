package de.ovgu.cse.montecarlosimulator.res.sampling;

import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISampler;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ISamplingadapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.ModelTranslatorStub;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.CSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.JavaSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.PrecomputedCSamplingAdapter;
import de.ovgu.cse.montecarlosimulator.res.sampling.precomputed.PrecomputedSamplingPolicy;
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

/**
 * Drives sample-path simulation: builds the native/Java sampler once from a SAML/source file via
 * {@link ModelTranslatorStub} and then dispatches {@code _noRuns} simulation runs over an
 * executor pool with {@code _simThreads} workers.
 *
 * <p><b>Concurrency:</b> {@link #run} fans out across {@code _simThreads} workers and each worker
 * gets its own {@link ISamplingadapter} instance (constructed inside the {@code Callable}) so that
 * adapter-level state (probability string buffers etc.) cannot be raced.</p>
 *
 * <p><b>Native side reentrancy:</b> the generated JNI-loaded simulation library — built by
 * VECS4's {@code McsSamlTranslatorCTc} — declares every per-simulation global as
 * {@code MCS_THREAD_LOCAL}, so multiple Java worker threads can enter {@code computeSamplePaths}
 * concurrently and each thread sees independent state (path buffer, MPFR scalars, dSFMT cursor,
 * scheduler tree, transition counters, CDF cache). This requires the VECS4 jar to be built from
 * the parallel-ready translator; older jars produce non-reentrant code and concurrent calls will
 * corrupt globals.</p>
 */
public class MCSimulator {
    public enum SIM_OPT{
        java,
        cpp,
        precomputedCpp
    }

    private ModelTranslatorStub m_stub;
    private SIM_OPT m_simOpt;
    private PrecomputedSamplingPolicy m_precomputedPolicy;

    public MCSimulator(String _simFilePath,  SIM_OPT _simOpt, boolean _samlInput, boolean debug) throws IOException, SamlException {
        this(_simFilePath, _simOpt, _samlInput, debug, null);
    }

    public MCSimulator(String _simFilePath, SIM_OPT _simOpt, boolean _samlInput, boolean debug,
                       PrecomputedSamplingPolicy precomputedPolicy) throws IOException, SamlException {
        if (_simOpt == SIM_OPT.precomputedCpp && precomputedPolicy == null) {
            throw new IllegalArgumentException("precomputedCpp requires a precomputed sampling policy");
        }
        String filePath = "";
        String sourceFile = "";
        if(_samlInput){
            filePath = _simFilePath;
        }else
        {
            sourceFile = _simFilePath;
        }
        m_stub =  new ModelTranslatorStub(filePath, modifierFor(_simOpt), sourceFile, debug);

        m_simOpt = _simOpt;
        m_precomputedPolicy = precomputedPolicy;
    }

    private static Modifier.Names modifierFor(SIM_OPT simOpt) {
        if (simOpt == SIM_OPT.java) {
            return Modifier.Names.MCSJAVATC;
        }
        if (simOpt == SIM_OPT.cpp) {
            return Modifier.Names.MCSCTC;
        }
        return Modifier.Names.valueOf(ModelTranslatorStub.PRECOMPUTED_C_MODIFIER_NAME);
    }

    public boolean trainScheduler(List<BigDecimal> _probs, SeedScheduler _schd,  int _noRuns, int _simThreads, List<Integer> _noSamplesPerRun, int _pathLength, CILevel _ciLvl, Timer _t, boolean _v){
        if (m_simOpt == SIM_OPT.precomputedCpp) {
            throw new UnsupportedOperationException("precomputedCpp does not support scheduler training yet.");
        }
        // Sequential training loop: each run sees the previous run's updated scheduler. Don't
        // share the adapter across iterations — keep adapter-level scratch buffers isolated and
        // give the native side a clean entry per iteration.
        for (int i = 0; i < _noRuns; i++) {
            ISamplingadapter sampler = newSampler(_probs);
            String retString = ((CSamplingAdapter) sampler).getTrainingPaths(_noSamplesPerRun, _pathLength, _probs, m_stub, _schd.toString(), _simThreads);
            _schd = _schd.updateScheduler(retString, true);
        }
        return true;
    }

    public List<List<List<SimulationResult>>> run(List<BigDecimal> _probs, IOracle _sigma, int _noRuns, int _simThreads, List<Integer> _noSamplesPerRun, int _pathLength, CILevel _ciLvl, Timer _t, boolean _v){
        ArrayList<List<List<SimulationResult>>> simulationResults = new ArrayList<>();

        List<Callable<List<List<SimulationResult>>>> tasks = new ArrayList<>();

        for (int i = 0; i < _noRuns; i++) {
            Callable<List<List<SimulationResult>>> c = () -> {
                // Construct a fresh sampler per task so adapter-level state isn't shared between
                // workers. With a thread-local-aware native lib this is purely defensive; with an
                // older lib it at least keeps the Java-side scratch buffers isolated.
                ISamplingadapter localSampler = newSampler(_probs);
                _t.startSim();
                try {
                    return localSampler.run(_noSamplesPerRun, _sigma, _pathLength, _ciLvl, _probs, m_stub, _simThreads);
                } finally {
                    _t.endSim();
                }
            };
            tasks.add(c);
        }

        ExecutorService exec = Executors.newFixedThreadPool(_simThreads);
        try {
            List<Future<List<List<SimulationResult>>>> results = exec.invokeAll(tasks);
            int i = 0;
            for (Future<List<List<SimulationResult>>> fr : results) {
                simulationResults.add(i++, fr.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } finally {
            exec.shutdown();
        }

        return simulationResults;
    }

    private ISamplingadapter newSampler(List<BigDecimal> probs) {
        if (m_simOpt == SIM_OPT.java) {
            return new JavaSamplingAdapter(probs);
        }
        if (m_simOpt == SIM_OPT.precomputedCpp) {
            return new PrecomputedCSamplingAdapter(probs, m_precomputedPolicy);
        }
        return new CSamplingAdapter(probs);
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
