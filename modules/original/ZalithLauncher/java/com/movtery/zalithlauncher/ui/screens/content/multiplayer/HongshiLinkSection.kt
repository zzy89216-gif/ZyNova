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

package com.movtery.zalithlauncher.ui.screens.content.multiplayer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.link.hongshi.HongshiNode
import com.movtery.zalithlauncher.game.link.hongshi.HongshiNodes
import com.movtery.zalithlauncher.game.link.hongshi.HongshiProtocol
import com.movtery.zalithlauncher.game.link.hongshi.HongshiTunnelManager
import com.movtery.zalithlauncher.game.link.hongshi.HongshiTunnelState
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import kotlinx.coroutines.launch

/**
 * 「红石联机」区块（Hongshi 公共 relay 隧道）—— **实验性 / 待真机验证**。
 *
 * 与陶瓦 / 樱花不同，红石联机**不需要额外内核二进制**：房主侧隧道由纯 Kotlin 实现
 * （[HongshiProtocol] / [HongshiTunnelManager]），访客直接用游戏自带的「直接连接」。
 *
 * 页面分两块：
 * - 房主：选节点 → 填本地局域网端口 → 建隧道 → 把 `<节点>:<公网端口>` 发给朋友；
 * - 访客：不需要装东西，把朋友给的地址复制到游戏里即可。
 *
 * 所有网络操作都在 IO 线程；UI 只读 [HongshiTunnelManager.state] 与节点列表状态。
 */
@Composable
fun HongshiLinkSection(
    modifier: Modifier = Modifier
) {
    //维护者要求：版式照樱花联机页——左侧教程标签卡，右侧建房 / 加入操作。
    Row(modifier = modifier.fillMaxSize()) {
        LinkTutorialTabs(
            tabs = hongshiTutorialTabs(),
            modifier = Modifier
                .weight(0.5f)
                .padding(start = 12.dp)
        )
        HongshiLinkContent(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight()
                .padding(end = 12.dp)
        )
    }
}

/** 红石联机的四个教程分区（开始之前 / 房主 / 房客 / 出问题）。 */
private fun hongshiTutorialTabs(): List<LinkTutorialTab> = listOf(
    LinkTutorialTab(R.string.link_tab_before, listOf(R.string.hs_guide_step_1)),
    LinkTutorialTab(R.string.link_tab_host, listOf(R.string.hs_guide_step_2, R.string.hs_guide_step_3)),
    LinkTutorialTab(R.string.link_tab_guest, listOf(R.string.hs_guide_step_4)),
    LinkTutorialTab(R.string.link_tab_trouble, listOf(R.string.hs_guide_step_5, R.string.hs_proxy_hint))
)

@Composable
private fun HongshiLinkContent(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tunnelState by HongshiTunnelManager.state.collectAsState()

    var nodes by remember { mutableStateOf<List<HongshiNode>>(emptyList()) }
    var nodesLoading by remember { mutableStateOf(true) }
    var nodesError by remember { mutableStateOf<String?>(null) }
    var selectedNodeAddress by remember { mutableStateOf<String?>(null) }
    var portText by remember { mutableStateOf("25565") }
    var portError by remember { mutableStateOf(false) }
    var guestAddress by remember { mutableStateOf("") }
    var guestError by remember { mutableStateOf(false) }

    suspend fun reloadNodes(forceRefresh: Boolean) {
        nodesLoading = true
        nodesError = null
        try {
            val loaded = HongshiNodes.load(forceRefresh)
            nodes = loaded
            val current = selectedNodeAddress
            if (current == null || loaded.none { it.address == current }) {
                selectedNodeAddress = loaded.firstOrNull { it.reachable }?.address
                    ?: loaded.firstOrNull()?.address
            }
        } catch (e: Exception) {
            nodesError = e.message ?: e.javaClass.simpleName
        } finally {
            nodesLoading = false
        }
    }

    LaunchedEffect(Unit) {
        reloadNodes(forceRefresh = false)
    }

    val busy = tunnelState.phase == HongshiTunnelState.Phase.STARTING ||
        tunnelState.phase == HongshiTunnelState.Phase.OPEN
    val selectedNode = nodes.firstOrNull { it.address == selectedNodeAddress }
    val guestParsed = HongshiProtocol.parseRelayAddress(guestAddress)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.hs_intro),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.hs_experimental_notice),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error
        )

        //代理/VPN 的 fake-IP 会让裸 TCP 隧道失败（连接被 reset）。
        //这里在节点探测阶段就能识别出来，提前给出可操作提示。
        if (nodes.any { it.fakeIp }) {
            Text(
                text = stringResource(R.string.hs_proxy_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        // ---------------------------------------------------------- 房主
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.hs_host_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.hs_host_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.hs_node_label),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    if (nodesLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        TextButton(
                            onClick = { scope.launch { reloadNodes(forceRefresh = true) } },
                            enabled = !busy
                        ) {
                            Text(stringResource(R.string.hs_node_refresh))
                        }
                    }
                }

                val loadError = nodesError
                when {
                    nodesLoading && nodes.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.hs_node_loading),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    loadError != null && nodes.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.hs_nodes_load_failed) + " " + loadError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    nodes.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.hs_node_empty),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    else -> {
                        Column {
                            nodes.forEach { node ->
                                HongshiNodeRow(
                                    node = node,
                                    selected = node.address == selectedNodeAddress,
                                    enabled = !busy && node.reachable,
                                    onSelect = { selectedNodeAddress = node.address }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.hs_local_port_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = portText,
                    onValueChange = { input ->
                        portText = input.filter { it.isDigit() }.take(5)
                        portError = false
                    },
                    label = { Text(stringResource(R.string.hs_local_port_label)) },
                    singleLine = true,
                    isError = portError,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (portError) {
                        { Text(stringResource(R.string.hs_local_port_invalid)) }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!busy) {
                        Button(
                            onClick = {
                                val port = portText.toIntOrNull()
                                if (port == null || port !in 1..65535) {
                                    portError = true
                                    return@Button
                                }
                                val node = selectedNode
                                if (node == null) {
                                    Toast.makeText(context, R.string.hs_node_required, Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (!node.reachable) {
                                    Toast.makeText(context, R.string.hs_node_unreachable, Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                HongshiTunnelManager.startHost(node, port)
                            },
                            enabled = selectedNode != null && !nodesLoading
                        ) {
                            Text(stringResource(R.string.hs_start))
                        }
                    } else {
                        OutlinedButton(onClick = { HongshiTunnelManager.stop() }) {
                            Text(stringResource(R.string.hs_stop))
                        }
                    }
                }

                val current = tunnelState
                when (current.phase) {
                        HongshiTunnelState.Phase.STARTING -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = stringResource(R.string.hs_starting),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        HongshiTunnelState.Phase.OPEN -> {
                            val address = current.publicAddress
                            if (address != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.hs_public_address_label),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            text = address,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = {
                                                copyText(context, address)
                                                Toast.makeText(context, R.string.hs_copied, Toast.LENGTH_SHORT).show()
                                            }) {
                                                Text(stringResource(R.string.hs_copy))
                                            }
                                        }
                                        Text(
                                            text = stringResource(R.string.hs_public_address_hint),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        HongshiTunnelState.Phase.CLOSED -> {
                            Text(
                                text = stringResource(R.string.hs_tunnel_closed),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        HongshiTunnelState.Phase.ERROR -> {
                            Text(
                                text = stringResource(R.string.hs_tunnel_error) + " " + (current.message ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        HongshiTunnelState.Phase.IDLE -> Unit
                    }

                Text(
                    text = stringResource(R.string.hs_encryption_notice),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---------------------------------------------------------- 访客
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.hs_guest_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.hs_guest_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = guestAddress,
                    onValueChange = {
                        guestAddress = it
                        guestError = false
                    },
                    label = { Text(stringResource(R.string.hs_guest_address_label)) },
                    placeholder = { Text(stringResource(R.string.hs_guest_address_placeholder)) },
                    singleLine = true,
                    isError = guestError,
                    supportingText = if (guestError) {
                        { Text(stringResource(R.string.hs_invalid_address)) }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        val parsed = guestParsed
                        if (parsed == null) {
                            guestError = true
                            return@OutlinedButton
                        }
                        copyText(context, "${parsed.first}:${parsed.second}")
                        Toast.makeText(context, R.string.hs_copied, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(stringResource(R.string.hs_copy))
                }
                Text(
                    text = stringResource(R.string.hs_guest_join_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 底部留一点空白，避免最后一张卡片贴住悬浮菜单。
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun HongshiNodeRow(
    node: HongshiNode,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            enabled = enabled
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = node.name,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = node.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = if (node.reachable) {
                stringResource(R.string.hs_node_latency_ms, node.latencyMs ?: 0L)
            } else {
                stringResource(R.string.hs_node_unreachable)
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (node.reachable) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )
    }
}

private fun copyText(context: Context, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    manager?.setPrimaryClip(ClipData.newPlainText("Hongshi", text))
}
