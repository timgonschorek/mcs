package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.assertNotNull;

import java.io.File;
import java.io.IOException;

import org.junit.Before;
import org.junit.BeforeClass;

import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;

public class testConnectorWhiteboard extends HazardPathCalculatorTest{
	
	static String filePath = "src/testfiles/whiteboard_original.saml";
	
	@BeforeClass
	public static void setFilePath(){
		file = new File(filePath);
	}
	
	@Before
	public void setUp(){
		
		HazardPathCalculator calculator;
		try {
			calculator = new HazardPathCalculator(parseHelper.parseURI(file.toURI().toString()), 100, 2);
			counterExample = calculator.getHazardPath();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SamlFabricationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		connector = new OptimizerConnector(counterExample, counterExample.get(0).getSamlSystem());
		result = connector.startOptimizer();
		pEx = connector.getExtractor();
		
		samlSystem = counterExample.get(0).getSamlSystem();
		assertNotNull(counterExample);
	}
}
