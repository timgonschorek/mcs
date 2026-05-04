package de.ovgu.cse.montecarlosimulator.res.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.validation.SamlValidationException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import java.util.List;

@Deprecated
public class SatDccaGenerator implements ISamplePathGenerator {
    public enum ToolOption{
        NUXMV,
        ABC,
        IIMC
    }

    public SatDccaGenerator(){
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    public SatDccaGenerator(ToolOption option, String toolPath){
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    @Override
    public List<int[]> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    @Override
    public String getSamplePathsAsJson() {
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    public List<Integer> generateProbRelatedPaths(NuSMVCounterExample ce, SamlSystem activeSamlSystem, ProbabilisticAssignment[] probID){
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    private SamlSystem setUpHazardSpec(SamlSystem _originalSystem) throws SamlValidationException {
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }

    public boolean printCE(){
        throw new UnsupportedOperationException("SatDccaGenerator is deprecated and not supported.");
    }
}
