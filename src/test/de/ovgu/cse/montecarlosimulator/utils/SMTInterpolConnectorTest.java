package de.ovgu.cse.montecarlosimulator.utils;

import de.ovgu.cse.satdcca.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.modification.SamlTransformationException;
import de.ovgu.cse.vecs.saml.external.jniAdaptor.JniAdaptor;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.ParsedNuSMVOutput;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nuxmv.NuXMVAdaptor;
import de.ovgu.cse.vecs.saml.helper.modification.ModificationStack2;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import org.eclipse.xtext.EcoreUtil2;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

class SMTInterpolConnectorTest {

    @Test
    void retrieveProbAssignments() {

    }
}