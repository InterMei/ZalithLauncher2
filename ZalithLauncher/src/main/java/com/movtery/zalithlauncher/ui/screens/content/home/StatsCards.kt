/*
 * Layout inspired by ZalithLauncher2Plus (https://github.com/Star1xr/ZalithLauncher2Plus), GPL-3.0
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.foundation.background
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.PlayTimeRepository
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.utils.file.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile

private fun hours(ms: Long) = "%.1f".format(ms / 3_600_000.0)

/** 主页统计区：游戏时长、更新日志、最近一次游戏日志、最近截图 */
@Composable
fun StatsCards() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StatsRow()
        ScreenshotsCard()
    }
}

@Composable
private fun StatsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlayTimeCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChangelogCard()
            LastLogCard()
        }
    }
}

@Composable
private fun PlayTimeCard(modifier: Modifier = Modifier) {
    val days = remember { PlayTimeRepository.lastDays(7) }
    val times = remember(days) { days.map(PlayTimeRepository::getPlayTime) }
    val max = times.max().coerceAtLeast(1L)

    BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.home_stats_today, hours(times.last())),
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.zip(times).forEach { (day, time) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = hours(time), style = MaterialTheme.typography.labelSmall)
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((4 + 56 * time / max).toInt().dp)
                                .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraSmall)
                        )
                        //MM-dd
                        Text(text = day.substring(5), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Text(
                text = stringResource(R.string.home_stats_play_time),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun ChangelogCard() {
    BackgroundCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_changelog_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.home_changelog_content),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** 只读取日志末尾，避免把整个大日志载入内存 */
private fun readTail(file: File, bytes: Int = 1024): String = runCatching {
    RandomAccessFile(file, "r").use { input ->
        val start = (input.length() - bytes).coerceAtLeast(0)
        val buffer = ByteArray((input.length() - start).toInt())
        input.seek(start)
        input.readFully(buffer)
        String(buffer).trim().lines().takeLast(5).joinToString("\n")
    }
}.getOrDefault("")

@Composable
private fun LastLogCard() {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val log by produceState<Pair<File, String>?>(null, version) {
        value = withContext(Dispatchers.IO) {
            version?.getLatestLog()?.takeIf { it.exists() }?.let { it to readTail(it) }
        }
    }

    BackgroundCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        enabled = log != null,
        onClick = { log?.let { shareFile(context, it.first) } }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_last_log),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = log?.second ?: stringResource(R.string.home_last_log_none),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 按修改时间取最新的截图 */
internal fun latestScreenshots(dir: File, count: Int): List<File> =
    dir.listFiles { file -> file.isFile && file.extension.equals("png", ignoreCase = true) }
        ?.sortedByDescending { it.lastModified() }
        ?.take(count)
        .orEmpty()

@Composable
private fun ScreenshotsCard() {
    val context = LocalContext.current
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val shots by produceState(emptyList<File>(), version) {
        value = withContext(Dispatchers.IO) {
            version?.let { latestScreenshots(File(it.getGameDir(), "screenshots"), 6) }.orEmpty()
        }
    }

    BackgroundCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.home_screenshots),
                style = MaterialTheme.typography.titleMedium
            )
            if (shots.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_screenshots_none),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            shots.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { shot ->
                        AsyncImage(
                            model = shot,
                            contentDescription = shot.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { shareFile(context, shot) }
                        )
                    }
                    //不足一行时占位，保持缩略图大小一致
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
