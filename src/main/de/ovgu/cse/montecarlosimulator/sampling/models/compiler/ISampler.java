package de.ovgu.cse.montecarlosimulator.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.sampling.SamplingResult;

public interface ISampler {
    SamplingResult run(int _pathLength);
    public int[][] getPath();
}
