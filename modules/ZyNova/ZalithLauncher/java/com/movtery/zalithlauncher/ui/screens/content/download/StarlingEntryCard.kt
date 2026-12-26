/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 下载页 Starling 入口卡片（与 26.3 版本放在一起）
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 *
 * 界面原生适配 ZyNova：与版本条目同款玻璃卡片、圆角与主题色，
 * 不套 Starling 自己的界面。Starling 已真内置（arm64-v8a 分包），
 * 点按直接在 ZyNova 内启动，不二次安装；存档、模组、键位与触控
 * 是它独立的一套，微软账号启动前自动同步。
 */
package com.movtery.zalithlauncher.ui.screens.content.download

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.AllSettings
import com.movtery.zalithlauncher.starling.StarlingLauncher
import com.movtery.zalithlauncher.ui.components.LittleTextLabel
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 下载游戏版本列表顶部的 Starling 卡片，与 Minecraft 26.3 等版本
 * 条目放在一起：
 * - 本包真内置（arm64-v8a 分包）：点按直接在 ZyNova 内启动；
 * - 本包未内置（通用包与其它架构）：点按打开官方仓库下载页。
 */
@Composable
fun StarlingEntryCard(
    modifier: Modifier = Modifier,
    openLink: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val builtIn = remember { StarlingLauncher.isBuiltIn(context) }

    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }

    val shape = MaterialTheme.shapes.large
    val color = cardColor(true)
    val blur = AllSettings.backgroundBlur.state

    Surface(
        modifier = modifier.graphicsLayer(scaleY = scale.value, scaleX = scale.value),
        onClick = {
            if (busy) return@Surface
            if (!builtIn) {
                openLink(StarlingLauncher.REPO_URL + "/releases/latest")
            } else {
                busy = true
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        StarlingLauncher.launch(context)
                    }
                    busy = false
                    if (!ok) {
                        Toast.makeText(
                            context,
                            R.string.starling_launch_failed,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        },
        shape = shape,
        color = color,
        contentColor = onCardColor()
    ) {
        Row(
            modifier = Modifier
                .clip(shape = shape)
                .backgroundGlass(blur, color, true)
                .padding(all = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(32.dp),
                painter = painterResource(R.drawable.ic_rocket_launch_filled),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.starling_title,
                            StarlingLauncher.MINECRAFT_VERSION
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                    LittleTextLabel(
                        text = stringResource(R.string.starling_badge)
                    )
                }

                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = stringResource(R.string.starling_summary),
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = when {
                        busy -> stringResource(R.string.starling_preparing)
                        builtIn -> stringResource(
                            R.string.starling_state_embedded,
                            StarlingLauncher.VERSION
                        )
                        else -> stringResource(R.string.starling_state_not_embedded)
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }

            IconButton(
                modifier = Modifier.size(32.dp),
                onClick = { openLink(StarlingLauncher.REPO_URL) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_link),
                    contentDescription = "Starling"
                )
            }
        }
    }
}
