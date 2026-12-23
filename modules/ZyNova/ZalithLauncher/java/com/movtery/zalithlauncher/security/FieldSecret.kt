/*
 * Provenance: ZyNova （原创新增）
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

package com.movtery.zalithlauncher.security

import com.movtery.zalithlauncher.frp.FrpSecret

/**
 * 字段级加密落盘（安全审计 M-24）：账号令牌/密码、AI API Key 不再明文存
 * Room / MMKV。加密本身复用 [FrpSecret] 的 Android Keystore + AES-GCM，
 * 但用独立的 Keystore 别名，与樱花穿透密钥互不影响（任一别名失效不连坐）。
 *
 * 落盘格式：`enc:v1:` + Base64(IV || 密文)。前缀是迁移与容错的关键：
 * - **老明文数据**（无前缀）：[decode] 原样返回并标记 [Decoded.wasLegacyPlaintext]，
 *   调用方负责把加密后的值写回，完成自动迁移；迁移写回失败就保留明文，
 *   下次启动重试，账号/Key 照常可用，不会因为升级把用户锁在门外。
 * - **解密失败**（有前缀但解不开：Keystore 失效、换机恢复数据等）：
 *   [decode] 标记 [Decoded.failed] 且不返回伪造值。调用方必须**保留库里的
 *   密文原样不动**（见 AccountsManager 的保留策略），只把内存值降级为哨兵，
 *   等用户重新登录/重新填写时再覆盖；绝不能把解不开的密文当明文用，
 *   也不能顺手清掉——清掉就真的丢账号了。
 * - **哨兵值**（空、`0`、`None`，账号体系里表示「没有」）：不加密、原样存，
 *   保持既有判断逻辑（`accessToken != "0"` 等）对落盘值也成立。
 *
 * 注意边界：这防的是沙箱外读文件（Root/取证/备份提取拿到 db 与 MMKV 也解不开，
 * 密钥在 Keystore 里不出应用）。同 UID 运行的模组代码与启动器同信任域，
 * 进程内明文它依然能读——那是架构问题，字段加密解决不了，文档需明示。
 */
object FieldSecret {
    private const val PREFIX = "enc:v1:"
    private const val KEY_ALIAS = "zynova_field_secret_v1"

    /** [decode] 的结果：值、是否为老明文（待迁移）、是否解密失败（须保留密文） */
    data class Decoded(
        val value: String?,
        val wasLegacyPlaintext: Boolean,
        val failed: Boolean
    )

    fun isEncrypted(stored: String?): Boolean = stored?.startsWith(PREFIX) == true

    private fun isSentinel(value: String?): Boolean =
        value.isNullOrEmpty() || value == "0" || value == "None"

    /**
     * 加密后返回落盘字符串；哨兵值与已加密值原样返回（防迁移/重存路径重复加密）。
     * 加密失败返回 null——调用方**不得**回退成明文落盘，应放弃本次写入并留痕。
     */
    fun encryptOrNull(plain: String?): String? = when {
        isSentinel(plain) -> plain
        isEncrypted(plain) -> plain
        else -> FrpSecret.encrypt(plain!!, KEY_ALIAS)?.let { PREFIX + it }
    }

    /** 解码落盘值；老明文原样返回待迁移，解密失败明确标记而不是猜值 */
    fun decode(stored: String?): Decoded = when {
        isSentinel(stored) -> Decoded(stored, wasLegacyPlaintext = false, failed = false)
        !isEncrypted(stored) -> Decoded(stored, wasLegacyPlaintext = true, failed = false)
        else -> FrpSecret.decrypt(stored!!.removePrefix(PREFIX), KEY_ALIAS)
            ?.let { Decoded(it, wasLegacyPlaintext = false, failed = false) }
            ?: Decoded(null, wasLegacyPlaintext = false, failed = true)
    }
}
