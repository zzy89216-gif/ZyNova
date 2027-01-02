/* ZyNova original JNI bridge to SpeexDSP preprocessor AGC
 * (Xiph.Org, BSD-3-Clause). Interface-compatible with the public
 * de.maxhenkel.speex4j native method signatures.
 * License: GPL-3.0 with Additional Terms under GPLv3 Section 7
 * (see repository LICENSE and NOTICE). */
#include <jni.h>
#include <stdlib.h>
#include "speex/speex_preprocess.h"

typedef SpeexPreprocessState AgcState;
#define AGC(h) ((AgcState*)(intptr_t)(h))

JNIEXPORT jlong JNICALL Java_de_maxhenkel_speex4j_AutomaticGainControl_createAgc0(
        JNIEnv *env, jclass cls, jint frame_size, jint sample_rate) {
    (void)env; (void)cls;
    SpeexPreprocessState *st = speex_preprocess_state_init(frame_size, sample_rate);
    if (!st) return 0;
    int on = 1, vad = 1;
    speex_preprocess_ctl(st, SPEEX_PREPROCESS_SET_AGC, &on);
    speex_preprocess_ctl(st, SPEEX_PREPROCESS_SET_VAD, &vad);
    return (jlong)(intptr_t)st;
}
#define AGC_ACCESSOR(name, set_req, get_req) \
JNIEXPORT void JNICALL Java_de_maxhenkel_speex4j_AutomaticGainControl_set##name##0(JNIEnv *env, jobject o, jlong h, jint v) { \
    (void)env; (void)o; if (AGC(h)) speex_preprocess_ctl(AGC(h), set_req, &v); } \
JNIEXPORT jint JNICALL Java_de_maxhenkel_speex4j_AutomaticGainControl_get##name##0(JNIEnv *env, jobject o, jlong h) { \
    (void)env; (void)o; int v = 0; if (AGC(h)) speex_preprocess_ctl(AGC(h), get_req, &v); return v; }
AGC_ACCESSOR(Target, SPEEX_PREPROCESS_SET_AGC_TARGET, SPEEX_PREPROCESS_GET_AGC_TARGET)
AGC_ACCESSOR(MaxGain, SPEEX_PREPROCESS_SET_AGC_MAX_GAIN, SPEEX_PREPROCESS_GET_AGC_MAX_GAIN)
AGC_ACCESSOR(Increment, SPEEX_PREPROCESS_SET_AGC_INCREMENT, SPEEX_PREPROCESS_GET_AGC_INCREMENT)
AGC_ACCESSOR(Decrement, SPEEX_PREPROCESS_SET_AGC_DECREMENT, SPEEX_PREPROCESS_GET_AGC_DECREMENT)
AGC_ACCESSOR(VadProbStart, SPEEX_PREPROCESS_SET_PROB_START, SPEEX_PREPROCESS_GET_PROB_START)
AGC_ACCESSOR(VadProbContinue, SPEEX_PREPROCESS_SET_PROB_CONTINUE, SPEEX_PREPROCESS_GET_PROB_CONTINUE)

JNIEXPORT jboolean JNICALL Java_de_maxhenkel_speex4j_AutomaticGainControl_agc0(
        JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o;
    if (!AGC(h) || !input) return JNI_FALSE;
    jshort *pcm = (*env)->GetShortArrayElements(env, input, NULL);
    int vad = speex_preprocess_run(AGC(h), pcm);
    (*env)->ReleaseShortArrayElements(env, input, pcm, 0);
    return vad ? JNI_TRUE : JNI_FALSE;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_speex4j_AutomaticGainControl_destroyAgc0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    if (AGC(h)) speex_preprocess_state_destroy(AGC(h));
}
