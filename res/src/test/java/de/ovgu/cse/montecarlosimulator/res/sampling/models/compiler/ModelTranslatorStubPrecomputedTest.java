package de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelTranslatorStubPrecomputedTest {

    @Test
    void precomputedJniBodyAddsPolicyStringToNativeEntryPointAndInitCall() {
        String staticBody =
                "Java_de_ovgu_cse_montecarlosimulator_res_sampling_models_compiler_translated_CSamplingAdapter_computeSamplePaths\r\n" +
                "\t\t\t         (JNIEnv * _env, jobject _object, jstring _sigma,jstring _props_string, jint _length, jintArray _no_samples, jint _runs, jboolean _train)\n" +
                "char *scheduler_str = (*_env)->GetStringUTFChars(_env, _sigma, NULL);\n" +
                "\t\t\t    char *ret_buf = NULL;\n" +
                "init(res, &dsfmt, scheduler_str, _length);\n" +
                "(*_env)->ReleaseStringUTFChars(_env, _sigma, scheduler_str);\n" +
                "\t\t\t    (*_env)->ReleaseIntArrayElements(_env, _no_samples, array_ptr, JNI_ABORT);";

        String precomputedBody = ModelTranslatorStub.toPrecomputedCMainCodeBody(staticBody);

        assertTrue(precomputedBody.contains(
                "PrecomputedCSamplingAdapter_computeSamplePathsPrecomputed"));
        assertTrue(precomputedBody.contains(
                "jstring _sigma,jstring _props_string, jstring _policy_string, jint _length"));
        assertTrue(precomputedBody.contains(
                "char *policy_str = (*_env)->GetStringUTFChars(_env, _policy_string, NULL);"));
        assertTrue(precomputedBody.contains(
                "init(res, &dsfmt, scheduler_str, _length, policy_str);"));
        assertTrue(precomputedBody.contains(
                "(*_env)->ReleaseStringUTFChars(_env, _policy_string, policy_str);"));
    }

    @Test
    void generatedCInternalEntryPointsAreLocalizedToAvoidSharedLibrarySymbolCollisions() {
        String localized = ModelTranslatorStub.localizeGeneratedCInternalSymbols(
                "\nvoid init(char **argv) {}\n"
                        + "\nvoid cleanup(void) {}\n"
                        + "\nvoid run(int l, bool train) {}\n"
                        + "\nvoid update(bool train) {}\n"
                        + "\nvoid get_choice_path_str(char *buf) {}\n"
                        + "\nchar *get_state_str(void) { return 0; }\n");

        assertTrue(localized.contains("static void init(char **argv)"));
        assertTrue(localized.contains("static void cleanup(void)"));
        assertTrue(localized.contains("static void run(int l, bool train)"));
        assertTrue(localized.contains("static void update(bool train)"));
        assertTrue(localized.contains("static void get_choice_path_str(char *buf)"));
        assertTrue(localized.contains("static char *get_state_str(void)"));
    }
}
