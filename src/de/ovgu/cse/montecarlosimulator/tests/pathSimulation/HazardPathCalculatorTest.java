package de.ovgu.cse.montecarlosimulator.tests.pathSimulation;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ExecutionException;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.pathSimulation.HazardPathCalculator;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;

public class HazardPathCalculatorTest {
	static String filePath = "C:/Users/Ben Rabeler/Documents/Uni/vecs-backend/de.ovgu.cse.vecs.saml.tests/models/simulator/backtointeraction.saml";
	protected SamlSystem samlSystem;
	protected static File file = new File(filePath);
	protected StateMachine ast;
	protected InterpretedSimulator simulator;
	private static IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();;		
	
	public static void main(String[] args) throws IOException, InterruptedException, ExecutionException, SamlException {
		SamlSystem samlSystem = parseHelper.parseURI(file.toURI().toString());
		samlSystem.getAst().getContent().getComponent().get(0);
		//SamlSystem samlSystem = parseHelper.parseStringAssumingNoImports("component endcomponent");
		HazardPathCalculator calculator = new HazardPathCalculator(samlSystem);
		NuSMVCounterExample counterExample = calculator.getHazardPath();
		assertNotNull(counterExample);
	}
}
