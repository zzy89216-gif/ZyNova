# LAME + minimp3（语音自编库）

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

MP3 编解码：LAME 3.100 libmp3lame 编码，minimp3 单头文件解码，合编 liblame4j.so 供录音。

## 来源与原作者

- 来源：<https://lame.sourceforge.io/>
- 原作者/版权：LAME Project; minimp3 authors
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**LGPL-2.0-or-later / CC0-1.0**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

自编仅 arm64，LAME 源码未修改，minimp3 头文件编入。

## 改没改

未修改上游源码。

## 署名在哪

modules/ZyNovaSimpleVoiceChat/licenses/lame-COPYING.txt、minimp3-LICENSE.txt。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

逐库履行：LAME 按 LGPL 给原文、对应源码、可重新链接替换说明；minimp3 CC0 无署名义务但保留来源。不统一处理。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
