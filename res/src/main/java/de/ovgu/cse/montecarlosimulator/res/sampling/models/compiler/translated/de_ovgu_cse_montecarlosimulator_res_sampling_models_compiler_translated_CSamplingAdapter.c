//
// Created by Tim Gonschorek on 03.08.2020.
//
// LEGACY REFERENCE — this file is NOT part of the runtime build. The actual JNI body that gets
// compiled at simulation time is assembled as a Java string in ModelTranslatorStub.java
// (m_cMainCode_body) and concatenated with the SAML→C output from McsSamlTranslatorCTc. This
// .c is kept for historical reference only; its init/run signatures are no longer in sync with
// the generator.
//
#include "de_ovgu_cse_montecarlosimulator_res_sampling_models_compiler_translated_CSamplingAdapter.h"

#include <string.h>
#include <stdlib.h>

#include "Pathsampler.inl"

JNIEXPORT jstring JNICALL Java_de_ovgu_cse_montecarlosimulator_res_sampling_models_compiler_translated_CSamplingAdapter_computeSamplePaths
        (JNIEnv * _env, jobject _object, jstring _props_string, jint _length, jint _runs)
{
    //printf("start c lib");

    char ** res  = NULL;
    int n_spaces = 0, i;
    // GetStringUTFChars hands out a buffer that strtok mutates; make a local copy first.
    const char* str = (*_env)->GetStringUTFChars(_env, _props_string, NULL );
    char* str_copy = strdup(str);
    (*_env)->ReleaseStringUTFChars(_env, _props_string, str );
    // split string and append tokens to 'res'
    char *  p    = strtok (str_copy, ";");
    while (p)
    {
        res = realloc (res, sizeof (char*) * ++n_spaces);
        if (res == NULL){ exit(-1); /* memory allocation failed */ }
        res[n_spaces-1] = p;
        p = strtok (NULL, ";");
    }

    // realloc one extra element for the last NULL
    res = realloc (res, sizeof (char*) * (n_spaces+1));
    res[n_spaces] = 0;
    int hits = 0;
    mpfr_t avg;
    mpfr_init2(avg, MCS_PRECISION_BITS * 4);
    mpfr_set_ui(avg, 0, MPFR_RNDN);
    char ret_buf[30000];

    for (unsigned int i = 0; i < _runs; ++i) {
        init(res);
        run(_length);
        mpfr_add(avg, avg, pathProbRatio, MPFR_RNDN);
        if(is_haz)
        {
            ++hits;
        }
    }
    mpfr_t zero;
    mpfr_init2(zero, MCS_PRECISION_BITS * 4);
    mpfr_set_ui(zero, 0, MPFR_RNDN);
    mpfr_t hits_mpfr;
    mpfr_init_set_ui(hits_mpfr, hits, MPFR_RNDN);
    mpfr_t runs_mpfr;
    mpfr_init_set_ui(runs_mpfr, _runs, MPFR_RNDN);
    if(mpfr_greater_p(avg,zero) > 0){
        mpfr_t estimate;
        mpfr_init2(estimate, MCS_PRECISION_BITS * 4);
        mpfr_div_ui(estimate, avg, _runs, MPFR_RNDN);
        mpfr_t variance;
        mpfr_init2(variance, MCS_PRECISION_BITS * 4);
        mpfr_t variance_sq;
        mpfr_init2(variance_sq, MCS_PRECISION_BITS * 4);
        mpfr_pow_ui(variance_sq, avg, 2, MPFR_RNDN);
        mpfr_sub(variance, avg, variance_sq, MPFR_RNDN);

        mpfr_t sd;
        mpfr_init2(sd, MCS_PRECISION_BITS * 4);
        mpfr_sqrt(sd, variance, MPFR_RNDN);

        mpfr_t z[2];
        mpfr_init_set_str(z[0], "1.96", 10, MPFR_RNDN);
        mpfr_init_set_str(z[1], "2.58", 10, MPFR_RNDN);
        int z_idx_05 = 0;
        int z_idx_01 = 1;

        mpfr_t sd_div_runs;
        mpfr_init2(sd_div_runs, MCS_PRECISION_BITS * 4);
        mpfr_sqrt_ui(sd_div_runs, _runs, MPFR_RNDN);
        mpfr_div(sd_div_runs, sd, sd_div_runs, MPFR_RNDN);

        mpfr_t ciwidth_05;
        mpfr_init2(ciwidth_05, MCS_PRECISION_BITS * 4);
        mpfr_mul(ciwidth_05, z[z_idx_05], sd_div_runs, MPFR_RNDN);
        mpfr_t ciwidth_01;
        mpfr_init2(ciwidth_01, MCS_PRECISION_BITS * 4);
        mpfr_mul(ciwidth_01, z[z_idx_01], sd_div_runs, MPFR_RNDN);
        mpfr_sprintf(ret_buf, "{ \"m_hits\" : \"%.4096Rg\" , \"m_noSamples\" : \"%.4096Rg\", \"m_estimate\" : \"%.4096Rg\", \"m_variance\" : \"%.4096Rg\", "
                                  "\"m_ciWidth\" : \"%.4096Rg\", \"m_ciWidth01\" : \"%.4096Rg\"}",
                     hits_mpfr, runs_mpfr, estimate, variance, ciwidth_05, ciwidth_01);
        mpfr_clears(estimate, variance, variance_sq, sd, z[0], z[1], sd_div_runs, ciwidth_05, ciwidth_01, (mpfr_ptr)NULL);
    }else{
        mpfr_sprintf(ret_buf, "{ \"m_hits\" : \"0\" , \"m_noSamples\" : \"%.4096Rg\", \"m_estimate\" : \"0\", \"m_variance\" : \"0\", "
                              "\"m_ciWidth\" : \"0\", \"m_ciWidth01\" : \"0\"}", runs_mpfr);

    }
    mpfr_clears(avg, zero, hits_mpfr, runs_mpfr, (mpfr_ptr)NULL);
    free(res);
    free(str_copy);
    jstring ret = (*_env)->NewStringUTF(_env, ret_buf);
    return ret;
}