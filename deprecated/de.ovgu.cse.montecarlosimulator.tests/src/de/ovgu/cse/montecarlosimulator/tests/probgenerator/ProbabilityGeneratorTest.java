package de.ovgu.cse.montecarlosimulator.tests.probgenerator;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.closeTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.math.BigDecimal;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.probgenerator.GeneratedProbabilityResult;
import de.ovgu.cse.montecarlosimulator.probgenerator.ProbGeneratorUtils;
import de.ovgu.cse.montecarlosimulator.probgenerator.ProbabilityGenerator;
import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;

public class ProbabilityGeneratorTest {
    static String filePath = "testresources/whiteboard_original.saml";

    protected SamlSystem samlSystem;
    protected static File file = new File(filePath);
    private static IParseHelper parseHelper = SamlParseHelper.getStandaloneInstance();

    @Test
    public void testBuilder() throws Exception {
        SamlSystem samlSystem = parseHelper.parseURI(file.toURI()
                .toString());
        ProbabilityExtractor extractor = new ProbabilityExtractor();
        extractor.initPvectors(samlSystem);
        ProbabilityGenerator generator = new ProbabilityGenerator.builder().setExtractor(extractor, samlSystem)
                .setWidth(new BigDecimal("0.1"))
                .build();
        GeneratedProbabilityResult res = generator.calculateResult();
        assertThat(res.getProbabilities()
                .size(), is(966_306));
    }

    @Test
    public void testCalculateResultOneRule() throws Exception {
        int[] p_v = { 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, new BigDecimal("0.1"), null);
        GeneratedProbabilityResult result = gen.calculateResult();

        BigDecimal[] probs = result.getProbabilities()
                .get(0);

        assertThat(result.getProbabilities()
                .size(), is(1));
        assertThat(probs[0], comparesEqualTo(new BigDecimal("1")));
    }

    @Test
    public void testCalculateResultTwoRules() throws Exception {
        int[] p_v = { 1, 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, new BigDecimal("0.1"), null);
        GeneratedProbabilityResult result = gen.calculateResult();

        // possible cases: 0.0, 0.0, 1.0 ... 1.0, 0.0, 0.0 (11 Possible)
        assertThat(result.getProbabilities()
                .size(), is(11));

        BigDecimal countP = new BigDecimal("0");
        for(BigDecimal[] probs : result.getProbabilities()) {
        	assertThat(probs[0], comparesEqualTo(countP));
        	assertThat(probs[1], comparesEqualTo(new BigDecimal("1").subtract(countP)));
        	countP = countP.add(new BigDecimal("0.1"));
        }
        
//        Double countP = 0.0;
//        for (BigDecimal[] probs : result.getProbabilities()) {
//            assertThat(probs[0], is(countP));
//            assertThat(probs[1], is(1 - countP));
//            countP += 0.1;
//        }
    }

    @Test
    public void testCalculateResultThreeRules() throws Exception {
        int[] p_v = { 1, 1, 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, new BigDecimal("0.1"), null);
        GeneratedProbabilityResult result = gen.calculateResult();

        // 11 possible, 10 possible ... 1 possible -> 66 cases
        assertThat(result.getProbabilities()
                .size(), is(66));

        BigDecimal[] probs = result.getProbabilities()
                .get(0);
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0")));
        assertThat(probs[1], comparesEqualTo(new BigDecimal("0")));
        assertThat(probs[2], comparesEqualTo(new BigDecimal("1")));

        probs = result.getProbabilities()
                .get(1);
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0")));
        assertThat(probs[1], comparesEqualTo(new BigDecimal("0.1")));
        assertThat(probs[2], comparesEqualTo(new BigDecimal("0.9")));

        probs = result.getProbabilities()
                .get(11);
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0.1")));
        assertThat(probs[1], comparesEqualTo(new BigDecimal("0")));
        assertThat(probs[2], comparesEqualTo(new BigDecimal("0.9")));
    }

    @Test
    public void testCalculateResultThreeRulesTwoProbFunctions() throws Exception {
        int[] p_v = { 1, 1, 2 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, new BigDecimal("0.1"), null);
        GeneratedProbabilityResult result = gen.calculateResult();

        assertThat(result.getProbabilities()
                .size(), is(11));

        BigDecimal countP = new BigDecimal("0");
        for (BigDecimal[] probs : result.getProbabilities()) {
        	assertThat(probs[0], comparesEqualTo(countP));
        	assertThat(probs[1], comparesEqualTo(new BigDecimal("1").subtract(countP)));
        	assertThat(probs[2], comparesEqualTo(new BigDecimal("1")));
        	countP = countP.add(new BigDecimal("0.1"));
        }
        
//        Double countP = 0.0;
//        for (BigDecimal[] probs : result.getProbabilities()) {
//            assertThat(probs[0], is(countP));
//            assertThat(probs[1], is(1 - countP));
//            assertThat(probs[2], is(1.0));
//            countP += 0.1;
//        }
    }

    @Test
    public void testCalculateResultTwoRulesTwoProProbFunction() throws Exception {
        int[] p_v = { 1, 1, 2, 2 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, new BigDecimal("0.1"), null);
        GeneratedProbabilityResult result = gen.calculateResult();

        assertThat(result.getProbabilities()
                .size(), is(121));

        BigDecimal[] probs = result.getProbabilities()
                .get(0);
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0.0")));
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0.0")));
        assertThat(probs[1], comparesEqualTo(new BigDecimal("1.0")));
        assertThat(probs[2], comparesEqualTo(new BigDecimal("0.0")));
        assertThat(probs[3], comparesEqualTo(new BigDecimal("1.0")));

        probs = result.getProbabilities()
                .get(1);
        assertThat(probs[0], comparesEqualTo(new BigDecimal("0.0")));
        assertThat(probs[1], comparesEqualTo(new BigDecimal("1.0")));
        assertThat(probs[2], comparesEqualTo(new BigDecimal("0.1")));
        assertThat(probs[3], comparesEqualTo(new BigDecimal("0.9")));

        probs[1].add(probs[1])
                .multiply(probs[1]);

        probs = result.getProbabilities()
                .get(120);
        assertThat(probs[0], is(closeTo(new BigDecimal(1), new BigDecimal(0.02))));
        assertThat(probs[1], is(closeTo(new BigDecimal(0), new BigDecimal(0.01))));
        assertThat(probs[2], is(closeTo(new BigDecimal(1), new BigDecimal(0.02))));
        assertThat(probs[3], is(closeTo(new BigDecimal(0), new BigDecimal(0.01))));
        //assertTrue(probs[0].doubleValue() > 0.99 && probs[0].doubleValue() < 1.01);
        //assertTrue(probs[1].doubleValue() > 0.0 && probs[1].doubleValue() < 0.01);
        //assertTrue(probs[2].doubleValue() > 0.99 && probs[2].doubleValue() < 1.01);
        //assertTrue(probs[3].doubleValue() > 0.0 && probs[3].doubleValue() < 0.01);
    }

    @Test
    public void testBuildNewArray() throws Exception {
        BigDecimal[] currentArray = new BigDecimal[10];
        currentArray[0] = new BigDecimal("0.1");
        currentArray[1] = BigDecimal.ZERO;

        BigDecimal[] newArray = ProbGeneratorUtils.getNewArray(currentArray, 1, new BigDecimal("0.1"));

        assertThat(newArray.length, is(currentArray.length));
        assertThat(newArray[0], is(currentArray[0]));
        assertThat(newArray[1], not(is(currentArray[1])));
        assertThat(newArray[1], comparesEqualTo(new BigDecimal("0.1")));
        assertThat(newArray, not(is(currentArray)));
    }

}
