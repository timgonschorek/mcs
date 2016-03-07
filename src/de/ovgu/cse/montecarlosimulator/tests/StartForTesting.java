package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.assertNotNull;

import java.io.File;
import java.io.IOException;
import java.util.List;

import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.montecarlosimulator.pathSimulation.OptimizerConnector;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.importer.exc.SamlFabricationException;

public class StartForTesting {

	public static void main(String[] args) throws SamlFabricationException {
		// TODO Auto-generated method stub
		//String filePath = "C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/workspace/saml_elbtunnel/elbtunnel.saml";
		String filePath = "C:/Users/Matthias/Desktop/vecs-installer-win64/VECS/workspace/vecs-backend/de.ovgu.cse.vecs.saml.tests/models/mcs/whiteboard.saml";

		File file = new File(filePath);
		IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();
		List<NuSMVCounterExample> counterExample;
		OptimizerConnector connector;
		OptimizationResult result;
		
		// set everything for the WhiteboardExample
		SamlSystem samlSystem = null;
		try {
			samlSystem = parseHelper.parseURI(file.toURI().toString());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem, 10);
		counterExample = calculator.getHazardPath();
		assertNotNull(counterExample);
		connector = new OptimizerConnector(counterExample);
		result = connector.startOptimizer(1);
		
		double[] ps = result.getProbabilities();
		double[] p = connector.getP();
		for(int i=0;i < ps.length;i++) 
		{
			System.out.print(ps[i] + " -- " + p[i] + "\n");
		}


	}

}
