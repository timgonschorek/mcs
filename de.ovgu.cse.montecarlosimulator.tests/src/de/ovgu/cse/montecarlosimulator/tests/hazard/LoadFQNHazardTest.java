package de.ovgu.cse.montecarlosimulator.tests.hazard;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.hamcrest.core.IsNot.not;

import java.math.BigDecimal;
import java.util.List;

import org.junit.Ignore;
import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.MontecarloSimulation;
import de.ovgu.cse.montecarlosimulator.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.simulator.Sampler;
import de.ovgu.cse.montecarlosimulator.simulator.SimulationResult;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.SimulatorUtils;

@Ignore
public class LoadFQNHazardTest {
    String samlFile;
    String hazardFile;

    public LoadFQNHazardTest(String samlFile, String hazardFile) {
        this.samlFile = samlFile;
        this.hazardFile = hazardFile;
    }

    @Test
    public void testGeneratingExplicit() throws Exception {
        SamlSystem samlSystem = SamlFileImportHelper.getSamlSystemFromFile(samlFile);
        samlSystem = SimulatorUtils.prepareSamlSystem(samlSystem);
        List<List<String>> hazards = SamlFileImportHelper.collectHazards(hazardFile, ";");
        OptimizerConnector connector = OptimizerConnector.create(samlSystem)
                .withUnparsedPT(hazards);
        OptimizationResult oresult = connector.startOptimizer();
        MontecarloSimulation.reviseAST(oresult);
        Sampler s = new Sampler(samlSystem, 1000, 100, samlSystem.getAst()
                .getSpec(), new BigDecimal("0.99"), false);

        List<SimulationResult> result = s.getResults(hazards.size());
        System.out.println(result.get(0));
        assertThat(hazards.size(), is(1));
        assertThat(result.get(0)
                .getExpectationValue(), not(is(0)));
    }
}
