package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.*;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import org.eclipse.emf.common.util.EList;
import org.eclipse.xtext.EcoreUtil2;
import org.junit.Before;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.optimizer.*;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.saml.Update;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;

public class HazardPathCalculatorTest {
//	static String filePath = "src/testfiles/whiteboard_original.saml";
	static String filePath = "C:/Users/Matthias/Desktop/VECS/workspace/saml_elbtunnel/elbtunnel.saml";

	protected SamlSystem samlSystem;
	protected static File file = new File(filePath);
	protected StateMachine ast;
	protected InterpretedSimulator simulator;
	private static IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
	NuSMVCounterExample counterExample;
	
	@Before
	public void startUp() throws Exception {
		SamlSystem samlSystem = parseHelper.parseURI(file.toURI().toString());
		samlSystem.getAst().getContent().getComponent().get(0);
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, 10);
		counterExample = calculator.getHazardPath();
		assertNotNull(counterExample);
	}
	
	@Test
	public void testWhiteBoardOptimizerConnector() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer();
		assertEquals(result.getProbabilities().length, result.getProbassigns().size());
	}
	
	/**
	 * checks if there are different values in ps (in comparation with p)
	 * @throws Exception
	 */
	@Test
	public void testPs() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		OptimizationResult result = connector.startOptimizer();
		double p[] = connector.getP();
		double ps[] = result.getProbabilities();
		boolean flag = false;
		for(int i = 0; i < p.length; ++i){
			if(p[i] != ps[i])
				flag = true;
		}
		assertTrue(flag);
	}
	
	/**
	 * checks if there are probabilities which are zero
	 * @throws Exception
	 */
	@Test
	public void testPcontainsZero() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		double p[] = connector.getP();
		for(int i = 0; i < p.length; ++i){
			assertTrue(p[i] > 0.0);
		}
	}
	
	/**
	 * checks if every probabilisticAssignment has a index to a corresponding probability
	 * @throws Exception
	 */
	@Test
	public void testProbAssignToIndex() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		HashMap<ProbabilisticAssignment, Integer> probAssignToInex = connector.getProbAssignToIndex();
		double p[] = connector.getP();
		Set<ProbabilisticAssignment> pa = probAssignToInex.keySet();		
		for(ProbabilisticAssignment probAssign : pa){
			assertTrue(p[probAssignToInex.get(probAssign)] > 0.0);
		}
	}
	
	/**
	 * checks if only probabilities of 1.0 have a value of zero in pl (are not allowed to be changed)
	 * and checks if the probability is smaller then 1.0 there is a value of 1 in pl (the probabilities are allowed to change
	 * (maybe the second test has to be deleted, if there are probabilities which should not be allowed to be changed 
	 * and are not 1.0)
	 * @throws Exception
	 */
	@Test
	public void testPl() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		int[] pl = connector.getPl();
		double[] p = connector.getP();
		
		for(int i = 0; i < p.length; ++i){
			assertFalse(p[i] == 1.0 && pl[i] == 1);
			assertFalse(p[i] < 1.0 && pl[i] == 0);
		}
	}
	
	/**
	 * checks if transitionCount delivers a value less equal the number of ProbabilisticAssignments in the model
	 * @throws Exception
	 */
	@Test
	public void testTransitionCount() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		List<Component> compList = connector.getComponentList();
		int count = 0;
		for(Component comp : compList){
			EList<Update> updates = comp.getContent().getUpdate();
			for(Update update : updates)
				count += EcoreUtil2.getAllContentsOfType(update, ProbabilisticAssignment.class).size();
		}
		int transitionCount = connector.getTransitionCount();
		assertTrue(count >= transitionCount);
	}
	
	/**
	 * checks if the probabilities of one distribution sum up to nearly 1
	 * @throws Exception
	 */
	@Test
	public void testPhasPv() throws Exception {
		OptimizerConnector connector = new OptimizerConnector(counterExample);
		double p[] = connector.getP();
		int pv[] = connector.getPv();
		double check = 0;
		int temp = pv[0];
		for(int i = 0; i < p.length; ++i){
			
			if(pv[i] != temp){
				assertTrue(check > 0.9999999);
				check = 0;
				temp = pv[i];
			}
			check += p[i];
			temp = pv[i];

		}
	}
	
}
