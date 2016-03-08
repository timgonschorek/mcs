package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.probgenerator.GeneratedProbabilityResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.ProbabilityGenerator;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;

public class ProbabilityGeneratorTest {
	static String filePath = "src/testfiles/whiteboard_original.saml";

	protected SamlSystem samlSystem;
	protected static File file = new File(filePath);
	protected StateMachine ast;
	protected InterpretedSimulator simulator;
	private static IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
	List<NuSMVCounterExample> counterExample;
	ProbabilityExtractor extractor;
	ProbabilityGenerator generator;
	
	public ProbabilityGeneratorTest() throws IOException, SamlFabricationException {
		SamlSystem samlSystem = parseHelper.parseURI(file.toURI().toString());
		samlSystem.getAst().getContent().getComponent().get(0);
		extractor = new ProbabilityExtractor();
		extractor.initPvectors(samlSystem);
		generator = new ProbabilityGenerator.builder().setExtractor(extractor).setWidth(0.0001).build();
	}
	
	@Test
	public void test() throws Exception {
		GeneratedProbabilityResult result = generator.calculateResult();
		//assertThat(result.getProbabilities().size(), is());
	}

}
