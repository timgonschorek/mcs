package de.ovgu.cse.montecarlosimulator.tests;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsNot.not;

import java.util.List;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils;

public class LoadFQNHazardTest {

    @Test
    public void testGeneratingExplicit() throws Exception {
        SamlSystem samlSystem = SamlFileImportHelper.getSamlSystemFromFile("src/testfiles/whiteboard.saml");
        samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
        List<List<String>> hazards = SamlFileImportHelper.collectHazards("src/testfiles/whiteboard.hazard", ";");
        OptimizerConnector connector = OptimizerConnector.create(samlSystem)
                .withUnparsedPT(hazards);
        OptimizationResult oresult = connector.startOptimizer();
        MontecarloSimulation.reviseAST(oresult);
        Sampler s = new Sampler(samlSystem, 1000, 100, samlSystem.getAst()
                .getSpec(), 0.99, false);

        List<SimulationResult> result = s.getResults();
        System.out.println(result.get(0));
        assertThat(hazards.size(), is(1));
        assertThat(result.get(0)
                .getExpectationValue(), not(is(0)));
    }
}
