# JNA / libjnidispatch.so

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

Java Native Access 的 native 分发库，Java 调 native 代码使用，随上游继承。

## 来源与原作者

- 来源：<https://github.com/java-native-access/jna>
- 原作者/版权：JNA contributors
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**LGPL-2.1 or Apache-2.0（JNA 双许可，以上游为准）**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

libjnidispatch.so 多 ABI 随包，JnaNatives.kt 加载。

## 改没改

未修改，随上游继承，与上游 blob 一致（见 meta/research/deps-audit.md）。

## 署名在哪

meta/research/deps-audit.md。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

双许可按上游声明履行；本页不替上游选许可，以上游仓库为准。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
