package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.montecarlosimulator.scheduler.NondeterministicAction;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.saml.NondeterministicAssignment;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.FileNotFoundException;
import java.util.List;

public interface ISamplePathGenerator{
//    List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem,SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath);

	List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed,
			ProbabilisticAssignment[] probID, NondeterministicAssignment[] ndetID, NondeterministicAction nactID[], StringBuilder debug,
			boolean b);

}