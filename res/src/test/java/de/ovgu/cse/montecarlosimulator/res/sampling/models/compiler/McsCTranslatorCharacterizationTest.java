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
        // ptCnt drives the per-simulation arrays. Each one must carry the MCS_THREAD_LOCAL
        // qualifier so concurrent JNI entries don't share state.
        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+unsigned\\s+int\\s+transitionCounter\\[2\\]\\s*;",
                "expected thread-local transitionCounter array of size 2");
        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+mpfr_t\\s+probVals\\[2\\]\\s*;",
                "expected thread-local probVals array of size 2");
        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+double\\s+mcs_cdf\\[2\\]\\s*;",
                "expected thread-local mcs_cdf array of size 2");
    }

    /**
     * Pins the pre-computed-CDF lookup emitted by {@code translate(ProbabilisticAssignment)}.
     *
     * <p>Hot path is now a single indexed double comparison against {@code mcs_cdf[idx]} where
     * {@code mcs_cdf[]} is populated once in {@code init()} from the sampled probabilities.
     * Replaced the older per-branch n-term {@code mpfr_get_d(...)} subtraction.
     *
     * <p>If the CDF representation changes again, update both this test and the corresponding
     * init-time accumulator emitted by {@link de.ovgu.cse.vecs.saml.modification.translation.mcs.McsSamlTranslatorCTc}.
     */
    @Test
    void cumulativeCdfLookupMatchesExpectedShape() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // Branch check for pt0.
        Pattern pt0 = Pattern.compile(
                "if\\s*\\(\\s*_turn\\s*<=\\s*mcs_cdf\\[\\s*transitionCounterIdx_p_coin__pt0\\s*\\]\\s*\\)",
                Pattern.DOTALL);
        if (!pt0.matcher(c).find()) {
            fail("expected `if (_turn <= mcs_cdf[transitionCounterIdx_p_coin__pt0])` for first " +
                 "branch; see generated.c at " + tempDir);
        }

        // Branch check for pt1.
        Pattern pt1 = Pattern.compile(
                "if\\s*\\(\\s*_turn\\s*<=\\s*mcs_cdf\\[\\s*transitionCounterIdx_p_coin__pt1\\s*\\]\\s*\\)",
                Pattern.DOTALL);
        if (!pt1.matcher(c).find()) {
            fail("expected `if (_turn <= mcs_cdf[transitionCounterIdx_p_coin__pt1])` for second " +
                 "branch; see generated.c at " + tempDir);
        }

        // The init() function must accumulate into mcs_cdf[] for both branches.
        assertMatches(c, "mcs_cdf\\[\\s*0\\s*\\]\\s*=\\s*mcs_cdf_acc",
                "expected mcs_cdf[0] to be assigned from the accumulator in init()");
        assertMatches(c, "mcs_cdf\\[\\s*1\\s*\\]\\s*=\\s*mcs_cdf_acc",
                "expected mcs_cdf[1] to be assigned from the accumulator in init()");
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
     * Pins the MCS_THREAD_LOCAL macro definition emitted at the top of the C output and confirms
     * the per-simulation globals declared inside basicMember (path probability accumulators,
     * is_haz, the dsfmt pointer, the scheduler tree, the taken-decision pointer) carry the
     * qualifier. If anyone drops the macro or downgrades a member to a plain static, the JNI
     * entry stops being reentrant.
     */
    @Test
    void threadLocalMacroAndCoreGlobalsArePinned() throws Exception {
        String c = translateResource("saml/coin_single_step.saml");

        // Macro spells out one definition per toolchain; the preprocessor picks one.
        assertMatches(c, "#\\s*define\\s+MCS_THREAD_LOCAL\\s+__declspec\\(thread\\)",
                "expected MSVC variant of MCS_THREAD_LOCAL");
        assertMatches(c, "#\\s*define\\s+MCS_THREAD_LOCAL\\s+__thread",
                "expected gcc/clang variant of MCS_THREAD_LOCAL");
        assertMatches(c, "#\\s*define\\s+MCS_THREAD_LOCAL\\s+_Thread_local",
                "expected C11 fallback variant of MCS_THREAD_LOCAL");

        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+int\\s+stateValPtr\\s*=\\s*0\\s*;",
                "expected thread-local stateValPtr");
        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+mpfr_t\\s+pathProbRatio\\s*,\\s*pathVarprobRatio\\s*,\\s*pathProb\\s*;",
                "expected thread-local path probability accumulators");
        assertMatches(c, "static\\s+MCS_THREAD_LOCAL\\s+bool\\s+is_haz\\s*=\\s*false\\s*;",
                "expected thread-local is_haz");
        assertMatches(c, "MCS_THREAD_LOCAL\\s+dsfmt_t\\s*\\*\\s*dsfmt\\s*;",
                "expected thread-local dsfmt pointer");
        assertMatches(c, "MCS_THREAD_LOCAL\\s+struct\\s+decision\\s*\\*\\s*cur_taken_decision\\s*;",
                "expected thread-local cur_taken_decision");
        assertMatches(c, "MCS_THREAD_LOCAL\\s+struct\\s+state_machine\\s+sm\\s*;",
                "expected thread-local state_machine sm");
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
