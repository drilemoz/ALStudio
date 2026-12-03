#include <jni.h>
#include <chromaprint.h>
#include <cstdint>
#include <memory>

static ChromaprintContext* context(jlong p) {
    return reinterpret_cast<ChromaprintContext*>(static_cast<intptr_t>(p));
}
extern "C" JNIEXPORT jlong JNICALL
Java_alsistemas_uaicortes_music_NativeFingerprint_start(JNIEnv*, jobject, jint rate, jint channels) {
    auto* p = chromaprint_new(CHROMAPRINT_ALGORITHM_DEFAULT);
    if (!p) return 0;
    if (!chromaprint_start(p, rate, channels)) { chromaprint_free(p); return 0; }
    return static_cast<jlong>(reinterpret_cast<intptr_t>(p));
}
extern "C" JNIEXPORT jboolean JNICALL
Java_alsistemas_uaicortes_music_NativeFingerprint_feed(JNIEnv* env, jobject, jlong p, jshortArray samples, jint count) {
    if (!p || !samples || count <= 0 || count > env->GetArrayLength(samples)) return JNI_FALSE;
    auto* data = env->GetShortArrayElements(samples, nullptr);
    if (!data) return JNI_FALSE;
    int ok = chromaprint_feed(context(p), reinterpret_cast<int16_t*>(data), count);
    env->ReleaseShortArrayElements(samples, data, JNI_ABORT);
    return ok ? JNI_TRUE : JNI_FALSE;
}
extern "C" JNIEXPORT jstring JNICALL
Java_alsistemas_uaicortes_music_NativeFingerprint_finish(JNIEnv* env, jobject, jlong p) {
    if (!p || !chromaprint_finish(context(p))) return nullptr;
    char* value = nullptr;
    if (!chromaprint_get_fingerprint(context(p), &value) || !value) return nullptr;
    auto result = env->NewStringUTF(value);
    chromaprint_dealloc(value);
    return result;
}
extern "C" JNIEXPORT void JNICALL
Java_alsistemas_uaicortes_music_NativeFingerprint_close(JNIEnv*, jobject, jlong p) {
    if (p) chromaprint_free(context(p));
}
