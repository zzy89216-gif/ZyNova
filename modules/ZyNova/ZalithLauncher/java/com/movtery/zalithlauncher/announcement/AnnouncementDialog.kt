/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher
 * Copyright (C) 2026 ZyNova Contributors
 *
 * ZyNova is licensed under GPL-3.0 with Additional Terms under Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.announcement

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R

/**
 * 公告弹窗宿主：挂在主界面最上层。启动后异步拉取（不阻塞首屏），
 * 有公告才显示。用户明确要求点空白处直接退出：弹窗外空白区域
 * 点击关闭，返回键同样关闭；always 只关本次，once 等同忽略记已读。
 * 正文只渲染纯文本段落，不执行 HTML/脚本；链接按钮只许 https
 * （管理器解析时已校验）。
 */
@Composable
fun AnnouncementHost() {
    val context = LocalContext.current
    val announcement by AnnouncementManager.current
        .collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        AnnouncementManager.refreshAsync(context)
    }

    val current = announcement ?: return
    val uriHandler = LocalUriHandler.current
    val dismiss = { AnnouncementManager.dismiss(context) }

    BackHandler(onBack = dismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            //弹窗外空白区域点击直接退出
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = dismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                //卡片内点击不穿透到空白关闭
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    //纯文本段落：按空行/换行分段，不渲染 HTML
                    current.body.split("\n").forEach { paragraph ->
                        if (paragraph.isNotBlank()) {
                            Text(
                                text = paragraph.trim(),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (current.buttonUrl != null) {
                    Button(
                        onClick = {
                            runCatching { uriHandler.openUri(current.buttonUrl) }
                            dismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            current.buttonText
                                ?: stringResource(R.string.announcement_open_link)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (current.isAlways) {
                        TextButton(onClick = dismiss) {
                            Text(stringResource(R.string.announcement_close))
                        }
                    } else {
                        TextButton(onClick = dismiss) {
                            Text(stringResource(R.string.announcement_ignore))
                        }
                        TextButton(onClick = dismiss) {
                            Text(stringResource(R.string.announcement_know))
                        }
                    }
                }
            }
        }
    }
}
