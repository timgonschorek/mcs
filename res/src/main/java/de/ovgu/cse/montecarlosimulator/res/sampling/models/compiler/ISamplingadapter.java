package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import com.google.gson.Gson;
import de.ovgu.cse.montecarlosimulator.res.sampling.CILevel;
import de.ovgu.cse.montecarlosimulator.res.sampling.SimulationResult;
import de.ovgu.cse.montecarlosimulator.scheduler.IOracle;

import java.math.BigDecimal;
import java.util.List;

public interface ISamplingadapter
{
    List<List<SimulationResult>> run(final List<Integer> _noSamplesPerRun, IOracle _sigma, final int _lPath, CILevel _ciLvl,
                                     List<BigDecimal> _sampled, ModelTranslatorStub _modelContructor,
                                     int _simThreads);
}
