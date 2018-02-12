package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.util.List;

public interface ISamplePathGenerator{
    List<List<Integer>> getSamplePaths(final String fileName, SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID, StringBuilder debug);
}