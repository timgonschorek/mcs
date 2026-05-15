package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import de.ovgu.cse.montecarlosimulator.utils.SamlFileHelper;
import de.ovgu.cse.vecs.saml.helper.modification.Modifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Characterization tests for the SAML&rarr;C translator (Modifier.Names.MCSCTC) as used by MCS.
 *
 * These tests pin the structural shape of the generated C code for a tiny, deterministic model.
 * They run without any native toolchain (no cl.exe/gcc, no mpfr). Their purpose is to be a
 * safety-net before refactoring the translator or the JNI glue: any structural drift in the
 * emitted C is reported here long before the native compile-and-run pipeline notices.
 *
 * The emitted C file is also written into the JUnit @TempDir as `generated.c` to make
 * manual inspection trivial when an assertion fires.
 */
class McsCTranslatorCharacterizationTest {

    @TempDir
    Path tempDir;

    @Test
    void smallProbabilisticModelEmitsIncludesAndPrecisionMacro() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        assertContains(c, "#include <stdlib.h>");
        assertContains(c, "#include <mpfr.h>");
        assertContains(c, "#include <dSFMT.h>");
        assertContains(c, "#include \"uthash.h\"");
        assertContains(c, "#define MCS_PRECISION_BITS 256");
    }

    @Test
    void singleStateDeclarationGetsIndexZero() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        assertMatches(c, "static\\s+int\\s+const\\s+idx_coin__state\\s*=\\s*0\\s*;",
                "expected `static int const idx_coin__state = 0;` for the only declaration");
        assertMatches(c, "setVarValInit\\(idx_coin__state\\s*,\\s*0\\)",
                "initial value 0 must be wired through setVarValInit");
    }

    @Test
    void exactlyTwoProbabilisticAssignmentsGetIndices() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // pt0 and pt1 correspond to the two probabilistic branches of `state = 0`
        assertContains(c, "sampled_p_coin__pt0");
        assertContains(c, "sampled_p_coin__pt1");
        assertContains(c, "transitionCounterIdx_p_coin__pt0");
        assertContains(c, "transitionCounterIdx_p_coin__pt1");
        // ptCnt drives the arrays. Exactly 2 buckets expected.
        assertMatches(c, "static\\s+unsigned\\s+int\\s+transitionCounter\\[2\\]\\s*;",
                "expected transitionCounter array of size 2");
        assertMatches(c, "static\\s+mpfr_t\\s+probVals\\[2\\]\\s*;",
                "expected probVals array of size 2");
    }

    /**
     * Pins the cumulative-CDF logic emitted in {@code translate(ProbabilisticAssignment)} — the
     * "B1" finding from the review.
     *
     * <p>The translator emits the sampling check as a chain like:
     * <pre>
     *   if (mpfr_get_d(sampled_p_coin__pt0, MPFR_RNDN) &gt;= _turn) { ... } else
     *   if (mpfr_get_d(sampled_p_coin__pt1, MPFR_RNDN) &gt;= _turn
     *       - mpfr_get_d(sampled_p_coin__pt0, MPFR_RNDN)) { ... } else
     *   { fprintf(stderr, ...); }
     * </pre>
     * This test asserts that exact shape so refactors of the CDF logic don't silently change
     * the semantics. If you intend to switch to a forward-accumulating CDF, this test must be
     * updated alongside the change.
     */
    @Test
    void cumulativeCdfLogicMatchesExpectedShape() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // pt0: no subtraction term (it is the first branch).
        Pattern pt0 = Pattern.compile(
                "if\\s*\\(\\s*mpfr_get_d\\(\\s*sampled_p_coin__pt0\\s*,\\s*MPFR_RNDN\\s*\\)" +
                "\\s*>=\\s*_turn\\s*\\)",
                Pattern.DOTALL);
        if (!pt0.matcher(c).find()) {
            fail("expected `if (mpfr_get_d(sampled_p_coin__pt0, MPFR_RNDN) >= _turn)` for first " +
                 "branch; see generated.c at " + tempDir);
        }

        // pt1: subtraction of previously accumulated probability sampled_p_coin__pt0.
        Pattern pt1 = Pattern.compile(
                "if\\s*\\(\\s*mpfr_get_d\\(\\s*sampled_p_coin__pt1\\s*,\\s*MPFR_RNDN\\s*\\)" +
                "\\s*>=\\s*_turn\\s*-\\s*mpfr_get_d\\(\\s*sampled_p_coin__pt0\\s*,\\s*MPFR_RNDN\\s*\\)\\s*\\)",
                Pattern.DOTALL);
        if (!pt1.matcher(c).find()) {
            fail("expected `if (mpfr_get_d(sampled_p_coin__pt1, ...) >= _turn - mpfr_get_d(sampled_p_coin__pt0, ...))` " +
                 "for the second branch; see generated.c at " + tempDir);
        }
    }

    @Test
    void initProbabilityValuesAreEmittedInOrder() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // 0.3 lands in probVals[0], 0.7 in probVals[1]. We match loosely on the numeric
        // literal because BigDecimal->String may add trailing zeros.
        assertMatches(c, "mpfr_set_d\\(probVals\\[0\\]\\s*,\\s*0\\.3",
                "expected probVals[0] initialised to 0.3");
        assertMatches(c, "mpfr_set_d\\(probVals\\[1\\]\\s*,\\s*0\\.7",
                "expected probVals[1] initialised to 0.7");
    }

    @Test
    void verifyAndUpdateAndRunFunctionsAreEmitted() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        assertContains(c, "static bool verify(void)");
        assertContains(c, "void update(bool _train)");
        assertContains(c, "void run(int l, bool _train)");
        assertContains(c, "void init(char * * argv");
        assertContains(c, "void cleanup(void)");

        // Hazard predicate must reference the state variable as `coin__state == 1`.
        // (The translator flattens `coin.state = 1` to `coin__state == 1`.)
        assertMatches(c, "if\\s*\\(\\s*\\(\\s*getVarVal\\(\\s*idx_coin__state\\s*\\)\\s*==\\s*1\\s*\\)\\s*\\)",
                "expected hazard predicate to read getVarVal(idx_coin__state) == 1");
    }

    @Test
    void componentUpdateFunctionIsEmitted() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // The component name "coin" must yield an update__coin function with a _turn parameter
        // because the component has at least one probabilistic assignment.
        assertMatches(c, "static\\s+void\\s+update__coin\\s*\\(\\s*double\\s+_turn",
                "expected `static void update__coin(double _turn, ...)` because component has probabilistic transitions");
    }

    /** A bare smoke check that the translator is idempotent — same input ==> same output. */
    @Test
    void translatorOutputIsDeterministic() throws Exception {
        String first = translateResource("saml/coin_single_step.saml");
        String second = translateResource("saml/coin_single_step.saml");

        assertEquals(first.length(), second.length(),
                "translator output length must be stable across runs");
        assertEquals(first, second,
                "translator output must be byte-identical across runs");
    }

    /**
     * Documents the deliberate German-typo string emitted by {@code translate(ProbabilisticAssignments)}.
     * This isn't a "this code is correct" assertion — it's a tripwire. If someone fixes the typo
     * (good!) this test will fail and remind the reviewer to also update any logs/dashboards that
     * grep for the misspelled string in production runs.
     */
    @Test
    void probabilisticFallbackStillUsesKnownTypoString() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // Typo "proabilistic" is in the current source. When fixing, update this test too.
        assertContains(c, "Something bad happened with the proabilistic assignments!");
    }

    // ------------------------------------------------------------------------------------
    // helpers

    private String translateResource(String classpathResource) throws Exception {
        Path samlFile = tempDir.resolve("model.saml");
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(classpathResource)) {
            assertNotNull(in, "test resource not found on classpath: " + classpathResource);
            Files.copy(in, samlFile, StandardCopyOption.REPLACE_EXISTING);
        }

        StringBuffer code = SamlFileHelper.getSimulationCode(samlFile.toString(), Modifier.Names.MCSCTC);
        assertNotNull(code, "translator returned null for " + classpathResource);

        String c = code.toString();
        // Persist for post-mortem inspection.
        Files.write(tempDir.resolve("generated.c"), c.getBytes(StandardCharsets.UTF_8));
        return c;
    }

    private static void assertContains(String haystack, String needle) {
        if (!haystack.contains(needle)) {
            fail("expected generated C to contain:\n  " + needle + "\nbut it did not.");
        }
    }

    private static void assertMatches(String haystack, String regex, String description) {
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(haystack);
        assertTrue(m.find(), description + " (regex: " + regex + ")");
    }
}
