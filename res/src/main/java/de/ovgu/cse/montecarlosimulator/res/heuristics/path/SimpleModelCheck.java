package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import java.util.List;

@Deprecated
public class SimpleModelCheck implements ISamplePathGenerator{
	public enum ToolOption{
		NUXMV,
		PRISM,
		VECS
	}

    public SimpleModelCheck(){
        throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
    }


    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
        throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
    }

	@Override
	public String getSamplePathsAsJson() {
		throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
	}

	private NuSMVCounterExample sampleSinglePath(SamlSystem activeSamlSystem, SamlSystem transformed, StringBuilder debug) {
        throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
    }

    private NuSMVCounterExample parsePrismOutputToNuSMV(SamlSystem activeSamlSystem, String result) throws Exception {
        throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
    }

    public static StringBuffer getPrismCode(SamlSystem system) {
        throw new UnsupportedOperationException("SimpleModelCheck is deprecated and not supported.");
    }
}
