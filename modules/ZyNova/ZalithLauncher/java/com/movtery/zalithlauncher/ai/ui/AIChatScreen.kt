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

package com.movtery.zalithlauncher.ai.ui

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ai.AISettings
import com.movtery.zalithlauncher.ai.conversation.AIConversationMeta
import com.movtery.zalithlauncher.ai.model.AIMessage
import com.movtery.zalithlauncher.ai.model.AIToolResult
import com.movtery.zalithlauncher.ai.model.AIRole
import com.movtery.zalithlauncher.ai.provider.AIProviderType
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.components.SmallOutlinedEditField
import com.movtery.zalithlauncher.ui.components.markdown.ZyMarkdown
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.theme.backgroundColor
import com.movtery.zalithlauncher.ui.theme.onBackgroundColor
import com.movtery.zalithlauncher.viewmodel.AIChatViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

/**
 * AI 聊天界面（同时就是 Agent 界面）
 *
 * 聊天与 Agent 是**同一个入口**：
 * 用户可以先问「为什么进不去」，再直接说「帮我修」，
 * Agent 会接着上文继续调用工具处理，而不是重新要求用户手动操作。
 *
 * 左上角可以拉开**历史对话侧边栏**，之前的对话都会留在本机。
 */
@Composable
fun AIChatScreen(
    key: NormalNavKey.AIChat,
    backStackViewModel: ScreenBackStackViewModel,
    toAIConfig: () -> Unit = {},
    /** 真正启动游戏：由 MainScreen 走启动器现有的启动事件链路 */
    onLaunchGame: (Version) -> Unit = {},
) {
    val viewModel: AIChatViewModel = hiltViewModel(key = "zynova_ai_chat")

    val messages by viewModel.messages.collectAsStateWithLifecycle()


    /**
     * 只渲染「真的有东西可显示」的消息。
     *
     * AI 每调用一次工具都会产生一条只有 toolCalls、没有正文的助手消息：
     * 它不画任何东西，却仍然占一个列表项和一份间距 —— 这正是
     * 27.10.2 里「运行命令」行距参差不齐的原因。列表与滚动都统一用这个集合。
     */
    val visibleMessages = remember(messages) {
        messages.filter { message ->
            message.text.isNotBlank() ||
                    message.reasoning.isNotBlank() ||
                    message.toolResults.isNotEmpty() ||
                    message.error != null ||
                    message.streaming ||
                    message.interrupted
        }
    }
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val pendingConfirm by viewModel.pendingConfirm.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val currentId by viewModel.currentConversationId.collectAsStateWithLifecycle()

    // 把「启动游戏」注入给 Agent：和用户点启动走同一条链路
    LaunchedEffect(onLaunchGame) {
        viewModel.launchGame = { version ->
            onLaunchGame(version)
            true
        }
    }

    // 当前是否**真的**停在 AI 聊天屏幕上。
    // NavDisplay 在转场期间会把旧页面一起 compose，如果不加这个判断，
    // 用户切到别的页面时「操作确认」弹窗还会突然冒出来盖在别的界面上。
    val isCurrentScreen = backStackViewModel.mainScreen.currentKey is NormalNavKey.AIChat

    //草稿用 rememberSaveable：旋转/重组不丢已输入内容
    var input by rememberSaveable { mutableStateOf("") }
    var drawerOpen by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var deletingId by remember { mutableStateOf<String?>(null) }

    //切后台/离开对话页时主动落盘一次，避免「聊完直接杀进程」丢掉最后几条（议题 #54）
    val chatLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(chatLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                viewModel.persistNow()
            }
        }
        chatLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { chatLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 是否真的贴底：要求**最后一条完全可见**，而不是「最后一条只要露了个头」。
    // 用户往上翻时它会立刻变 false，自动跟随随之暂停（议题 #26）。
    val atBottom by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull() ?: return@derivedStateOf true
            last.index == info.totalItemsCount - 1 &&
                last.offset + last.size <= info.viewportEndOffset + 8
        }
    }

    // 刚进入页面 / 刚切换对话 / 刚发出消息：无条件回到底部（不受当前滚动位置影响）。
    // 单独用这个标记，避免用户翻历史时被「发送」以外的更新拽走。
    var scrollToBottomRequested by remember { mutableStateOf(false) }

    LaunchedEffect(isCurrentScreen) {
        if (isCurrentScreen) scrollToBottomRequested = true
    }

    // 新消息 / 流式输出 / 重新进入页面时同步滚动位置。
    // 用 scrollToItem（瞬时）而不是 animateScrollToItem —— 流式输出时每来一段做一次动画会又卡又晕。
    // ⚠️ scrollToItem(index) 只把「条目顶部」对齐到视口顶部；一条很长的回答会因此
    // 只露出开头。这里传一个足够大的 scrollOffset，让它一直滚到列表真正的末尾。
    LaunchedEffect(
        visibleMessages.size,
        messages.lastOrNull()?.id,
        messages.lastOrNull()?.text?.length,
        busy,
        isCurrentScreen,
        scrollToBottomRequested,
    ) {
        if (!isCurrentScreen || visibleMessages.isEmpty()) return@LaunchedEffect
        if (scrollToBottomRequested || atBottom) {
            scrollToBottomRequested = false
            listState.scrollToItem(visibleMessages.lastIndex, Int.MAX_VALUE)
        }
    }

    /** 用户主动发送消息：不管当前翻到哪，都回到最新位置 */
    fun send() {
        val text = input
        if (text.isBlank()) return
        input = ""
        scrollToBottomRequested = true
        viewModel.send(text)
    }

    BaseScreen(
        screenKey = key,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {

            Column(modifier = Modifier.fillMaxSize()) {

                // ── 顶部：侧边栏 + 模型信息 + 配置入口 ───────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { drawerOpen = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_menu),
                            contentDescription = stringResource(R.string.ai_conversations)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AIProviderType.DEEPSEEK.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = AISettings.model.state
                                .ifBlank { stringResource(R.string.ai_model_not_selected) },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = { showClearConfirm = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_autorenew),
                            contentDescription = stringResource(R.string.ai_clear)
                        )
                    }

                }

                // ── 消息列表 ─────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (messages.isEmpty()) {
                        EmptyHint(
                            modifier = Modifier.align(Alignment.Center),
                            hasKey = AISettings.hasKey(),
                            onOpenConfig = toAIConfig,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(visibleMessages, key = { it.id }) { message ->
                                MessageBubble(message)
                            }
                        }

                        // 往上翻看历史时给一个「回到底部」入口，点一下就恢复自动跟随
                        if (!atBottom) {
                            SmallFloatingActionButton(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp),
                                onClick = {
                                    scope.launch {
                                        if (visibleMessages.isNotEmpty()) {
                                            listState.animateScrollToItem(visibleMessages.lastIndex, Int.MAX_VALUE)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_downward),
                                    contentDescription = stringResource(R.string.ai_scroll_to_bottom)
                                )
                            }
                        }
                    }
                }

                // ── 输入区 ───────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    //⚠️ 这里必须用 placeholder 而不是 label：
                    //   SmallOutlinedEditField 的 label 是**固定显示在输入框上方的一行标题**，
                    //   拿它当提示语会一直挂在上面，用户一输入就变成「提示 + 内容」两行，很难受。
                    //   placeholder 只在该框为空时显示，输入后自动消失。
                    SmallOutlinedEditField(
                        modifier = Modifier.weight(1f),
                        value = input,
                        onValueChange = { input = it },
                        shape = RoundedCornerShape(24.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ai_input_hint),
                                style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        textStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                        singleLine = false,
                        //最多长到 5 行，再多就在框里滚动，避免输入框把聊天记录顶没
                        minLines = 1,
                        maxLines = 5,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (input.isNotBlank() && !busy) send()
                        }),
                    )
                    Spacer(Modifier.width(8.dp))
                    if (busy) {
                        IconButton(onClick = viewModel::stop) {
                            Icon(
                                painter = painterResource(R.drawable.ic_stop),
                                contentDescription = stringResource(R.string.ai_stop),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        IconButton(
                            enabled = input.isNotBlank(),
                            onClick = { send() }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_send),
                                contentDescription = stringResource(R.string.ai_send),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // ── 历史对话侧边栏（盖在内容上）──────────────────────────
            if (drawerOpen) {
                // 遮罩：点一下就关
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .pointerInput(Unit) { detectTapGestures { drawerOpen = false } }
                )
            }

            AnimatedVisibility(
                visible = drawerOpen,
                enter = slideInHorizontally { -it } + fadeIn(),
                exit = slideOutHorizontally { -it } + fadeOut(),
            ) {
                ConversationSidebar(
                    modifier = Modifier
                        .width(292.dp)
                        .fillMaxHeight(),
                    conversations = conversations,
                    currentId = currentId,
                    onNew = {
                        viewModel.newConversation()
                        drawerOpen = false
                    },
                    onOpen = { id ->
                        viewModel.openConversation(id)
                        drawerOpen = false
                    },
                    onDelete = { deletingId = it },
                    onClose = { drawerOpen = false },
                )
            }
        }
    }

    // ── 配置缺失提示 ──────────────────────────────────────────
    error?.let { text ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text(stringResource(R.string.ai_error_title)) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissError()
                    toAIConfig()
                }) { Text(stringResource(R.string.ai_config_title)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissError) {
                    Text(stringResource(R.string.generic_cancel))
                }
            }
        )
    }

    // ── 清空当前对话（二次确认，避免误触丢掉上下文）────────────
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(stringResource(R.string.ai_clear_confirm_title)) },
            text = { Text(stringResource(R.string.ai_clear_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    viewModel.clear()
                }) { Text(stringResource(R.string.ai_clear)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(stringResource(R.string.generic_cancel))
                }
            }
        )
    }

    // ── 删除历史对话确认 ──────────────────────────────────────
    deletingId?.let { id ->
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text(stringResource(R.string.ai_delete_conversation)) },
            text = { Text(stringResource(R.string.ai_delete_conversation_message)) },
            confirmButton = {
                TextButton(onClick = {
                    deletingId = null
                    viewModel.deleteConversation(id)
                }) {
                    Text(
                        text = stringResource(R.string.ai_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingId = null }) {
                    Text(stringResource(R.string.generic_cancel))
                }
            }
        )
    }

    // ── 「操作确认」模式的确认弹窗 ────────────────────────────
    // 只有在用户确实停留在本页面时才弹；否则等他们回来再弹（也可以直接点停止）
    pendingConfirm?.takeIf { isCurrentScreen }?.let { pending ->
        AlertDialog(
            onDismissRequest = { viewModel.resolveConfirm(false) },
            title = { Text(stringResource(R.string.ai_confirm_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.ai_confirm_message, pending.toolName))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = pending.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.resolveConfirm(true) }) {
                    Text(stringResource(R.string.ai_confirm_allow))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.resolveConfirm(false) }) {
                    Text(stringResource(R.string.ai_confirm_deny))
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────
//  历史对话侧边栏
// ─────────────────────────────────────────────────────────────────

@Composable
private fun ConversationSidebar(
    conversations: List<AIConversationMeta>,
    currentId: String?,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        modifier = modifier,
        shape = RectangleShape,
        color = backgroundColor(),
        contentColor = onBackgroundColor(),
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.ai_conversations),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.generic_cancel)
                    )
                }
            }

            // 新建对话
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onNew)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.ai_new_conversation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(6.dp))

            if (conversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.ai_no_conversations),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(conversations, key = { it.id }) { meta ->
                        ConversationRow(
                            meta = meta,
                            selected = meta.id == currentId,
                            onClick = { onOpen(meta.id) },
                            onDelete = { onDelete(meta.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(
    meta: AIConversationMeta,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val background = if (selected) MaterialTheme.colorScheme.primaryContainer
    else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(background)
            //⚠️ 整行不再挂 clickable：以前它会把垃圾桶的第一次点击吃掉，
            //用户体验成「删除要点两下」。现在只有文字区域可点开对话。
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onClick)
        ) {
            Text(
                text = meta.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = relativeTime(meta.updatedAt) +
                        if (meta.messageCount > 0) " · ${meta.messageCount}" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_delete_outlined),
                contentDescription = stringResource(R.string.ai_delete_conversation),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 相对时间（刚刚 / 5 分钟前 / 昨天 / 2026-09-30） */
private fun relativeTime(timestamp: Long): String =
    DateUtils.getRelativeTimeSpanString(
        timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_RELATIVE
    ).toString()

// ─────────────────────────────────────────────────────────────────
//  消息渲染
// ─────────────────────────────────────────────────────────────────

@Composable
private fun MessageBubble(message: AIMessage) {
    when (message.role) {
        AIRole.USER -> BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val bubbleMaxWidth = maxWidth * 0.82f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = bubbleMaxWidth)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    //可长按选字复制：以前整段是纯 Text，选不了也复制不了
                    SelectionContainer {
                        Text(
                            //密钥类内容「阅后即焚」：AI 已经收到了，界面只留打码后的版本
                            text = maskSecrets(message.text),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        AIRole.ASSISTANT -> Column(modifier = Modifier.fillMaxWidth()) {
            //思考过程：默认收起一行灰字，点开才看全文（参考 dsh Go 的折叠输出，只参考不照抄）
            if (message.reasoning.isNotBlank()) {
                ReasoningRow(message)
                if (message.text.isNotBlank()) Spacer(Modifier.height(6.dp))
            }
            if (message.text.isNotBlank()) {
                //AI 输出同样要能长按选字复制
                SelectionContainer {
                    ZyMarkdown(content = message.text)
                }
            }
            message.error?.let {
                Text(
                    modifier = Modifier.padding(top = 6.dp),
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (message.interrupted) {
                Text(
                    modifier = Modifier.padding(top = 6.dp),
                    text = stringResource(R.string.ai_stopped),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (message.streaming && message.text.isBlank() && message.reasoning.isBlank()) {
                ThinkingRow()
            }
        }

        AIRole.TOOL -> message.toolResults.forEach { result ->
            //27.10.2：不再把工具名 + 整段参数 + 返回值铺成一张大卡片。
            //只留一行「运行命令 · 模型写的概括」，点一下才展开原始输出，
            //这样一眼扫过去是「AI 做了什么」，而不是一屏日志。
            ToolCommandRow(result)
        }

        AIRole.SYSTEM -> Unit
    }
}

/**
 * 工具调用行（27.10.2 的 AI 界面基线）
 *
 * 视觉上刻意**没有卡片、没有渐变、没有边框**：一行灰字前缀 + 一行正文，
 * 与 Codex 的「运行命令 · xxx」保持一致，信息密度低、扫读成本低。
 *
 * - 运行中：前缀 + 小转圈
 * - 失败：整行用 error 色，一眼能看出来哪一步炸了
 * - 默认收起原始输出，点一下才展开（长输出不会把对话顶飞）
 */
@Composable
private fun ToolCommandRow(result: AIToolResult) {
    var expanded by rememberSaveable(result.toolCallId) { mutableStateOf(false) }
    val color = when {
        result.isError -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val prefixColor = if (result.isError) color.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.onSurfaceVariant
    val canExpand = !result.running && result.content.isNotBlank()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .heightIn(min = 22.dp)
                .clickable(enabled = canExpand) { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.ai_tool_run_command),
                style = MaterialTheme.typography.labelMedium,
                color = prefixColor
            )
            Text(
                text = " · ",
                style = MaterialTheme.typography.labelMedium,
                color = prefixColor
            )
            Text(
                modifier = Modifier.weight(1f),
                text = result.summary.ifBlank { humanizeToolName(result.name) },
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                maxLines = if (expanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )
            if (result.running) {
                Spacer(Modifier.width(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.5.dp
                )
            }
        }

        if (expanded && canExpand) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                text = result.content.take(4000),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 工具名兜底展示：`get_device_info` → `get device info` */
private fun humanizeToolName(name: String): String = name.replace('_', ' ')

/**
 * 思考过程行：默认收起，只占一行；点按展开/收起全文。
 * 判据：渐进披露（Rauch）+ 层级靠关系不靠装饰（设计系统）——
 * 思考是次级信息，灰字小字号，不抢正文；触控高度至少 44dp（Norman）。
 */
@Composable
private fun ReasoningRow(message: AIMessage) {
    var expanded by rememberSaveable(message.id) { mutableStateOf(false) }
    val thinking = message.streaming && message.text.isBlank()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .heightIn(min = 44.dp)
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (thinking) {
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(
                    if (thinking) R.string.ai_thinking else R.string.ai_reasoning_title
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                painter = painterResource(
                    if (expanded) R.drawable.ic_keyboard_arrow_up
                    else R.drawable.ic_keyboard_arrow_down
                ),
                contentDescription = stringResource(
                    if (expanded) R.string.ai_reasoning_collapse else R.string.ai_reasoning_expand
                ),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        if (expanded) {
            SelectionContainer {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    text = message.reasoning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ThinkingRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            stringResource(R.string.ai_thinking),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyHint(
    modifier: Modifier = Modifier,
    hasKey: Boolean,
    onOpenConfig: () -> Unit,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.ai_welcome),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(
                if (hasKey) R.string.ai_welcome_hint else R.string.ai_welcome_need_key
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!hasKey) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onOpenConfig) {
                Text(stringResource(R.string.ai_config_title))
            }
        }
    }
}

/** 把疑似密钥的片段打码，避免在对话里明文长期停留 */
private val SECRET_REGEX = Regex(
    "(sk-[A-Za-z0-9]{10,}|ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|[A-Fa-f0-9]{32,})"
)

private fun maskSecrets(text: String): String =
    if (!SECRET_REGEX.containsMatchIn(text)) text
    else SECRET_REGEX.replace(text) { m ->
        val v = m.value
        v.take(3) + "••••" + v.takeLast(2) + "（🔒 已隐藏）"
    }
