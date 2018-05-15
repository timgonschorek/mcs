package de.ovgu.cse.montecarlosimulator.heuristics.path;

import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.modification.translation.saml.FailureTranslator;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

import java.io.IOException;
import java.util.List;

public class SimpleModelCheck implements ISamplePathGenerator{

    public SimpleModelCheck(SamlSystem system){

    }


    @Override
    public List<List<Integer>> getSamplePaths(SamlSystem activeSamlSystem, SamlSystem transformed, ProbabilisticAssignment[] probID, StringBuilder debug, boolean printPath) {
        return null;
    }
}