/* ZyNova original JNI bridge for MP3 encode/decode.
 * Encoder: LAME 3.100 (LGPL-2.0-or-later, see licenses/lame-COPYING.txt).
 * Decoder: minimp3 (CC0-1.0, see licenses/minimp3-LICENSE.txt).
 * Interface-compatible with the public de.maxhenkel.lame4j native
 * method signatures. No code from henkelmax's wrapper is used.
 * License: GPL-3.0 with Additional Terms under GPLv3 Section 7
 * (see repository LICENSE and NOTICE). */
#include <jni.h>
#include <stdlib.h>
#include <string.h>
#include "lame.h"
#define MINIMP3_IMPLEMENTATION
#include "minimp3.h"

static void throw_io(JNIEnv *env, const char *msg) {
    jclass c = (*env)->FindClass(env, "java/io/IOException");
    if (c) (*env)->ThrowNew(env, c, msg);
}

/* ---- Encoder ---- */
typedef struct { lame_t lame; int channels; } EncState;

JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_createEncoder0(
        JNIEnv *env, jclass cls, jint channels, jint sample_rate, jint bitrate, jint quality) {
    (void)cls;
    if (channels < 1 || channels > 2 || sample_rate <= 0) {
        throw_io(env, "Invalid MP3 encoder parameters");
        return 0;
    }
    lame_t lame = lame_init();
    if (!lame) { throw_io(env, "Failed to create MP3 encoder"); return 0; }
    lame_set_in_samplerate(lame, sample_rate);
    lame_set_num_channels(lame, channels);
    if (bitrate > 0) lame_set_brate(lame, bitrate);
    if (quality >= 0 && quality <= 9) lame_set_quality(lame, quality);
    lame_set_mode(lame, channels == 1 ? MONO : STEREO);
    lame_set_bWriteVbrTag(lame, 0);
    if (lame_init_params(lame) < 0) {
        lame_close(lame);
        throw_io(env, "Failed to initialise MP3 encoder");
        return 0;
    }
    EncState *st = calloc(1, sizeof(EncState));
    st->lame = lame; st->channels = channels;
    return (jlong)(intptr_t)st;
}

JNIEXPORT jbyteArray JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_writeInternal0(
        JNIEnv *env, jobject o, jlong h, jshortArray input) {
    (void)o;
    EncState *st = (EncState *)(intptr_t)h;
    if (!st || !input) { throw_io(env, "MP3 encoder not initialised"); return NULL; }
    jsize len = (*env)->GetArrayLength(env, input);
    int nsamples = st->channels > 0 ? len / st->channels : len;
    int out_cap = (int)(1.25 * nsamples) + 7200;
    unsigned char *out = malloc(out_cap);
    jshort *pcm = (*env)->GetShortArrayElements(env, input, NULL);
    int n;
    if (st->channels == 1) {
        n = lame_encode_buffer(st->lame, pcm, pcm, nsamples, out, out_cap);
    } else {
        n = lame_encode_buffer_interleaved(st->lame, pcm, nsamples, out, out_cap);
    }
    (*env)->ReleaseShortArrayElements(env, input, pcm, JNI_ABORT);
    if (n < 0) { free(out); throw_io(env, "MP3 encoding failed"); return NULL; }
    jbyteArray result = (*env)->NewByteArray(env, n);
    if (result && n > 0) (*env)->SetByteArrayRegion(env, result, 0, n, (jbyte *)out);
    free(out);
    return result;
}

JNIEXPORT jbyteArray JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_flush0(
        JNIEnv *env, jobject o, jlong h) {
    (void)o;
    EncState *st = (EncState *)(intptr_t)h;
    if (!st) { throw_io(env, "MP3 encoder not initialised"); return NULL; }
    unsigned char out[7200];
    int n = lame_encode_flush(st->lame, out, sizeof(out));
    if (n < 0) { throw_io(env, "MP3 flush failed"); return NULL; }
    jbyteArray result = (*env)->NewByteArray(env, n);
    if (result && n > 0) (*env)->SetByteArrayRegion(env, result, 0, n, (jbyte *)out);
    return result;
}

JNIEXPORT void JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_destroyEncoder0(
        JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    EncState *st = (EncState *)(intptr_t)h;
    if (st) { lame_close(st->lame); free(st); }
}

/* ---- Decoder ---- */
typedef struct {
    mp3dec_t dec;
    int channels;
    int sample_rate;
    int bitrate_kbps;
} DecState;

JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_createDecoder0(JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    DecState *st = calloc(1, sizeof(DecState));
    st->channels = -1; st->sample_rate = -1; st->bitrate_kbps = -1;
    mp3dec_init(&st->dec);
    return (jlong)(intptr_t)st;
}

JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getMaxSamplesPerFrame0(JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    return MINIMP3_MAX_SAMPLES_PER_FRAME;
}

/* Returns packed result: high 32 bits = total shorts written to output,
 * low 32 bits = input bytes consumed. */
JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_decodeNextFrame0(
        JNIEnv *env, jobject o, jlong h, jbyteArray input, jint input_len, jshortArray output) {
    (void)o;
    DecState *st = (DecState *)(intptr_t)h;
    if (!st || !input || !output || input_len <= 0) return 0;
    jsize in_cap = (*env)->GetArrayLength(env, input);
    if (input_len > in_cap) input_len = in_cap;
    jsize out_cap = (*env)->GetArrayLength(env, output);
    jbyte *in = (*env)->GetByteArrayElements(env, input, NULL);
    mp3dec_frame_info_t info;
    memset(&info, 0, sizeof(info));
    mp3d_sample_t *pcm = malloc(sizeof(mp3d_sample_t) * MINIMP3_MAX_SAMPLES_PER_FRAME);
    int samples = mp3dec_decode_frame(&st->dec, (const uint8_t *)in, input_len, pcm, &info);
    (*env)->ReleaseByteArrayElements(env, input, in, JNI_ABORT);
    if (info.frame_bytes > 0) {
        if (info.channels > 0) st->channels = info.channels;
        if (info.hz > 0) st->sample_rate = info.hz;
        if (info.bitrate_kbps > 0) st->bitrate_kbps = info.bitrate_kbps;
    }
    int total = 0;
    if (samples > 0 && info.channels > 0) {
        total = samples * info.channels;
        if (total > out_cap) total = out_cap;
        (*env)->SetShortArrayRegion(env, output, 0, total, pcm);
    }
    free(pcm);
    return ((jlong)total << 32) | (jlong)(uint32_t)info.frame_bytes;
}

JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getChannelCount0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    DecState *st = (DecState *)(intptr_t)h;
    return st ? st->channels : 0;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getBitRate0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    DecState *st = (DecState *)(intptr_t)h;
    return st ? st->bitrate_kbps : 0;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getSampleRate0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    DecState *st = (DecState *)(intptr_t)h;
    return st ? st->sample_rate : 0;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_destroyDecoder0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o;
    free((DecState *)(intptr_t)h);
}
