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
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;
import de.ovgu.cse.vecs.saml.helper.SamlLogger;

public class WhiteBoardTests {
    List<SimulationResult> result;

    @BeforeClass
    public static void startUp() throws IOException {
        FileWriter writer = new FileWriter("testmodel.txt");
        writer.write("");
        writer.close();
        writer = new FileWriter("testmodel_m.txt");
        writer.write("");
        writer.close();
    }

    private List<SimulationResult> getResult(String model, int runs, int pathLength) throws NoSuchMethodException,
            SecurityException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, IOException,
            InterruptedException, ExecutionException, SamlException, SimulatorHistoryToShortException,
            NoDecisionStrategyException, IncompleteDecisionException, HazardNotReachableException {
        MontecarloSimulation mcs = new MontecarloSimulation.Builder("src/testfiles/" + model).setSimulationLength(runs)
                .setPathLength(pathLength)
                .build();
        SamlLogger.SIMULATOR.info("Finished run for " + model + " run " + runs + " pathLength " + pathLength);
        return mcs.run();
    }

    private void logResults(SimulationResult result, String output, long time, int pathLength) throws IOException {
        FileWriter writer = new FileWriter(output, true);
        writer.write(System.lineSeparator() + "===========================================" + System.lineSeparator()
                + "finished in: " + time + System.lineSeparator() + "path Length: " + pathLength
                + System.lineSeparator() + result.toString() + "===========================================");
        writer.close();
    }

    @Test
    @Ignore
    public void runUnadjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException,
            IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException,
            SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException,
            HazardNotReachableException {
        int[] runs = { 10, 100, 1000 };
        for (int i = 0; i < runs.length; i++) {
            long millis = System.currentTimeMillis();
            result = getResult("whiteboard.saml", runs[i], 10);
            long time = System.currentTimeMillis() - millis;
            logResults(result.get(0), "mcResultUnadjusted.txt", time, 1);
        }
    }

    @Test
    public void runPathLengthVariable() throws NoSuchMethodException, SecurityException, IllegalAccessException,
            IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException,
            SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException,
            HazardNotReachableException {
        int[] runs = { 10, 100, 1000, 2500, 5000, 7500, 10_000 };
        int[] pathLengths = { 20, 25, 50, 75, 100 };
        for (int i = 0; i < runs.length; i++) {
            for (int j = 0; j < pathLengths.length; j++) {
                long millis = System.currentTimeMillis();
                result = getResult("testmodel.saml", runs[i], pathLengths[j]);
                long time = System.currentTimeMillis() - millis;
                logResults(result.get(0), "testmodel_m.txt", time, pathLengths[j]);
            }
        }
    }

    @Test
    public void runAdjusted() throws NoSuchMethodException, SecurityException, IllegalAccessException,
            IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException,
            SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException,
            HazardNotReachableException {
        int[] runs = { 10, 100 };
        for (int i = 0; i < runs.length; i++) {
            long millis = System.currentTimeMillis();
            result = getResult("testmodel.saml", runs[i], 50);
            long time = System.currentTimeMillis() - millis;
            logResults(result.get(0), "testmodel.txt", time, 50);
        }
    }
}
