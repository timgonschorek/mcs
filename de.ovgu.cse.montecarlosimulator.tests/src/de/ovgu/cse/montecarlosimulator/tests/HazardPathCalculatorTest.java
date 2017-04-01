package de.ovgu.cse.montecarlosimulator.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import de.ovgu.cse.montecarlosimulator.OptimizerConnector;
import de.ovgu.cse.montecarlosimulator.optimizer.OptimizationResult;
import de.ovgu.cse.montecarlosimulator.util.MCConfigPathHelper;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.montecarlosimulator.util.SamlFileImportHelper;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.exceptions.SamlException;
import de.ovgu.cse.vecs.saml.exceptions.simulator.HazardNotReachableException;
import de.ovgu.cse.vecs.saml.external.modelchecking.smv.nusmv.structure.NuSMVCounterExample;
import de.ovgu.cse.vecs.saml.hazardpath.HazardPathCalculator;
import de.ovgu.cse.vecs.saml.helper.ConfigPathHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;
import de.ovgu.cse.vecs.saml.saml.StateMachine;
import de.ovgu.cse.vecs.saml.simulator.InterpretedSimulator;

@RunWith(Parameterized.class)
public class HazardPathCalculatorTest {

    protected static SamlSystem samlSystem;
    protected static File file;
    protected StateMachine ast;
    protected InterpretedSimulator simulator;
    protected static IParseHelper parseHelper;
    static List<NuSMVCounterExample> counterExample;
    protected static OptimizationResult result;
    protected static OptimizerConnector connector;
    protected static ProbabilityExtractor pEx;

    public HazardPathCalculatorTest(String filePath, int pathLength, int maxHazardAmoutn)
            throws IOException, SamlException, HazardNotReachableException {
        parseHelper = SamlParseHelper.getStandaloneInstance();
        HazardPathCalculator calculator;
        samlSystem = SamlFileImportHelper.getSamlSystemFromFile(filePath);

        calculator = HazardPathCalculator.create(samlSystem, ConfigPathHelper.getNuxmvPath("../de.ovgu.cse.montecarlosimulator/config.xml"))
                .withMaximumHazards(maxHazardAmoutn)
                .withPathLength(pathLength);
        counterExample = calculator.getHazardPaths();

        connector = OptimizerConnector.create(samlSystem)
                .withCounterexamples(counterExample);
        result = connector.startOptimizer();
        pEx = connector.getExtractor();

        assertNotNull(counterExample);
    }

    private void testWhiteBoardOptimizerConnector() throws Exception {
        assertEquals(result.getOptimizedProbabilities().length, result.getProbassigns()
                .size());
    }

    @Parameters(name = "{index}: {0}")
    public static Iterable<Object[]> data() {
        // { "ETCS" }
        return Arrays.asList(new Object[][] { { MCConfigPathHelper.getElbtunnelPath("../de.ovgu.cse.montecarlosimulator/config.xml"), 100, 3 },
                { "testresources/whiteboard_original.saml", 25, 5 }, { "testresources/whiteboard.saml", 25, 5 },
                { "testresources/testmodel.saml", 25, 5 }, { MCConfigPathHelper.getAirbagSimple("../de.ovgu.cse.montecarlosimulator/config.xml"), 75, 4 },
                { MCConfigPathHelper.getAirbagPath("../de.ovgu.cse.montecarlosimulator/config.xml"), 75, 4 } });
    }

    @Test
    public void testModel() throws Exception {
        testWhiteBoardOptimizerConnector();
        testPs();
        testPcontainsZero();
        testProbAssignToIndex();
        testPl();
        testPhasPv();
    }

    /**
     * checks if there are different values in ps (in comparison with p)
     * 
     * @throws Exception
     */
    private void testPs() {
        BigDecimal p[] = pEx.p();
        BigDecimal[] ps = result.getOptimizedProbabilities();
        boolean flag = false;
        for (int i = 0; i < p.length; ++i) {
            if (p[i] != ps[i])
                flag = true;
        }
        assertTrue(flag);
    }

    /**
     * checks if there are probabilities which are zero
     * 
     * @throws Exception
     */
    private void testPcontainsZero() throws Exception {

        BigDecimal p[] = pEx.p();
        for (int i = 0; i < p.length; ++i) {
            assertTrue(p[i].compareTo(BigDecimal.ZERO) > 0);
        }
    }

    /**
     * checks if every probabilisticAssignment has a index to a corresponding
     * probability
     * 
     * @throws Exception
     */
    private void testProbAssignToIndex() throws Exception {

        HashMap<ProbabilisticAssignment, Integer> probAssignToInex = pEx.getProbAssignToIndex();
        BigDecimal p[] = pEx.p();
        Set<ProbabilisticAssignment> pa = probAssignToInex.keySet();
        for (ProbabilisticAssignment probAssign : pa) {
            assertTrue(p[probAssignToInex.get(probAssign)].compareTo(BigDecimal.ZERO) > 0);
        }
    }

    /**
     * checks if only probabilities of 1.0 have a value of zero in pl (are not
     * allowed to be changed) and checks if the probability is smaller then 1.0
     * there is a value of 1 in pl (the probabilities are allowed to change
     * (maybe the second test has to be deleted, if there are probabilities
     * which should not be allowed to be changed and are not 1.0)
     * 
     * @throws Exception
     */
    private void testPl() throws Exception {

        int[] pl = pEx.pl();
        BigDecimal[] p = pEx.p();

        for (int i = 0; i < p.length; ++i) {
            assertFalse(p[i].compareTo(BigDecimal.ONE) == 0 && pl[i] == 1);
            assertFalse(p[i].compareTo(BigDecimal.ONE) < 0 && pl[i] == 0);
        }
    }

    /**
     * checks if transitionCount delivers a value less equal the number of
     * ProbabilisticAssignments in the model
     * 
     * @throws Exception
     */
    // @Test
    // public void testTransitionCount() throws Exception {
    //
    // Set<Component> compList = connector.getChoice().keySet();
    // int count = 0;
    // for(Component comp : compList){
    // EList<Update> updates = comp.getContent().getUpdate();
    // for(Update update : updates)
    // count += EcoreUtil2.getAllContentsOfType(update,
    // ProbabilisticAssignment.class).size();
    // }
    // int transitionCount = pEx.getTransitionCount();
    // assertTrue(count >= transitionCount);
    // }

    /**
     * checks if the probabilities of one distribution sum up to nearly 1
     * 
     * @throws Exception
     */
    private void testPhasPv() throws Exception {

        BigDecimal p[] = pEx.p();
        int pv[] = pEx.pv();
        BigDecimal check = BigDecimal.ZERO;
        int temp = pv[0];
        for (int i = 0; i < p.length; ++i) {

            if (pv[i] != temp) {
                assertTrue(check.compareTo(new BigDecimal("0.9999999")) > 0);
                check = BigDecimal.ZERO;
                temp = pv[i];
            }
            check = check.add(p[i]);
            temp = pv[i];

        }
    }

}
