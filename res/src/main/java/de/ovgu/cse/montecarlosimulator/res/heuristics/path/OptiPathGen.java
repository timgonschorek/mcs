package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import de.ovgu.cse.satdcca.SatDccaResult;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.IOException;
import java.util.List;

public class OptiPathGen implements ISamplePathGenerator {
    static {
        System.loadLibrary("bwmclib");
    }

    public OptiPathGen(String pathsfilePath) {
        System.out.println(computeSamplePaths("test"));
    }

    //@Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID,
                                      StringBuilder debug, boolean printPath) throws IOException {
        return null;
    }

    private native String computeSamplePaths(String _json_cutsets);
}
