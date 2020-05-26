package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import java.util.HashMap;

import de.ovgu.cse.montecarlosimulator.res.sampling.SamplingResult;

public interface ISampler {
    SamplingResult run(int _pathLength);
    public int[][] getPath();
    public HashMap<String, Integer> getStates();
}
