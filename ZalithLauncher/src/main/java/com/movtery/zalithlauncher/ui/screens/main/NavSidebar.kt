/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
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

package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.guide.guideNode
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

private enum class NavEntry(val labelRes: Int, val iconRes: Int) {
    PLAY(R.string.nav_play, R.drawable.ic_play_arrow_filled),
    MODS(R.string.download_category_mod, R.drawable.ic_extension_outlined),
    RESOURCE_PACKS(R.string.download_category_resource_pack, R.drawable.ic_image_outlined),
    SHADERS(R.string.download_category_shaders, R.drawable.ic_lightbulb),
    INSTALLED(R.string.nav_installed, R.drawable.ic_folder_outlined),
    SETTINGS(R.string.generic_setting, R.drawable.ic_settings_filled),
    SKINS(R.string.nav_skins, R.drawable.ic_checkroom)
}

/** 左侧主导航；进入自带侧栏的页面（下载、设置等）时收起为图标 */
@Composable
fun NavSidebar(
    screenBackStackModel: ScreenBackStackViewModel,
    toMainScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = screenBackStackModel.mainScreen.currentKey
    val download = screenBackStackModel.downloadScreen.currentKey
    val selected = when (current) {
        null, NormalNavKey.LauncherMain -> NavEntry.PLAY
        is NormalNavKey.AccountManager -> NavEntry.SKINS
        NormalNavKey.VersionsManager -> NavEntry.INSTALLED
        is NestedNavKey.Settings -> NavEntry.SETTINGS
        is NestedNavKey.Download -> when (download) {
            is NestedNavKey.DownloadMod -> NavEntry.MODS
            is NestedNavKey.DownloadResourcePack -> NavEntry.RESOURCE_PACKS
            is NestedNavKey.DownloadShaders -> NavEntry.SHADERS
            else -> null
        }
        else -> null
    }
    val expanded = selected == NavEntry.PLAY || selected == NavEntry.SKINS || selected == NavEntry.INSTALLED

    //切换主导航时移除其他主页面，避免返回栈层层叠加
    val open: (NavEntry) -> Unit = { entry ->
        val removes = screenBackStackModel.clearBeforeNavKeys +
                listOf(NormalNavKey.VersionsManager::class, NormalNavKey.AccountManager::class)
        when (entry) {
            NavEntry.PLAY -> toMainScreen()
            NavEntry.MODS -> screenBackStackModel.navigateToDownload(screenBackStackModel.downloadModScreen)
            NavEntry.RESOURCE_PACKS -> screenBackStackModel.navigateToDownload(screenBackStackModel.downloadResourcePackScreen)
            NavEntry.SHADERS -> screenBackStackModel.navigateToDownload(screenBackStackModel.downloadShadersScreen)
            NavEntry.INSTALLED -> screenBackStackModel.mainScreen.removeAndNavigateTo(removes, NormalNavKey.VersionsManager)
            NavEntry.SETTINGS -> screenBackStackModel.mainScreen.removeAndNavigateTo(removes, screenBackStackModel.settingsScreen)
            NavEntry.SKINS -> screenBackStackModel.mainScreen.removeAndNavigateTo(removes, NormalNavKey.AccountManager())
        }
    }

    Column(
        modifier = modifier
            .animateContentSize()
            .width(if (expanded) 156.dp else 56.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        NavEntry.entries.forEach { entry ->
            val isSelected = entry == selected
            val label = stringResource(entry.labelRes)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { if (!isSelected) open(entry) },
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(entry.iconRes),
                        contentDescription = if (expanded) null else label
                    )
                    if (expanded) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/** 顶栏的当前账号入口 */
@Composable
fun AccountChip(onClick: () -> Unit) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    Surface(
        modifier = Modifier.guideNode(key = GuideKeys.Main.Step.Account, holeShape = CircleShape),
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val current = account
            if (current != null) {
                PlayerFace(account = current, avatarSize = 24.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = current.username, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            } else {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.account_add_new_account)
                )
            }
        }
    }
}
