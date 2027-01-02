/* ZyNova placeholder for de.maxhenkel.lame4j interface (first batch).
 * MP3 recording/playback is not implemented yet: creation fails with
 * IOException so the mod degrades gracefully instead of crashing on a
 * desktop library. A self-built LAME (LGPL) + decoder lands later. */
#include <jni.h>
static void throw_io(JNIEnv *env) {
    jclass c = (*env)->FindClass(env, "java/io/IOException");
    if (c) (*env)->ThrowNew(env, c, "MP3 native support is not available in this ZyNova build yet");
}
JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_createEncoder0(JNIEnv *env, jclass c, jint a, jint b, jint d, jint e) {
    (void)c; (void)a; (void)b; (void)d; (void)e; throw_io(env); return 0;
}
JNIEXPORT jbyteArray JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_writeInternal0(JNIEnv *env, jobject o, jlong h, jshortArray in) {
    (void)o; (void)h; (void)in; throw_io(env); return NULL;
}
JNIEXPORT jbyteArray JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_flush0(JNIEnv *env, jobject o, jlong h) {
    (void)o; (void)h; throw_io(env); return NULL;
}
JNIEXPORT void JNICALL Java_de_maxhenkel_lame4j_Mp3Encoder_destroyEncoder0(JNIEnv *env, jobject o, jlong h) {
    (void)env; (void)o; (void)h;
}
JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_createDecoder0(JNIEnv *env, jclass c) {
    (void)c; throw_io(env); return 0;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getMaxSamplesPerFrame0(JNIEnv *env, jclass c) {
    (void)env; (void)c; return 1152;
}
JNIEXPORT jlong JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_decodeNextFrame0(JNIEnv *env, jobject o, jlong h, jbyteArray in, jint n, jshortArray out) {
    (void)o; (void)h; (void)in; (void)n; (void)out; throw_io(env); return 0;
}
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getChannelCount0(JNIEnv *env, jobject o, jlong h) { (void)env;(void)o;(void)h; return 0; }
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getBitRate0(JNIEnv *env, jobject o, jlong h) { (void)env;(void)o;(void)h; return 0; }
JNIEXPORT jint JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_getSampleRate0(JNIEnv *env, jobject o, jlong h) { (void)env;(void)o;(void)h; return 0; }
JNIEXPORT void JNICALL Java_de_maxhenkel_lame4j_Mp3Decoder_destroyDecoder0(JNIEnv *env, jobject o, jlong h) { (void)env;(void)o;(void)h; }
