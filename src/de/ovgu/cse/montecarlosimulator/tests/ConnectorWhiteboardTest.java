package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.assertNotNull;

import java.io.File;
import java.io.IOException;

import org.junit.BeforeClass;

import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;

public class ConnectorWhiteboardTest extends HazardPathCalculatorTest{
	
	static String filePath = "src/testfiles/whiteboard_original.saml";
	
	@BeforeClass
	public static void setUp(){
		file = new File(filePath);
		
		HazardPathCalculator calculator;
		try {
			calculator = new HazardPathCalculator(parseHelper.parseURI(file.toURI().toString()), 20, 11);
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
