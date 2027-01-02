# LTW-Turbo

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

实验性内置渲染器，LTW 维护分支，桌面 OpenGL 实时翻译到宿主 OpenGL ES，含固定管线模拟与 GLSL 转换，v1.0.3-preview.1。

## 来源与原作者

- 来源：<https://github.com/gaowan-u/LTW-Turbo>
- 原作者/版权：MathCode (gaowan-u); 原 LTW artDev, SerpentSpirale, CADIndie
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**LGPL-3.0**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

未修改预编译 libltw_turbo.so 仅 arm64-v8a，取自上游 release；只注入 native 真正读取的环境变量。

## 改没改

未修改二进制。

## 署名在哪

meta/THIRD_PARTY_NOTICES.md 2.3 节；ltw_turbo_license.txt。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

LGPL-3.0：独立 .so 可替换，对应源码上游提交；实验性标注。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
