# AndroidX（Core / Activity / Lifecycle / Navigation3 / Biometric / DocumentFile / WebKit / AppCompat / ConstraintLayout / SplashScreen）

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

Google 官方 Android 基础库群：核心扩展、活动、生命周期、导航、生物识别、文档文件、WebView 兼容、约束布局、启动屏。

## 来源与原作者

- 来源：<https://developer.android.com/jetpack/androidx>
- 原作者/版权：The Android Open Source Project
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**Apache-2.0**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

界面与系统能力地基，Compose 与设置、验密、文件选择等都走它。

## 改没改

未修改上游代码，以依赖形式引入；版本以 gradle/libs.versions.toml 为准。

## 署名在哪

gradle/libs.versions.toml；应用内开源许可列表。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

按其许可证保留版权与许可文本；应用内开源许可列表可查。查不到的版本细节不编造，以构建文件为准。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
