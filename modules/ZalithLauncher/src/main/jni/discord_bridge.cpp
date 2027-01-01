/*
 * Provenance: ZyNova （原创新增）
 * Copyright: ZyNova contributors
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * Discord 游戏状态原生桥（实验性）。只在官方构建注入 Discord Social SDK
 * （discord_partner_sdk.aar）时编译；SDK 本体受 Discord Social SDK Terms
 * 约束、不进仓库、不随源码再分发，集成代码本身按上行许可证开放。
 * 走安卓免认证 Rich Presence：不拿用户令牌、不绑账号，
 * 手机装有 Discord 并已登录即可显示。
 */
#include <jni.h>
#include <android/log.h>
#include <cstdint>
#include <memory>
#include <mutex>
#include <string>

#define DISCORDPP_IMPLEMENTATION
#include <discordpp.h>

namespace {
constexpr const char* kTag = "ZyNovaDiscord";
std::mutex g_mutex;
std::shared_ptr<discordpp::Client> g_client;

std::string ToString(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}
}  // namespace

extern "C" JNIEXPORT jboolean JNICALL
Java_com_movtery_zalithlauncher_discord_DiscordPresence_nativeStart(
        JNIEnv* env, jclass /*clazz*/, jlong applicationId, jint activityType,
        jstring name, jstring details, jstring state,
        jlong startEpochMillis,
        jstring button1Label, jstring button1Url,
        jstring button2Label, jstring button2Url) {
    std::lock_guard<std::mutex> lock(g_mutex);
    try {
        if (!g_client) {
            g_client = std::make_shared<discordpp::Client>();
            g_client->SetApplicationId(static_cast<uint64_t>(applicationId));
        }

        discordpp::Activity activity;
        activity.SetType(static_cast<discordpp::ActivityTypes>(activityType));
        activity.SetName(ToString(env, name));
        activity.SetDetails(ToString(env, details));
        const std::string stateText = ToString(env, state);
        if (!stateText.empty()) {
            activity.SetState(stateText);
        }

        if (startEpochMillis > 0) {
            discordpp::ActivityTimestamps timestamps;
            timestamps.SetStart(static_cast<uint64_t>(startEpochMillis));
            activity.SetTimestamps(timestamps);
        }

        discordpp::ActivityAssets assets;
        assets.SetLargeImage(std::string("logo"));
        assets.SetLargeText(std::string("ZyNova Launcher"));
        activity.SetAssets(assets);

        discordpp::ActivityButton websiteButton;
        websiteButton.SetLabel(ToString(env, button1Label));
        websiteButton.SetUrl(ToString(env, button1Url));
        activity.AddButton(websiteButton);

        discordpp::ActivityButton githubButton;
        githubButton.SetLabel(ToString(env, button2Label));
        githubButton.SetUrl(ToString(env, button2Url));
        activity.AddButton(githubButton);

        g_client->UpdateRichPresence(activity, [](discordpp::ClientResult result) {
            __android_log_print(
                result.Successful() ? ANDROID_LOG_INFO : ANDROID_LOG_WARN,
                kTag, "UpdateRichPresence successful=%d",
                result.Successful() ? 1 : 0);
        });
        return JNI_TRUE;
    } catch (...) {
        __android_log_print(ANDROID_LOG_WARN, kTag, "nativeStart failed");
        return JNI_FALSE;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_movtery_zalithlauncher_discord_DiscordPresence_nativeStop(
        JNIEnv* /*env*/, jclass /*clazz*/) {
    std::lock_guard<std::mutex> lock(g_mutex);
    try {
        if (g_client) {
            g_client->ClearRichPresence();
            g_client.reset();
        }
    } catch (...) {
        __android_log_print(ANDROID_LOG_WARN, kTag, "nativeStop failed");
    }
}
