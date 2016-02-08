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
import de.ovgu.cse.vecs.saml.helper.SamlLogger;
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
    	SamlLogger.SIMULATOR.info("Finished run for " + model + " run " + runs);
		return mcs.run();
    }
    
    private void logResults(SimulationResult result, String output, long time) throws IOException {
    	FileWriter writer = new FileWriter(output, true);
		writer.write(System.lineSeparator() +  "===========================================" + System.lineSeparator() 
		+ "finished in: " + time + System.lineSeparator() + 
    	result.toString() + "===========================================" );
		writer.close();
    }
    
    @Test
    public void runUnadjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	int[] runs = {10, 100, 1000, 2500, 5000, 7500, 10000, 25000, 50000, 75000, 100000, 250000, 500000, 750000, 1000000};
    	for (int i=0; i<runs.length; i++) {
    		long millis = System.currentTimeMillis();
    		result = getResult("whiteboard.saml", runs[i]);
    		long time =  System.currentTimeMillis() - millis;
    		logResults(result.get(0), "mcResultUnadjusted.txt", time);
    	}
    }
    
    @Test
    public void runAdjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException {
    	int[] runs = {10, 100, 1000, 2500, 5000, 7500, 10000, 25000, 50000, 75000, 100000, 250000, 500000, 750000, 1000000};
    	for (int i=0; i<runs.length; i++) {
    		long millis = System.currentTimeMillis();
    		result = getResult("whiteboard_original.saml", runs[i]);
    		long time =  System.currentTimeMillis() - millis;
    		logResults(result.get(0), "mcResultAdjusted.txt", time);
    	}
    }
    
}
