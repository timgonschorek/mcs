package de.ovgu.cse.montecarlosimulator.probgenerator;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Test;

import de.ovgu.cse.montecarlosimulator.util.ProbabilityExtractor;
import de.ovgu.cse.vecs.saml.SamlSystem;
import de.ovgu.cse.vecs.saml.helper.parsing.IParseHelper;
import de.ovgu.cse.vecs.saml.helper.parsing.SamlParseHelper;

public class ProbabilityGeneratorTest {
    static String filePath = "src/testfiles/whiteboard_original.saml";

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
                .setWidth(0.1)
                .build();
        GeneratedProbabilityResult res = generator.calculateResult();
        assertThat(res.getProbabilities()
                .size(), is(966_306));
    }

    @Test
    public void testCalculateResultOneRule() throws Exception {
        int[] p_v = { 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();

        Double[] probs = result.getProbabilities()
                .get(0);

        assertThat(result.getProbabilities()
                .size(), is(1));
        assertThat(probs[0], is(1.0));
    }

    @Test
    public void testCalculateResultTwoRules() throws Exception {
        int[] p_v = { 1, 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();

        // possible cases: 0.0, 0.0, 1.0 ... 1.0, 0.0, 0.0 (11 Possible)
        assertThat(result.getProbabilities()
                .size(), is(11));

        Double countP = 0.0;
        for (Double[] probs : result.getProbabilities()) {
            assertThat(probs[0], is(countP));
            assertThat(probs[1], is(1 - countP));
            countP += 0.1;
        }
    }

    @Test
    public void testCalculateResultThreeRules() throws Exception {
        int[] p_v = { 1, 1, 1 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();

        // 11 possible, 10 possible ... 1 possible -> 66 cases
        assertThat(result.getProbabilities()
                .size(), is(66));

        Double[] probs = result.getProbabilities()
                .get(0);
        assertThat(probs[0], is(0.0));
        assertThat(probs[1], is(0.0));
        assertThat(probs[2], is(1.0));

        probs = result.getProbabilities()
                .get(1);
        assertThat(probs[0], is(0.0));
        assertThat(probs[1], is(0.1));
        assertThat(probs[2], is(0.9));

        probs = result.getProbabilities()
                .get(11);
        assertThat(probs[0], is(0.1));
        assertThat(probs[1], is(0.0));
        assertThat(probs[2], is(0.9));
    }

    @Test
    public void testCalculateResultThreeRulesTwoProbFunctions() throws Exception {
        int[] p_v = { 1, 1, 2 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();

        assertThat(result.getProbabilities()
                .size(), is(11));

        Double countP = 0.0;
        for (Double[] probs : result.getProbabilities()) {
            assertThat(probs[0], is(countP));
            assertThat(probs[1], is(1 - countP));
            assertThat(probs[2], is(1.0));
            countP += 0.1;
        }
    }

    @Test
    public void testCalculateResultTwoRulesTwoProProbFunction() throws Exception {
        int[] p_v = { 1, 1, 2, 2 };
        ProbabilityGenerator gen = new ProbabilityGenerator(p_v, null, 0.1, null);
        GeneratedProbabilityResult result = gen.calculateResult();

        assertThat(result.getProbabilities()
                .size(), is(121));

        Double[] probs = result.getProbabilities()
                .get(0);
        assertThat(probs[0], is(0.0));
        assertThat(probs[1], is(1.0));
        assertThat(probs[2], is(0.0));
        assertThat(probs[3], is(1.0));

        probs = result.getProbabilities()
                .get(1);
        assertThat(probs[0], is(0.0));
        assertThat(probs[1], is(1.0));
        assertThat(probs[2], is(0.1));
        assertThat(probs[3], is(0.9));

        probs = result.getProbabilities()
                .get(120);
        assertTrue(probs[0] > 0.99 && probs[0] < 1.01);
        assertTrue(probs[1] > 0.0 && probs[1] < 0.01);
        assertTrue(probs[2] > 0.99 && probs[2] < 1.01);
        assertTrue(probs[3] > 0.0 && probs[3] < 0.01);
    }

    @Test
    public void testBuildNewArray() throws Exception {
        Double[] currentArray = new Double[10];
        currentArray[0] = 0.1;
        currentArray[1] = 0.0;

        Double[] newArray = ProbGeneratorUtils.getNewArray(currentArray, 1, 0.1);

        assertThat(newArray.length, is(currentArray.length));
        assertThat(newArray[0], is(currentArray[0]));
        assertThat(newArray[1], not(is(currentArray[1])));
        assertThat(newArray[1], is(0.1));
        assertThat(newArray, not(is(currentArray)));
    }

}
