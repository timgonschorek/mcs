package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.IOException;
import java.util.List;

public interface ISamplePathGenerator{
    List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) throws IOException;
    String getSamplePathsAsJson();
}