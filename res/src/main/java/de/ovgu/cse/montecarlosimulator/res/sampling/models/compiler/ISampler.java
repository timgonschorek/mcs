package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;

public interface ISampler {
    SamplingResult run(int _pathLength);
    public int[][] getPath();
}
