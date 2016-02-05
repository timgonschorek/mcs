package de.ovgu.cse.montecarlosimulator.tests;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.simulator.decision.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.simulator.decision.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.simulator.history.SimulatorHistoryToShortException;

public class WhiteBoardTests {
    List<SimulationResult> result;
    
    @BeforeClass
    public static void startUp() throws IOException {
    	FileWriter writer = new FileWriter("mcResultUnadjusted.txt");
		writer.write("");
		writer.close();
		writer = new FileWriter("mcResultAdjusted.txt");
		writer.write("");
		writer.close();
    }
    
    private List<SimulationResult> getResult(String model, int runs) throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	MontecarloSimulation mcs = new MontecarloSimulation("src/testfiles/" + model, runs);
		return mcs.run();
    }
    
    private void logResults(SimulationResult result, String output) throws IOException {
    	FileWriter writer = new FileWriter(output, true);
		writer.write(System.lineSeparator() +  "===========================================" + System.lineSeparator() +
    	result.toString() + "===========================================" );
		writer.close();
    }
    
    @Test
    public void runUnadjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	int[] runs = {10, 100, 1000, 5000, 10000, 25000, 50000, 75000, 100000, 200000, 500000, 7500000, 1000000, 2000000};
    	for (int i=0; i<runs.length; i++) {
    		result = getResult("whiteboard.saml", runs[i]);
    		logResults(result.get(0), "mcResultUnadjusted.txt");
    	}
    }
    
    @Test
    public void runAdjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	int[] runs = {10, 100, 1000, 5000, 10000, 25000, 50000, 75000, 100000, 200000, 500000, 7500000, 1000000, 2000000};
    	for (int i=0; i<runs.length; i++) {
    		result = getResult("whiteboard_original.saml", runs[i]);
    		logResults(result.get(0), "mcResultAdjusted.txt");
    	}
    }
    
}
