package de.ovgu.cse.montecarlosimulator.tests;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;

public class MonteCarloWhiteboardTest {
    List<SimulationResult> result;

    @Before
    public void startUp() throws Exception {
        MontecarloSimulation mcs = new MontecarloSimulation.Builder("testresources/whiteboard.saml")
                .setSimulationLength(1000)
                .setPathLength(20)
                .setMaxHazardPathAmount(3)
                .setConfigPath("../de.ovgu.cse.montecarlosimulator/config.xml")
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
