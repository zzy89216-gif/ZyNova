# frp / frpc（樱花定制构建）

返回[许可证目录](../licenses.md)。本页是 ZyNova 用到或搬过/移植过的组件之一，逐项写清来源、许可证与用法；查不到的明说查不到，不编造。

## 是什么

樱花内网穿透客户端，本机端口映射公网供联机，0.51.0-sakura-15.1 定制构建。

## 来源与原作者

- 来源：<https://github.com/fatedier/frp>
- 原作者/版权：The frp Authors; SakuraFrp build
- 与原作者团队无隶属关系，未获得其背书（本项目自身与原创组件除外）。

## 许可证

**Apache-2.0**

许可证要点以原文为准，本页是人话说明不替代原文。宽松许可（MIT/BSD/Apache/Zlib/CC0/0BSD）核心是保留版权与许可文本；Apache-2.0 另有专利授权与 NOTICE 要求；LGPL 要求独立库可替换并给对应源码；GPL/AGPL 要求分发给对应源码，AGPL 连网络服务也算。

## 怎么用的

未修改预编译 libfrpc.so 四个 ABI 本地启动；不内置账号密钥，用户密钥 Keystore 加密存本机。

## 改没改

二进制与协议未改；定制为 SakuraFrp 节点协议与 DKC 加密。

## 署名在哪

meta/THIRD_PARTY_NOTICES.md 3.1 节；apache_license_2.txt。应用内「设置 → 关于与插件 → 开源与合规」有主要组件许可证原文；仓库 `meta/THIRD_PARTY_NOTICES.md` 是总声明，与 APK 内副本同步。

## 再分发依据与护栏

Apache-2.0：保留许可与声明；对应源码 frp 上游，定制说明见 SakuraFrp 文档。

再分发 ZyNova 或其改版时，本组件的声明与许可证文本必须一并保留，不得删除或遮挡上游署名。发现漏署名、许可不匹配或二进制来源不明，请开议题：<https://github.com/zzy89216-gif/ZyNova/issues>，这类问题优先级高于功能需求。
