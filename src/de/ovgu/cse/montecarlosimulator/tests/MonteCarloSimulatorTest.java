package de.ovgu.cse.montecarlosimulator.tests;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ExecutionException;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

public class MonteCarloSimulatorTest {
    String filePath = "testfiles/dirk-test.saml";
    @Test
	public void test() throws IOException, NoSuchMethodException, SecurityException, 
			IllegalAccessException, IllegalArgumentException, InvocationTargetException, 
			InterruptedException, ExecutionException, SamlException, 
			SimulatorHistoryToShortException, NoDecisionStrategyException, 
			IncompleteDecisionException {
		MontecarloSimulation mcs = new MontecarloSimulation("src/testfiles/whiteboard.saml", 10);
		mcs.run();
	}
}
