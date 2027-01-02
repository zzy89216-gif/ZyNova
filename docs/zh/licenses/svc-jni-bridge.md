# ZyNovaSimpleVoiceChat JNI 桥

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

原创 JNI 桥与重编脚本，只对齐 SVC 公开 native 方法签名做接口兼容，不复制其代码。

## 来源与原作者

- 来源：<https://github.com/zzy89216-gif/ZyNova/tree/main/modules/ZyNovaSimpleVoiceChat>
- 原作者/版权：ZyNova contributors
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**GPL-3.0 + 第七条附加条款**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

modules/ZyNovaSimpleVoiceChat/jni 与 build.sh 钉住上游地址与 SHA-256；ELF64 AArch64、API 21、NDK r25c，16KB 页未验证。

## 改没改

原创代码。

## 署名在哪

modules/ZyNovaSimpleVoiceChat/README.md。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

换库失败 use_natives=false、成功才 true 不卡死；服务器需开语音端口，旧模组回退纯 Java。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
