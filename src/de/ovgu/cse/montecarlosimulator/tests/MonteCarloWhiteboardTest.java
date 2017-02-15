package de.ovgu.cse.montecarlosimulator.tests;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.IncompleteDecisionException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.NoDecisionStrategyException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.SimulatorHistoryToShortException;

public class MonteCarloWhiteboardTest {
    String                 filePath = "testfiles/dirk-test.saml";
    List<SimulationResult> result;

    @Before
    public void startUp() throws NoSuchMethodException, SecurityException, IllegalAccessException,
            IllegalArgumentException, InvocationTargetException, IOException, InterruptedException, ExecutionException,
            SamlException, SimulatorHistoryToShortException, NoDecisionStrategyException, IncompleteDecisionException,
            HazardNotReachableException {
        MontecarloSimulation mcs = new MontecarloSimulation.Builder("src/testfiles/whiteboard_original.saml")
                .setSimulationLength(1000)
                .setPathLength(20)
                .setMaxHazardPathAmount(3)
                .build();
        result = mcs.run();
        System.out.println(result);

    }

    @Test
    public void testResultsSize() {
        assertThat(result.size(), is(1));
    }

    // TODO Change Expectation Value To Range After Implementation
    @Test
    @Ignore
    public void testExpectationValue() {
        // assertThat(result.get(0).getExpectationValue(), is(1.0));
    }

    // TODO add significant test for confidence int val after simulation
    @Ignore
    public void testConfidenceIntValue() {

    }
}
