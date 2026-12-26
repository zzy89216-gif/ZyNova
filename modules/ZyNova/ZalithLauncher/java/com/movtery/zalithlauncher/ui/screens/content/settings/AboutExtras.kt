/*
 * Provenance: ZyNova （原创新增）
 * Source: original ZyNova material, no upstream counterpart.
 * Copyright: ZyNova contributors.
 * License: GPL-3.0 with Additional Terms 1-6 under GPLv3 Section 7
 * (see LICENSE and NOTICE; trademark reserved, see TRADEMARK.md).
 */
/*
 * ZyNova Launcher — 关于页：联系与关注
 * GPL-3.0 with Additional Terms under Section 7 (see LICENSE)
 */
package com.movtery.zalithlauncher.ui.screens.content.settings

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.CardTitleLayout
import com.movtery.zalithlauncher.ui.components.GlassSurface
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor

/**
 * 「联系与关注」分组：官方 X + 项目公开邮箱。
 *
 * 交互约定（议题 #50）：
 * - 点按：X 打开浏览器；邮箱调起邮件 App，没有邮件 App 时退回复制；
 * - 长按：复制到剪贴板并 Toast 提示（每一项都支持）。
 *
 * ⚠️ 项目公开邮箱只保留一个（议题 #67：移除国内特供的 163 邮箱，统一到唯一项目邮箱），
 * 不要再加回「按生态分邮箱」的双入口。
 */
@Composable
fun ContactSection(
    modifier: Modifier = Modifier,
    openLink: (String) -> Unit
) {
    val context = LocalContext.current
    val xUrl = "https://x.com/ZyNovaProject"
    val mailProject = "ZyNovaLauncher@outlook.com"

    SettingsCard(
        modifier = modifier,
        position = CardPosition.Single
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CardTitleLayout {
                Text(
                    modifier = Modifier.padding(all = 16.dp),
                    text = stringResource(R.string.about_contact_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ContactItem(
                    icon = painterResource(R.drawable.ic_public),
                    title = stringResource(R.string.about_contact_x),
                    value = "@ZyNovaProject",
                    onClick = { openLink(xUrl) },
                    onLongClick = { copyToClipboard(context, xUrl) }
                )
                ContactItem(
                    icon = painterResource(R.drawable.ic_link),
                    title = stringResource(R.string.about_contact_email),
                    value = mailProject,
                    onClick = { openMail(context, mailProject) },
                    onLongClick = { copyToClipboard(context, mailProject) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContactItem(
    icon: Painter,
    title: String,
    value: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        color = itemColor(),
        contentColor = onItemColor(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp)),
                painter = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = value,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.width(4.dp))
        }
    }
}

/** 调起邮件 App；没有可用 App 时退回复制（议题 #50 的降级要求） */
private fun openMail(context: Context, address: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        copyToClipboard(context, address)
    } catch (_: SecurityException) {
        copyToClipboard(context, address)
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    manager?.setPrimaryClip(ClipData.newPlainText("ZyNova", text))
    Toast.makeText(context, R.string.about_contact_copied, Toast.LENGTH_SHORT).show()
}

/**
 * 「Starling（第三方）」致谢与合规声明：基于 Starling、链回原仓库、
 * 免费无广告口径。下载页入口只负责启动，剩下的全是它独立的一套。
 */
@Composable
fun StarlingCreditSection(
    modifier: Modifier = Modifier,
    openLink: (String) -> Unit
) {
    SettingsCard(
        modifier = modifier,
        position = CardPosition.Single
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CardTitleLayout {
                Text(
                    modifier = Modifier.padding(all = 16.dp),
                    text = stringResource(R.string.about_starling_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    modifier = Modifier.alpha(0.8f),
                    text = stringResource(R.string.about_starling_text),
                    style = MaterialTheme.typography.bodySmall
                )
                ContactItem(
                    icon = painterResource(R.drawable.ic_link),
                    title = "Starling",
                    value = "github.com/starling-client/starling",
                    onClick = { openLink("https://github.com/starling-client/starling") },
                    onLongClick = { openLink("https://github.com/starling-client/starling") }
                )
            }
        }
    }
}
