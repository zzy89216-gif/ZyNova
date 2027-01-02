/* ZyNova original JNI bridge to RNNoise (Xiph.Org, BSD-3-Clause).
 * Interface-compatible with the public de.maxhenkel.rnnoise4j native
 * method signatures. No code from henkelmax's wrapper is used.
 * License: GPL-3.0 with Additional Terms under GPLv3 Section 7
 * (see repository LICENSE and NOTICE). */
#include <jni.h>
#include <stdlib.h>
#include <string.h>
#include "rnnoise.h"

typedef struct { DenoiseState *st; RNNModel *model; void *weights_copy; } DenoiserState;

JNIEXPORT jlong JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_createDenoiser0(JNIEnv *env, jclass cls, jbyteArray weights) {
    (void)cls;
    DenoiserState *ds = calloc(1, sizeof(DenoiserState));
    if (weights) {
        jsize len = (*env)->GetArrayLength(env, weights);
        ds->weights_copy = malloc(len);
        (*env)->GetByteArrayRegion(env, weights, 0, len, (jbyte*)ds->weights_copy);
        ds->model = rnnoise_model_from_buffer(ds->weights_copy, len);
    }
    ds->st = rnnoise_create(ds->model);
    if (!ds->st) { free(ds->weights_copy); free(ds); return 0; }
    return (jlong)(intptr_t)ds;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_getFrameSize0(JNIEnv *env, jclass cls) {
    (void)env; (void)cls; return rnnoise_get_frame_size();
}
static float process(JNIEnv *env, DenoiserState *ds, jshortArray input, int write_back, jshortArray out_array) {
    int frame = rnnoise_get_frame_size();
    jsize len = (*env)->GetArrayLength(env, input);
    if (len < frame) frame = len;
    float *in = malloc(sizeof(float) * rnnoise_get_frame_size());
    float *out = malloc(sizeof(float) * rnnoise_get_frame_size());
    jshort *pcm = (*env)->GetShortArrayElements(env, input, NULL);
    for (int i = 0; i < frame; i++) in[i] = pcm[i];
    for (int i = frame; i < rnnoise_get_frame_size(); i++) in[i] = 0;
    float prob = rnnoise_process_frame(ds->st, out, in);
    jshort *target = write_back ? pcm : NULL;
    if (out_array) {
        jshort *tmp = malloc(sizeof(jshort) * frame);
        for (int i = 0; i < frame; i++) {
            float v = out[i]; if (v > 32767) v = 32767; if (v < -32768) v = -32768;
            tmp[i] = (jshort)v;
        }
        (*env)->SetShortArrayRegion(env, out_array, 0, frame, tmp);
        free(tmp);
    }
    if (target) {
        for (int i = 0; i < frame; i++) {
            float v = out[i]; if (v > 32767) v = 32767; if (v < -32768) v = -32768;
            target[i] = (jshort)v;
        }
    }
    (*env)->ReleaseShortArrayElements(env, input, pcm, write_back ? 0 : JNI_ABORT);
    free(in); free(out);
    return prob;
}
JNIEXPORT jshortArray JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_denoise0(JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o; DenoiserState *ds = (DenoiserState*)(intptr_t)h;
    if (!ds || !input) return NULL;
    jsize len = (*env)->GetArrayLength(env, input);
    jshortArray result = (*env)->NewShortArray(env, len);
    if (result) process(env, ds, input, 0, result);
    return result;
}
JNIEXPORT jfloat JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_denoiseInPlace0(JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o; DenoiserState *ds = (DenoiserState*)(intptr_t)h;
    if (!ds || !input) return 0;
    return process(env, ds, input, 1, NULL);
}
JNIEXPORT jfloat JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_getSpeechProbability0(JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o; DenoiserState *ds = (DenoiserState*)(intptr_t)h;
    if (!ds || !input) return 0;
    return process(env, ds, input, 0, NULL);
}
JNIEXPORT void JNICALL Java_de_maxhenkel_rnnoise4j_Denoiser_destroyDenoiser0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; DenoiserState *ds = (DenoiserState*)(intptr_t)h;
    if (ds) {
        rnnoise_destroy(ds->st);
        if (ds->model) rnnoise_model_free(ds->model);
        free(ds->weights_copy); free(ds);
    }
}
