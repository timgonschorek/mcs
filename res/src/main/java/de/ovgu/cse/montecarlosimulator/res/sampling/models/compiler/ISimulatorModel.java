package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;

public interface ISimulatorModel {
    SamplingResult run(int _pathLength);
}
