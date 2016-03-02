package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.optimizer.*;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;

public class HazardPathCalculatorTest {
	static String filePath = "src/testfiles/whiteboard_original.saml";

	protected SamlSystem samlSystem;
	protected static File file = new File(filePath);
	protected StateMachine ast;
	protected InterpretedSimulator simulator;
	private static IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
	List<NuSMVCounterExample> counterExample;
	
	public HazardPathCalculatorTest() throws IOException, SamlFabricationException {
		SamlSystem samlSystem = parseHelper.parseURI(file.toURI().toString());
		samlSystem.getAst().getContent().getComponent().get(0);
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, 50);
		counterExample = calculator.getHazardPath();
		assertNotNull(counterExample);
	}
	
	@Test
	public void testWhiteBoardOptimizerConnector() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer(1);
		assertEquals(result.getProbabilities().length, result.getProbassigns().size());
	}
	
	/**
	 * checks if there are different values in ps (in comparation with p)
	 * @throws Exception
	 */
	@Test
	public void testPs() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer(1);
		double p[] = connector.getP();
		double ps[] = result.getProbabilities();
		boolean flag = false;
		for(int i = 0; i < p.length; ++i){
			if(p[i] != ps[i])
				flag = true;
			
		}
		assertTrue(flag);
	}
	
}
