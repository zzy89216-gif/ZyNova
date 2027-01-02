# Discord Social SDK

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

实验性 Discord 游戏状态官方 Social SDK，只用 Application ID 做免认证状态展示。

## 来源与原作者

- 来源：<https://discord.com/developers/docs/social-sdk>
- 原作者/版权：Discord Inc.
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**专有（Discord 条款，禁再分发 SDK 本体）**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

SDK 本体不进公开仓库，官方构建 CI 从私有仓库注入 libs/discord_partner_sdk.aar；无该文件功能自动关闭、构建照常。

## 改没改

未修改 SDK，接入代码原创。

## 署名在哪

modules/ZalithLauncher/build.gradle.kts 注释；discord-presence 文档。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

专有组件，公开仓无本体、无再分发；自建构建不带 SDK 也能编。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
