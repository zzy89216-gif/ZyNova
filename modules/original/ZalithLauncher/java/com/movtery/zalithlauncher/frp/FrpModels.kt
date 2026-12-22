/*
 * Provenance: original （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 zzy89216-gif and contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7 (see LICENSE): the
 * GPL-3.0 terms below apply together with the Additional Terms in the
 * LICENSE file and NOTICE (Additional Terms 1-6 under GPLv3
 * Section 7; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.frp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

/**
 * 樱花内网穿透（SakuraFrp）相关的数据模型。
 *
 * 字段名与官方 OpenAPI v4 保持一致（snake_case 通过 @SerialName 映射），
 * 所有字段都给了默认值，避免服务端新增字段导致解析失败。
 */

/**
 * 用户信息（`GET /v4/user/info`）。
 *
 * ⚠️ **这里必须宽松解析**：官方文档里 `realname` 是整数（实名状态）、
 * `group` 是对象、`sign` 是对象，而早期版本 / 不同账号组返回的类型并不一致
 * （曾出现过布尔、字符串、对象三种形态）。27.10.1 把它们写成了
 * `Boolean` / `String`，于是访问密钥一贴上来就在 `user/info` 这一步反序列化失败，
 * 用户看到的就是「输入密钥后直接报错」。
 *
 * 现在只把界面真正要用的字段做成强类型，其余一律保留为 [JsonElement]，
 * 由下面几个访问器按需取值 —— 服务端怎么改都不会再让登录整体崩掉。
 */
@Serializable
data class FrpUser(
    val id: Int = 0,
    val name: String = "",
    val avatar: String = "",
    /** 限速信息字符串，例如 `10 Mbps` */
    val speed: String = "",
    /** 可创建的隧道数上限 */
    val tunnels: Int = 0,
    /** 实名认证状态：整数 / 布尔都有可能 */
    val realname: JsonElement? = null,
    /** 用户组：`{ name, level, expires }` */
    val group: JsonElement? = null,
    /** 签到状态：`{ config, signed, last, days, traffic }` */
    val sign: JsonElement? = null,
    /** 流量信息：`[本日消耗流量, 总剩余流量]`，不同账号组结构可能不同 */
    val traffic: JsonElement? = null
) {
    /** 是否已实名（整数非 0 或布尔 true 都算已实名）*/
    val isRealName: Boolean
        get() = when (val value = realname) {
            is JsonPrimitive -> when {
                value.isString -> value.content.toIntOrNull()?.let { it != 0 } ?: false
                else -> value.booleanOrNull ?: ((value.content.toIntOrNull() ?: 0) != 0)
            }
            else -> false
        }

    /** 用户组名称（免费 / 白银 / 黄金 …），取不到时返回空串 */
    val groupName: String
        get() = (group as? JsonObject)
            ?.get("name")
            ?.let { (it as? JsonPrimitive)?.content }
            .orEmpty()

    /**
     * 用户组等级：0 = 免费，数值越大等级越高。
     *
     * 节点上的 [FrpNode.vip] 就是「需要多少级才能用」，
     * 两者配合才能过滤出当前账号真正可用的节点（免费账号看不到白银节点）。
     */
    val groupLevel: Int
        get() = (group as? JsonObject)
            ?.get("level")
            ?.let { (it as? JsonPrimitive)?.content?.toIntOrNull() }
            ?: 0

    /** 可创建的隧道数上限；0 表示接口没给这个字段 */
    val tunnelQuota: Int get() = tunnels

    /** 今日是否已签到 */
    val signedToday: Boolean
        get() = (sign as? JsonObject)
            ?.get("signed")
            ?.let { (it as? JsonPrimitive)?.booleanOrNull }
            ?: false
}

/**
 * 隧道信息（`GET /v4/tunnels`）。
 */
@Serializable
data class FrpTunnel(
    val id: Int = 0,
    val name: String = "",
    /** 节点 ID，对应 `/v4/nodes` 返回的对象键 */
    val node: Int = 0,
    /** tcp / udp / http / https / wol / etcp / eudp */
    val type: String = "tcp",
    /** 0 正常，2 封禁 */
    val status: Int = 0,
    @SerialName("status_reason") val statusReason: String? = null,
    val online: Boolean = false,
    val note: String? = null,
    val extra: String? = null,
    @SerialName("local_ip") val localIp: String = "127.0.0.1",
    @SerialName("local_port") val localPort: Int = 0,
    /**
     * 远程端口或绑定域名。
     *
     * ⚠️ 接口在不同隧道类型下会给 **字符串**（`"12559"`）或 **数字**（`12559`），
     * 早期版本把它写成 `String?`，一旦服务端返回数字就整条隧道解析失败
     * （真机日志：`String literal for value of key 'remote' should be quoted`）。
     * 这里先收成 [JsonElement]，再由 [remote] 统一转成字符串。
     */
    @SerialName("remote") private val remoteRaw: JsonElement? = null,
    /**
     * 端口导出状态。
     *
     * ⚠️ 同样是**类型不稳定**字段：接口真实返回的是布尔 `false`，
     * 而 27.10.2 / 28.0.0 把它声明成 `String?`，于是每条隧道都解析失败，
     * 表现就是「樱花点刷新报错 / 隧道列表永远是空的」。
     * 真机日志原文：`String literal for value of key 'export' should be quoted at path: $.export`。
     */
    val export: JsonElement? = null
) {
    /** 远程端口 / 域名，统一成字符串给界面与地址拼接使用 */
    val remote: String?
        get() = when (val element = remoteRaw) {
            is JsonPrimitive -> element.content
            else -> null
        }

    val isBanned: Boolean get() = status == 2

    val isTcp: Boolean get() = type.equals("tcp", ignoreCase = true)
}

/**
 * 节点信息（`GET /v4/nodes`，返回 `{ 节点ID: 节点信息 }`）。
 */
@Serializable
data class FrpNode(
    val name: String = "",
    val host: String = "",
    val description: String = "",
    val vip: Int = 0,
    val flag: Int = 0
) {
    /** 是否允许创建隧道（1 << 2），且节点未离线（1 << 9） */
    val allowCreate: Boolean
        get() = (flag and (1 shl 2)) != 0 && (flag and (1 shl 9)) == 0

    /** 是否允许穿透公开游戏服务器（1 << 11） */
    val allowPublicGame: Boolean
        get() = (flag and (1 shl 11)) != 0

    /** 节点是否离线 */
    val offline: Boolean
        get() = (flag and (1 shl 9)) != 0

    /** 使用该节点所需的用户组等级（对应 [FrpUser.groupLevel]）*/
    val requiredLevel: Int get() = vip
}

/**
 * 创建隧道的返回结果（`POST /v4/tunnels`）。
 */
@Serializable
data class FrpCreateResult(
    val id: Int = 0,
    val name: String = "",
    val remote: String? = null,
    @SerialName("important_warning_for_ai") val warning: String? = null
)

/**
 * 接口错误返回：`{ "code": 123, "msg": "..." }`
 */
@Serializable
data class FrpApiError(
    val code: Int = 0,
    val msg: String = ""
)

/**
 * 隧道运行状态。
 */
sealed interface FrpRunState {
    /** 未启动 */
    data object Idle : FrpRunState

    /** 正在拉起 frpc */
    data object Starting : FrpRunState

    /** 运行中 */
    data class Running(val tunnelId: Int) : FrpRunState

    /** 已退出（正常退出或异常退出） */
    data class Stopped(val exitCode: Int) : FrpRunState

    /** 启动失败 */
    data class Failed(val message: String) : FrpRunState
}
