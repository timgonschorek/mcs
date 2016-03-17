package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.assertNotNull;

import java.io.File;
import java.io.IOException;
import java.util.List;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;

public class StartForTesting {

	public static void main(String[] args) throws SamlFabricationException {
		
		final String elbtunnel = MCConfigPathHelper.getElbtunnelPath("config.xml");
		final String ffb = MCConfigPathHelper.getFFBPath("config.xml");
		// TODO Auto-generated method stub
//		String filePath = elbtunnel;
		String filePath = ffb;
//		String filePath = "src/testfiles/whiteboard_original.saml";

		File file = new File(filePath);
		IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
		List<NuSMVCounterExample> counterExample;
		
		// set everything for the WhiteboardExample
		SamlSystem samlSystem = null;
		try {
			samlSystem = parseHelper.parseURI(file.toURI().toString());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, 20, 2);
		
		System.out.println("CounterExample: \n");
		
		counterExample = calculator.getHazardPath();
		assertNotNull(counterExample);
		

		
		SamlSystem system = counterExample.get(0).getSamlSystem();
		
		OptimizerConnector connector = new OptimizerConnector(counterExample, system);
		ProbabilityExtractor pEx = connector.getExtractor();
		
		OptimizationResult result = connector.startOptimizer();
		
		double[] p = pEx.p();
		Double[] ps = result.getOptimizedProbabilities();
		
		for(int i = 0; i < p.length; ++i){
			System.out.println(p[i] + " -- " + ps[i]);
		}
		
		System.exit(0);
	}

}
