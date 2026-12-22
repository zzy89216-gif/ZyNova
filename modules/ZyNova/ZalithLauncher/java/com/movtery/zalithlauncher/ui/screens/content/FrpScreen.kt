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

package com.movtery.zalithlauncher.ui.screens.content

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.frp.FrpManager
import com.movtery.zalithlauncher.frp.FrpNode
import com.movtery.zalithlauncher.frp.FrpRunState
import com.movtery.zalithlauncher.frp.FrpTunnel
import com.movtery.zalithlauncher.frp.FrpUser
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive

/** 樱花面板地址（实名认证 / 额度管理都在这里） */
private const val SAKURA_PANEL_URL = "https://www.natfrp.com/user/"

/**
 * 樱花内网穿透（SakuraFrp）管理页。
 *
 * 交互原则：
 * - **只让用户做必要的事**：类型固定 TCP，本机端口自动从当前进程的监听 socket 里识别；
 * - **失败要说人话**：接口错误、frpc 退出码、账号等级不足都有对应的可读提示；
 * - **按账号等级适配**：免费 / 白银 / 黄金等用户组能用的节点不同，列表只显示当前等级可用的节点。
 */
@Composable
fun FrpScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel
) {
    //留作深链入口（联机页现在用底部悬浮菜单在内部切换，不再跳转过来）
    BaseScreen(
        screenKey = NormalNavKey.Frp,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        FrpContent(isVisible = isVisible)
    }
}

/**
 * 樱花穿透的内容区域（不含屏幕容器）。
 *
 * 联机页底部的悬浮菜单用它和「陶瓦联机」互相切换，
 * 所以这里**不要**再套 [BaseScreen]，也不要做入场位移动画——
 * 切换由外面的悬浮菜单控制，内容直接淡入淡出即可。
 */
@Composable
fun FrpContent(
    isVisible: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val tunnels by FrpManager.tunnels.collectAsState()
    val nodes by FrpManager.nodes.collectAsState()
    val user by FrpManager.user.collectAsState()
    val runState by FrpManager.runState.collectAsState()
    val logs by FrpManager.logs.collectAsState()

    var loggedIn by remember { mutableStateOf(FrpManager.isLoggedIn) }
    var tokenInput by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingTunnel by remember { mutableStateOf<FrpTunnel?>(null) }
    var deletingTunnel by remember { mutableStateOf<FrpTunnel?>(null) }
    /** 创建隧道后服务端返回的提示（如「公开游戏必须用多线节点」）*/
    var createWarning by remember { mutableStateOf<String?>(null) }

    fun toast(text: String) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    val quota = user?.tunnelQuota ?: 0
    val quotaFull = quota > 0 && tunnels.size >= quota
    val groupLevel = user?.groupLevel ?: 0

    /**
     * 每次回到前台自增一次。
     *
     * 维护者的反馈：去系统设置里开了「电池优化白名单」再回来，页面还显示没开，
     * 必须退出这个页面再进才刷新。原因是这些状态只在首次组合时读了一次。
     * 所以这里监听 ON_RESUME，回到前台就重新读一次（隧道列表也顺带刷新）。
     */
    var resumeTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isVisible, loggedIn, resumeTick) {
        if (isVisible && loggedIn) {
            //⚠️ 自动刷新（进页面 / 回前台）失败时**不弹错误提示**：
            //网络抖一下、令牌刚好过期都会走到这里，一进来就糊一个红字提示很吓人，
            //而且用户什么都没点。失败只记日志，交给页面里的状态卡片体现。
            runCatching {
                FrpManager.refresh()
                FrpManager.loadNodes()
            }.onFailure {
                //离开页面导致的协程取消不是刷新失败，不记 WARNING（否则日志里全是假报错）
                if (it is kotlinx.coroutines.CancellationException) throw it
                com.movtery.zalithlauncher.utils.logging.Logger.warning(
                    "FrpScreen", "Auto refresh failed: ${it.message}"
                )
            }
        }
    }

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            //版式与「陶瓦联机」一致：左侧教程，右侧操作
            Row(modifier = Modifier.fillMaxSize()) {
            FrpTutorialMenu(
                modifier = Modifier
                    .weight(0.5f)
                    .padding(start = 12.dp)
            )
            Column(
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxHeight()
                    .verticalScrollWithBar(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!loggedIn) {
                    LoginCard(
                        token = tokenInput,
                        loading = loading,
                        onTokenChange = { tokenInput = it },
                        onLogin = {
                            val input = tokenInput.trim()
                            if (input.isEmpty()) {
                                toast(context.getString(R.string.frp_need_login))
                            } else {
                                scope.launch {
                                    loading = true
                                    runCatching { FrpManager.login(input) }
                                        .onSuccess {
                                            loggedIn = true
                                            tokenInput = ""
                                        }
                                        .onFailure {
                                            toast(context.getString(R.string.frp_error, it.message ?: ""))
                                        }
                                    loading = false
                                }
                            }
                        }
                    )
                } else {
                    AccountCard(
                        user = user,
                        tunnelCount = tunnels.size,
                        onLogout = {
                            FrpManager.logout()
                            loggedIn = false
                        }
                    )

                    if (user?.isRealName == false) {
                        NoticeCard(
                            title = stringResource(R.string.frp_realname_title),
                            summary = stringResource(R.string.frp_realname_summary),
                            action = stringResource(R.string.frp_realname_action),
                            onAction = { openUrl(context, SAKURA_PANEL_URL) }
                        )
                    }

                    if (quotaFull) {
                        NoticeCard(
                            title = stringResource(R.string.frp_quota_full, quota),
                            summary = stringResource(R.string.frp_quota_full_summary),
                            action = stringResource(R.string.frp_realname_action),
                            onAction = { openUrl(context, SAKURA_PANEL_URL) }
                        )
                    }

                    StatusCard(
                        state = runState,
                        tunnels = tunnels,
                        logs = logs,
                        onStop = { FrpManager.stop() }
                    )

                    //frpc 输出里的节点地址：直接摆在最上面，旁边一键复制
                    val logAddress = remember(logs) {
                        logs.asReversed().firstNotNullOfOrNull { extractAddress(it) }
                    }
                    logAddress?.let { address ->
                        BackgroundCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.frp_log_address_title),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = address,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        copyText(context, address)
                                        toast(context.getString(R.string.frp_copied))
                                    }
                                ) {
                                    Text(stringResource(R.string.frp_action_copy))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.frp_tunnels_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = {
                                scope.launch {
                                    loading = true
                                    runCatching {
                                        FrpManager.refresh()
                                        FrpManager.loadNodes()
                                    }.onFailure {
                                        toast(context.getString(R.string.frp_error, it.message ?: ""))
                                    }
                                    loading = false
                                }
                            },
                            enabled = !loading
                        ) {
                            Text(stringResource(R.string.frp_tunnel_refresh))
                        }
                    }

                    if (tunnels.isEmpty()) {
                        BackgroundCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.frp_tunnels_empty),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = stringResource(R.string.frp_tunnels_empty_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        tunnels.forEach { tunnel ->
                            TunnelCard(
                                tunnel = tunnel,
                                nodeName = nodes[tunnel.node.toString()]?.name,
                                address = FrpManager.tunnelAddress(tunnel),
                                running = (runState as? FrpRunState.Running)?.tunnelId == tunnel.id,
                                //启动失败的原因由 FrpManager.start() 里的状态提示（端口没监听 /
                                //密钥缺失 / frpc 不存在），这里不再多弹一句「地址未知」——
                                //地址是启动成功后才有的，启动前说「未知」只会让人以为坏了
                                onStart = { FrpManager.start(context, tunnel) },
                                onStop = { FrpManager.stop() },
                                onEdit = { editingTunnel = tunnel },
                                onDelete = { deletingTunnel = tunnel },
                                onCopy = {
                                    val address = FrpManager.tunnelAddress(tunnel)
                                    if (address == null) {
                                        toast(context.getString(R.string.frp_address_unknown))
                                    } else {
                                        copyText(context, address)
                                        toast(context.getString(R.string.frp_copied))
                                    }
                                }
                            )
                        }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (quotaFull) {
                                toast(context.getString(R.string.frp_quota_full, quota))
                            } else {
                                showCreateDialog = true
                                if (nodes.isEmpty()) {
                                    scope.launch {
                                        runCatching { FrpManager.loadNodes() }
                                            .onFailure {
                                                toast(context.getString(R.string.frp_error, it.message ?: ""))
                                            }
                                    }
                                }
                            }
                        },
                        enabled = !loading && !quotaFull
                    ) {
                        Text(stringResource(R.string.frp_tunnel_create))
                    }

                    BatteryCard(refreshKey = resumeTick)

                    LogsCard(
                        logs = logs,
                        onClear = { FrpManager.clearLogs() }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            }
    }

    if (showCreateDialog) {
        TunnelDialog(
            tunnel = null,
            nodes = nodes,
            groupLevel = groupLevel,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, node, localPort, _ ->
                showCreateDialog = false
                scope.launch {
                    loading = true
                    runCatching {
                        //类型固定 TCP：Minecraft 联机只需要 TCP
                        FrpManager.createTunnel(
                            name = name,
                            type = "tcp",
                            node = node,
                            localIp = "127.0.0.1",
                            localPort = localPort,
                            remote = null
                        )
                    }.onSuccess { created ->
                        //服务端可能返回 important_warning_for_ai（例如「公开游戏必须用多线节点」），
                        //这种提示必须给用户看到，否则容易被封号还莫名其妙。
                        created.warning?.takeIf { it.isNotBlank() }?.let { createWarning = it }
                    }.onFailure {
                        toast(context.getString(R.string.frp_error, it.message ?: ""))
                    }
                    loading = false
                }
            }
        )
    }

    editingTunnel?.let { tunnel ->
        TunnelDialog(
            tunnel = tunnel,
            nodes = nodes,
            groupLevel = groupLevel,
            onDismiss = { editingTunnel = null },
            onConfirm = { _, _, localPort, note ->
                editingTunnel = null
                scope.launch {
                    loading = true
                    runCatching {
                        //只提交官方支持的字段：本机端口 + 备注
                        FrpManager.editTunnel(
                            id = tunnel.id,
                            note = note,
                            localPort = localPort
                        )
                    }.onFailure {
                        toast(context.getString(R.string.frp_error, it.message ?: ""))
                    }
                    loading = false
                }
            }
        )
    }

    createWarning?.let { message ->
        SimpleAlertDialog(
            title = stringResource(R.string.frp_warning_title),
            text = message,
            confirmText = stringResource(R.string.generic_confirm),
            onConfirm = { createWarning = null },
            onDismiss = { createWarning = null }
        )
    }

    deletingTunnel?.let { tunnel ->
        SimpleAlertDialog(
            title = stringResource(R.string.frp_delete_title),
            text = stringResource(R.string.frp_delete_message, tunnel.name),
            onConfirm = {
                deletingTunnel = null
                scope.launch {
                    loading = true
                    runCatching { FrpManager.deleteTunnel(tunnel.id) }
                        .onFailure {
                            toast(context.getString(R.string.frp_error, it.message ?: ""))
                        }
                    loading = false
                }
            },
            onDismiss = { deletingTunnel = null }
        )
    }
}

@Composable
private fun LoginCard(
    token: String,
    loading: Boolean,
    onTokenChange: (String) -> Unit,
    onLogin: () -> Unit
) {
    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.frp_login_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.frp_login_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OwnOutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = token,
                onValueChange = onTokenChange,
                label = { Text(stringResource(R.string.frp_token_hint)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                enabled = !loading
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onLogin,
                enabled = !loading
            ) {
                Text(
                    stringResource(
                        if (loading) R.string.frp_logging_in else R.string.frp_login_button
                    )
                )
            }
        }
    }
}

/**
 * 账号卡片：头像 + 名称 + 用户组 + 隧道额度 + 退出
 */
@Composable
private fun AccountCard(
    user: FrpUser?,
    tunnelCount: Int,
    onLogout: () -> Unit
) {
    val name = user?.name?.takeIf { it.isNotBlank() }
    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name?.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = name ?: stringResource(R.string.frp_account_unnamed),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        val group = user?.groupName.orEmpty()
                        if (group.isNotBlank()) {
                            append(stringResource(R.string.frp_account_group, group))
                            append(" · ")
                        }
                        val quota = user?.tunnelQuota ?: 0
                        append(
                            if (quota > 0) {
                                stringResource(R.string.frp_account_quota, tunnelCount, quota)
                            } else {
                                stringResource(R.string.frp_account_tunnels, tunnelCount)
                            }
                        )
                        trafficText(user)?.let {
                            append(" · ")
                            append(it)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(onClick = onLogout) {
                Text(stringResource(R.string.frp_logout))
            }
        }
    }
}

/** 提示条：实名认证 / 额度已满 */
@Composable
private fun NoticeCard(
    title: String,
    summary: String,
    action: String,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            TextButton(
                modifier = Modifier.align(Alignment.End),
                onClick = onAction
            ) {
                Text(action)
            }
        }
    }
}

/**
 * 运行状态卡：状态点 + 状态文本；异常退出时把 frpc 最后一行输出带出来
 */
@Composable
private fun StatusCard(
    state: FrpRunState,
    tunnels: List<FrpTunnel>,
    logs: List<String>,
    onStop: () -> Unit
) {
    val dotColor = when (state) {
        is FrpRunState.Running -> Color(0xFF4CAF50)
        is FrpRunState.Starting -> Color(0xFFFFB300)
        is FrpRunState.Failed -> MaterialTheme.colorScheme.error
        is FrpRunState.Stopped -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    val running = state is FrpRunState.Running || state is FrpRunState.Starting
    val lastLine = logs.lastOrNull { it.isNotBlank() }

    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = runStateText(state, tunnels),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (running) {
                    TextButton(onClick = onStop) {
                        Text(stringResource(R.string.frp_action_stop))
                    }
                }
            }

            val hint = when (state) {
                is FrpRunState.Failed -> state.message
                is FrpRunState.Stopped -> if (state.exitCode != 0) {
                    lastLine ?: stringResource(R.string.frp_status_stopped_hint)
                } else {
                    null
                }
                else -> null
            }
            hint?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun runStateText(state: FrpRunState, tunnels: List<FrpTunnel>): String {
    return when (state) {
        is FrpRunState.Idle -> stringResource(R.string.frp_status_idle)
        is FrpRunState.Starting -> stringResource(R.string.frp_status_starting)
        is FrpRunState.Running -> {
            val tunnel = tunnels.firstOrNull { it.id == state.tunnelId }
            val name = tunnel?.name?.takeIf { it.isNotBlank() }
                ?: tunnel?.let { "#${it.id}" }
                ?: "#${state.tunnelId}"
            stringResource(R.string.frp_status_running_tunnel, name)
        }
        is FrpRunState.Stopped -> stringResource(R.string.frp_status_stopped, state.exitCode)
        is FrpRunState.Failed -> stringResource(R.string.frp_status_failed, state.message)
    }
}

@Composable
private fun TunnelCard(
    tunnel: FrpTunnel,
    nodeName: String?,
    address: String?,
    running: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onCopy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = tunnel.name.ifBlank { "#${tunnel.id}" },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                when {
                    tunnel.isBanned -> StatusChip(
                        text = stringResource(R.string.frp_tunnel_banned),
                        color = MaterialTheme.colorScheme.error
                    )
                    running -> StatusChip(
                        text = stringResource(R.string.frp_tunnel_running_chip),
                        color = Color(0xFF4CAF50)
                    )
                }
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = address ?: stringResource(R.string.frp_address_unknown),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                color = if (address != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = buildString {
                    append("TCP")
                    append(" · ")
                    append(stringResource(R.string.frp_tunnel_local_port, tunnel.localPort))
                    if (!nodeName.isNullOrBlank()) {
                        append(" · ")
                        append(nodeName)
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (tunnel.isBanned && !tunnel.statusReason.isNullOrBlank()) {
                Text(
                    text = tunnel.statusReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (running) {
                    TextButton(onClick = onStop) {
                        Text(stringResource(R.string.frp_action_stop))
                    }
                } else {
                    TextButton(onClick = onStart, enabled = !tunnel.isBanned) {
                        Text(stringResource(R.string.frp_action_start))
                    }
                }
                TextButton(onClick = onCopy) {
                    Text(stringResource(R.string.frp_action_copy))
                }
                TextButton(onClick = onEdit) {
                    Text(stringResource(R.string.frp_action_edit))
                }
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.frp_action_delete))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
private fun LogsCard(
    logs: List<String>,
    onClear: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(stringResource(R.string.frp_logs_title))
                }
                TextButton(onClick = onClear) {
                    Text(stringResource(R.string.frp_logs_clear))
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    if (logs.isEmpty()) {
                        Text(
                            text = stringResource(R.string.frp_logs_empty),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val context = LocalContext.current
                        val copiedTip = stringResource(R.string.frp_copied)
                        logs.takeLast(60).forEach { line ->
                            //日志里会出现节点地址（frpc 输出形如 `start proxy success` + `节点:端口`），
                            //点一下就能把其中的地址复制走，不用手抄
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        copyText(context, extractAddress(line) ?: line)
                                        Toast.makeText(context, copiedTip, Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 1.dp),
                                text = line,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 电池优化：已允许时只留一行小字，未允许时才展示完整说明与按钮
 */
@Composable
private fun BatteryCard(refreshKey: Int = 0) {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }

    //每次回到前台 / 重新进入页面都重新读一次，避免"开了白名单但界面还是提示去开"
    LaunchedEffect(refreshKey) {
        allowed = isIgnoringBatteryOptimizations(context)
    }

    if (allowed) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF4CAF50)
            )
            Text(
                text = stringResource(R.string.frp_battery_ok),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    BackgroundCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.frp_battery_title),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(R.string.frp_battery_summary),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                modifier = Modifier.align(Alignment.End),
                onClick = { requestIgnoreBatteryOptimizations(context) }
            ) {
                Text(stringResource(R.string.frp_battery_action))
            }
        }
    }
}

/**
 * 新建 / 编辑隧道对话框。
 *
 * 28.0.1 起：类型固定 TCP（不再让用户选），本机端口自动检测（不再手填），
 * 节点只列当前账号等级可用的，保存前给出可读校验。
 */
@Composable
private fun TunnelDialog(
    tunnel: FrpTunnel?,
    nodes: Map<String, FrpNode>,
    groupLevel: Int,
    onDismiss: () -> Unit,
    onConfirm: (name: String, node: Int, localPort: Int, note: String) -> Unit
) {
    val defaultTunnelName = stringResource(R.string.frp_default_tunnel_name)
    var name by remember { mutableStateOf(tunnel?.name ?: defaultTunnelName) }
    var note by remember { mutableStateOf(tunnel?.note.orEmpty()) }
    var nodeId by remember { mutableStateOf(tunnel?.node ?: 0) }
    var nodeMenuExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    //端口：**永远是一个可以直接改的输入框**，默认 25565（Minecraft 局域网默认端口）。
    //用户可以直接把数字删掉手填，也可以点「重新识别」让启动器去读游戏日志。
    var portText by remember {
        mutableStateOf(
            tunnel?.localPort?.takeIf { it in 1..65535 }?.toString()
                ?: DEFAULT_LAN_PORT.toString()
        )
    }
    var detected by remember { mutableStateOf<List<Int>>(emptyList()) }
    var detectToken by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    //用户是否手动改过端口：改过之后就不再被自动识别覆盖
    var portTouched by remember { mutableStateOf(tunnel != null) }

    //端口自动检测：读 /proc/net/tcp（部分 ROM 允许），拿不到就读游戏日志
    LaunchedEffect(detectToken) {
        val ports = FrpManager.detectLanPorts()
        detected = ports
        if (!portTouched && ports.isNotEmpty()) {
            portText = ports.first().toString()
        }
    }

    //按账号等级过滤节点；过滤后为空时退回「所有可创建节点」，避免把用户彻底卡住
    val levelNodes = remember(nodes, groupLevel) {
        nodes.entries
            .filter { it.value.allowCreate && (groupLevel <= 0 || it.value.requiredLevel <= groupLevel) }
            .sortedBy { it.value.name }
    }
    val availableNodes = remember(nodes, levelNodes) {
        levelNodes.ifEmpty {
            nodes.entries.filter { it.value.allowCreate }.sortedBy { it.value.name }
        }
    }
    val showLevelWarning = levelNodes.isEmpty() && availableNodes.isNotEmpty()

    val selectedNodeName = availableNodes.firstOrNull { it.key == nodeId.toString() }?.value?.name
        ?: stringResource(R.string.frp_field_node)

    LaunchedEffect(availableNodes) {
        if (tunnel == null && nodeId == 0 && availableNodes.isNotEmpty()) {
            nodeId = availableNodes.first().key.toIntOrNull() ?: 0
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (tunnel == null) R.string.frp_create_title else R.string.frp_edit_title
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tunnel == null) {
                    OwnOutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = name,
                        onValueChange = {
                            //樱花不允许空格与中文：边输入边过滤，用户不会白填
                            name = it.replace(Regex("[^A-Za-z0-9_-]"), "-").take(32)
                            errorText = null
                        },
                        label = { Text(stringResource(R.string.frp_field_name)) },
                        singleLine = true
                    )
                    Text(
                        text = stringResource(R.string.frp_name_rule),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    //官方 /tunnel/edit 不接收 name：改名提交上去会被静默忽略，
                    //所以这里直接不给改，避免用户以为「改成功了」。
                    Text(
                        text = stringResource(R.string.frp_field_name) + "：" + tunnel.name,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(R.string.frp_edit_name_locked),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OwnOutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(stringResource(R.string.frp_field_note)) },
                        singleLine = true
                    )
                }

                if (tunnel == null) {
                    if (availableNodes.isEmpty()) {
                        Text(
                            text = stringResource(R.string.frp_no_nodes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (showLevelWarning) {
                        Text(
                            text = stringResource(R.string.frp_nodes_level_warning),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Box {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { nodeMenuExpanded = true }
                        ) {
                            Text(selectedNodeName)
                        }
                        DropdownMenu(
                            expanded = nodeMenuExpanded,
                            onDismissRequest = { nodeMenuExpanded = false }
                        ) {
                            availableNodes.forEach { (id, node) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            buildString {
                                                append(node.name)
                                                if (node.requiredLevel > 0) append(" · ").append(node.requiredLevel).append(" 级")
                                                //公开游戏服务器必须用「多线」节点（flag & 2048），标出来免得用户被误封
                                                if (node.allowPublicGame) append(" · 多线")
                                            }
                                        )
                                    },
                                    onClick = {
                                        nodeId = id.toIntOrNull() ?: 0
                                        nodeMenuExpanded = false
                                        errorText = null
                                    }
                                )
                            }
                        }
                    }
                }

                //本机端口：默认 25565，随时可以删掉手填；「重新识别」会用游戏日志再试一次
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = if (detected.isNotEmpty()) {
                            stringResource(R.string.frp_port_auto, detected.first())
                        } else {
                            stringResource(R.string.frp_port_default_hint)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = {
                        portTouched = false
                        detectToken++
                    }) {
                        Text(stringResource(R.string.frp_port_retry))
                    }
                }

                OwnOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = portText,
                    onValueChange = { input ->
                        portTouched = true
                        portText = input.filter { it.isDigit() }.take(5)
                        errorText = null
                    },
                    label = { Text(stringResource(R.string.frp_field_local_port)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                errorText?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    //端口就是输入框里的值：不管是自动识别填进去的还是用户手改的，
                    //都只看这一个来源，不会再出现「填了被旧值覆盖」的情况
                    val port = portText.toIntOrNull()
                    errorText = when {
                        name.isBlank() -> context.getString(R.string.frp_error_name_required)
                        port == null || port !in 1..65535 -> context.getString(R.string.frp_error_port_invalid)
                        tunnel == null && nodeId == 0 -> context.getString(R.string.frp_error_node_required)
                        else -> null
                    }
                    if (errorText == null) {
                        onConfirm(FrpManager.sanitizeTunnelName(name), nodeId, port!!, note.trim())
                    }
                }
            ) {
                Text(stringResource(R.string.frp_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.generic_cancel))
            }
        }
    )
}

/** 流量展示：`[今日消耗, 总剩余]`（字节）*/
private fun trafficText(user: FrpUser?): String? {
    val array = user?.traffic as? JsonArray ?: return null
    if (array.size < 2) return null
    val total = (array[1] as? JsonPrimitive)?.content?.toLongOrNull() ?: return null
    if (total <= 0) return null
    return formatBytes(total)
}

private fun formatBytes(bytes: Long): String {
    val gb = bytes / 1024.0 / 1024.0 / 1024.0
    return if (gb >= 1) String.format("%.1f GB", gb)
    else String.format("%.0f MB", bytes / 1024.0 / 1024.0)
}


/**
 * 从 frpc 输出里抽「朋友要用的那个地址」。
 *
 * 分两档，按优先级取：
 * 1. 樱花节点域名（`*.natfrp.io / .com / .net`、`*.natfrp.cloud` 等）—— 这是真正能连的公网地址；
 * 2. 其它 `host:port`，但**排除** `127.0.0.1` / `0.0.0.0` / `localhost` / `192.168.*` / `10.*`，
 *    否则容易把日志里的「本地监听端口」当成隧道地址发给朋友。
 *
 * 抽不到就返回 null，由调用方决定要不要复制整行。
 */
private const val DEFAULT_LAN_PORT = 25565

private val NODE_ADDRESS_REGEX = Regex("([A-Za-z0-9._-]+\\.natfrp\\.[a-z]{2,4}):(\\d{2,5})", RegexOption.IGNORE_CASE)
private val GENERIC_ADDRESS_REGEX = Regex("([A-Za-z0-9][A-Za-z0-9.-]*\\.[A-Za-z]{2,10}):(\\d{2,5})")

private val LOCAL_HOST_HINTS = listOf("127.", "0.0.0.0", "localhost", "192.168.", "10.", "172.16.")

private fun extractAddress(line: String): String? {
    NODE_ADDRESS_REGEX.find(line)?.let { return it.value }
    GENERIC_ADDRESS_REGEX.findAll(line).forEach { match ->
        val host = match.groupValues[1]
        if (LOCAL_HOST_HINTS.none { host.startsWith(it) || host == it }) {
            return match.value
        }
    }
    return null
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

private fun copyText(context: Context, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    manager?.setPrimaryClip(ClipData.newPlainText("SakuraFrp", text))
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val manager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
    return manager.isIgnoringBatteryOptimizations(context.packageName)
}

private fun requestIgnoreBatteryOptimizations(context: Context) {
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:${context.packageName}")
            )
        )
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }
}
