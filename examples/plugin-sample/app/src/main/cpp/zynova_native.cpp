// ZyNova 插件 C/C++ 示范：原生代码只在插件自己进程运行，
// 经 JNI 把结果交给 Java 层，再走 Messenger 协议注册到宿主。
// 宿主进程不加载本库，账号令牌/密钥原生代码也拿不到。
#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_zynovaplugin_NativeBridge_engineInfo(JNIEnv* env, jobject) {
    std::string info = "C/C++ 原生引擎示范（插件进程内运行）";
    return env->NewStringUTF(info.c_str());
}
