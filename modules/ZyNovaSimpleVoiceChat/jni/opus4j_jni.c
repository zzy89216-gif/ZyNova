/* ZyNova original JNI bridge to libopus (Xiph.Org, BSD-3-Clause).
 * Interface-compatible with the public de.maxhenkel.opus4j native
 * method signatures so Simple Voice Chat can load an Android build.
 * No code from henkelmax's wrapper is used.
 * License: GPL-3.0 with Additional Terms under GPLv3 Section 7
 * (see repository LICENSE and NOTICE). */
#include <jni.h>
#include <stdlib.h>
#include <string.h>
#include "opus.h"

typedef struct { OpusEncoder *enc; int channels; int max_payload; float loss_pct; } EncState;
typedef struct { OpusDecoder *dec; int channels; int frame_size; } DecState;

static void throw_io(JNIEnv *env, const char *msg) {
    jclass c = (*env)->FindClass(env, "java/io/IOException");
    if (c) (*env)->ThrowNew(env, c, msg);
}

JNIEXPORT jstring JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_getOpusVersion0(JNIEnv *env, jclass cls) {
    (void)cls; return (*env)->NewStringUTF(env, opus_get_version_string());
}
JNIEXPORT jstring JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_getOpusVersion0(JNIEnv *env, jclass cls) {
    (void)cls; return (*env)->NewStringUTF(env, opus_get_version_string());
}

JNIEXPORT jlong JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_createEncoder0(
        JNIEnv *env, jclass cls, jint sample_rate, jint channels, jobject application) {
    (void)cls;
    int app = OPUS_APPLICATION_VOIP;
    if (application) {
        jclass ac = (*env)->GetObjectClass(env, application);
        jmethodID ord = (*env)->GetMethodID(env, ac, "ordinal", "()I");
        int v = ord ? (*env)->CallIntMethod(env, application, ord) : 0;
        app = (v == 1) ? OPUS_APPLICATION_AUDIO : (v == 2) ? OPUS_APPLICATION_RESTRICTED_LOWDELAY : OPUS_APPLICATION_VOIP;
    }
    int err = 0;
    OpusEncoder *enc = opus_encoder_create(sample_rate, channels, app, &err);
    if (!enc || err != OPUS_OK) { throw_io(env, "Failed to create Opus encoder"); return 0; }
    EncState *st = calloc(1, sizeof(EncState));
    st->enc = enc; st->channels = channels; st->max_payload = 4000; st->loss_pct = 0;
    return (jlong)(intptr_t)st;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_setMaxPayloadSize0(JNIEnv *env, jobject o, jlong h, jint v) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h; if (st && v > 0) st->max_payload = v;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_getMaxPayloadSize0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h; return st ? st->max_payload : 0;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_setMaxPacketLossPercentage0(JNIEnv *env, jobject o, jlong h, jfloat pct) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h; if (!st) return;
    st->loss_pct = pct;
    opus_encoder_ctl(st->enc, OPUS_SET_PACKET_LOSS_PERC((int)(pct + 0.5f)));
    opus_encoder_ctl(st->enc, OPUS_SET_INBAND_FEC(pct > 0 ? 1 : 0));
}
JNIEXPORT jfloat JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_getMaxPacketLossPercentage0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h; return st ? st->loss_pct : 0;
}
JNIEXPORT jbyteArray JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_encode0(JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o; EncState *st = (EncState*)(intptr_t)h;
    if (!st || !input) return NULL;
    jsize len = (*env)->GetArrayLength(env, input);
    int frame = st->channels > 0 ? len / st->channels : len;
    jshort *pcm = (*env)->GetShortArrayElements(env, input, NULL);
    unsigned char *out = malloc(st->max_payload);
    opus_int32 n = opus_encode(st->enc, pcm, frame, out, st->max_payload);
    (*env)->ReleaseShortArrayElements(env, input, pcm, JNI_ABORT);
    if (n < 0) { free(out); return NULL; }
    jbyteArray result = (*env)->NewByteArray(env, n);
    if (result) (*env)->SetByteArrayRegion(env, result, 0, n, (jbyte*)out);
    free(out);
    return result;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_resetState0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h;
    if (st) opus_encoder_ctl(st->enc, OPUS_RESET_STATE);
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusEncoder_destroyEncoder0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; EncState *st = (EncState*)(intptr_t)h;
    if (st) { opus_encoder_destroy(st->enc); free(st); }
}

JNIEXPORT jlong JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_createDecoder0(
        JNIEnv *env, jclass cls, jint sample_rate, jint channels) {
    (void)cls; int err = 0;
    OpusDecoder *dec = opus_decoder_create(sample_rate, channels, &err);
    if (!dec || err != OPUS_OK) { throw_io(env, "Failed to create Opus decoder"); return 0; }
    DecState *st = calloc(1, sizeof(DecState));
    st->dec = dec; st->channels = channels; st->frame_size = sample_rate / 50; /* 20 ms */
    return (jlong)(intptr_t)st;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_setFrameSize0(JNIEnv *env, jobject o, jlong h, jint v) {
    (void)env; (void)o; DecState *st = (DecState*)(intptr_t)h; if (st && v > 0) st->frame_size = v;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_getFrameSize0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; DecState *st = (DecState*)(intptr_t)h; return st ? st->frame_size : 0;
}
static jshortArray decode_frame(JNIEnv *env, DecState *st, const unsigned char *data, opus_int32 len, int fec) {
    int cap = st->frame_size * st->channels;
    jshort *pcm = malloc(sizeof(jshort) * cap);
    int n = opus_decode(st->dec, data, len, pcm, st->frame_size, fec);
    if (n < 0) { free(pcm); return NULL; }
    jshortArray result = (*env)->NewShortArray(env, n * st->channels);
    if (result) (*env)->SetShortArrayRegion(env, result, 0, n * st->channels, pcm);
    free(pcm);
    return result;
}
JNIEXPORT jshortArray JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_decode0(
        JNIEnv *env, jobject o, jlong h, jbyteArray input, jboolean fec) {
    (void)o; DecState *st = (DecState*)(intptr_t)h;
    if (!st) return NULL;
    if (!input) return decode_frame(env, st, NULL, 0, 0);
    jsize len = (*env)->GetArrayLength(env, input);
    jbyte *data = (*env)->GetByteArrayElements(env, input, NULL);
    jshortArray r = decode_frame(env, st, (unsigned char*)data, len, fec ? 1 : 0);
    (*env)->ReleaseByteArrayElements(env, input, data, JNI_ABORT);
    return r;
}
JNIEXPORT jobjectArray JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_decodeRecover0(
        JNIEnv *env, jobject o, jlong h, jbyteArray input, jint frames) {
    (void)o; DecState *st = (DecState*)(intptr_t)h;
    if (!st || frames <= 0) return NULL;
    jclass shortArrayClass = (*env)->FindClass(env, "[S");
    jobjectArray result = (*env)->NewObjectArray(env, frames, shortArrayClass, NULL);
    if (!result) return NULL;
    for (int i = 0; i < frames; i++) {
        jshortArray frame;
        if (i == 0 && input) {
            jsize len = (*env)->GetArrayLength(env, input);
            jbyte *data = (*env)->GetByteArrayElements(env, input, NULL);
            frame = decode_frame(env, st, (unsigned char*)data, len, 0);
            (*env)->ReleaseByteArrayElements(env, input, data, JNI_ABORT);
        } else {
            frame = decode_frame(env, st, NULL, 0, 0); /* PLC */
        }
        if (frame) (*env)->SetObjectArrayElement(env, result, i, frame);
    }
    return result;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_resetState0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; DecState *st = (DecState*)(intptr_t)h;
    if (st) opus_decoder_ctl(st->dec, OPUS_RESET_STATE);
}
JNIEXPORT void JNICALL Java_de_maxhenkel_opus4j_OpusDecoder_destroyDecoder0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; DecState *st = (DecState*)(intptr_t)h;
    if (st) { opus_decoder_destroy(st->dec); free(st); }
}
