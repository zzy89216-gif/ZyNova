# MobileGlues

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

内置渲染器，默认渲染器，版本 2.0.1.1，把桌面 OpenGL 翻译到移动图形路径。

## 来源与原作者

- 来源：<https://github.com/MobileGL-Dev/MobileGlues>
- 原作者/版权：MobileGL-Dev
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**LGPL-2.1**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

独立 libmobileglues.so 四个 ABI，ZyNova 以 NDK r27 从上游 e341beb 加一处补丁自编；配置只写 native 真正读取的 config.json 键。

## 改没改

改一处：缓冲对齐查询不返回 0 防 26.3+ 除零崩溃，补丁在 meta/patches/mobileglues-buffer-alignment.patch；未真机验证，26.3+ 禁用保留。插件版在 26.3+ 拦截防黑屏。

## 署名在哪

meta/THIRD_PARTY_NOTICES.md 2.1 节；mobileglues_license.txt。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

LGPL-2.1：独立 .so 可替换重新链接，对应源码为上游加补丁。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
