/*
 * Layout inspired by ZalithLauncher2Plus (https://github.com/Star1xr/ZalithLauncher2Plus), GPL-3.0
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import com.movtery.zalithlauncher.ui.screens.content.elements.MemoryPreview
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.game.renderer.Renderers
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.background
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import com.movtery.zalithlauncher.game.version.installed.Version
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.BuildKeys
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

/** 最近一次游戏的帧率，由游戏进程写入 */
const val LAST_GAME_FPS_KEY = "last_game_fps"

/** 回到主页时让卡片重新读取数据 */
@Composable
private fun rememberResumeCount(): Int {
    var count by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        count++
        onPauseOrDispose { }
    }
    return count
}

/** 主页内容区的启动按钮行，由主页屏幕提供 */
val LocalHomePlayRow = staticCompositionLocalOf<@Composable () -> Unit> { {} }

private enum class HomeTab(val titleRes: Int) {
    OVERVIEW(R.string.home_tab_overview),
    STATS(R.string.home_tab_stats),
    LOG(R.string.home_last_log)
}

/** 主页：版本信息大卡片，下方是启动按钮行 */
@Composable
fun HomeHero(modifier: Modifier = Modifier) {
    val resumed = rememberResumeCount()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val renderer = rememberRendererName(version, resumed)
    var tab by rememberSaveable { mutableStateOf(HomeTab.OVERVIEW) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BackgroundCard(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = version?.getVersionName() ?: BuildKeys.LAUNCHER_NAME,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        version?.takeIf { it.isValid() }?.getVersionSummary(),
                        renderer
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HomeTab.entries.forEach { entry ->
                        FilterChip(
                            selected = tab == entry,
                            onClick = { tab = entry },
                            label = { Text(text = stringResource(entry.titleRes), maxLines = 1) },
                            shape = CircleShape
                        )
                    }
                }
                val panel = Modifier.fillMaxWidth().weight(1f)
                when (tab) {
                    HomeTab.OVERVIEW -> Row(modifier = panel, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScreenshotsCard(modifier = Modifier.weight(1.4f).fillMaxHeight())
                        ChangelogCard(modifier = Modifier.weight(1f).fillMaxHeight())
                    }
                    HomeTab.STATS -> Row(modifier = panel, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlayTimeCard(modifier = Modifier.weight(1f).fillMaxHeight())
                        RendererCard(modifier = Modifier.weight(1f).fillMaxHeight())
                        RamCard(modifier = Modifier.weight(1f).fillMaxHeight())
                    }
                    HomeTab.LOG -> LastLogCard(modifier = panel)
                }
            }
        }
        LocalHomePlayRow.current()
    }
}

/** 与启动时一致：找不到所选渲染器时回落到第一个 */
@Composable
private fun rememberRendererName(version: Version?, resumed: Int): String? = remember(version, resumed) {
    Renderers.init()
    val id = version?.getRenderer()
    val renderers = Renderers.getRenderers()
    (renderers.find { it.getUniqueIdentifier() == id } ?: renderers.firstOrNull())?.getRendererName()
}

/** 紧凑卡片：标题 + 内容，超出部分裁掉 */
@Composable
private fun StatCard(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val body: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            content()
        }
    }
    //不可点击的卡片不能用禁用态代替，否则文字会变淡
    if (onClick == null) {
        BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.large, content = body)
    } else {
        BackgroundCard(modifier = modifier, shape = MaterialTheme.shapes.large, onClick = onClick, content = body)
    }
}

@Composable
private fun PlayTimeCard(modifier: Modifier = Modifier) {
    val resumed = rememberResumeCount()
    val days = remember(resumed) { PlayTimeRepository.lastDays(7) }
    val times = remember(days, resumed) { days.map(PlayTimeRepository::getPlayTime) }
    val max = times.max().coerceAtLeast(1L)

    StatCard(title = stringResource(R.string.home_stats_today, hours(times.last())), modifier = modifier) {
        //柱状图占用剩余高度
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            days.zip(times).forEach { (day, time) ->
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .fillMaxHeight((time.toFloat() / max).coerceAtLeast(0.05f))
                                .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraSmall)
                        )
                    }
                    //只显示日期
                    Text(text = day.substring(8), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun RendererCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resumed = rememberResumeCount()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()

    val renderer = rememberRendererName(version, resumed)
    val allocated = remember(version, resumed) { version?.getRamAllocation(context) }
    val fps = remember(resumed) { launcherMMKV().getInt(LAST_GAME_FPS_KEY, 0) }

    StatCard(title = renderer ?: "-", modifier = modifier) {
        Text(
            text = stringResource(R.string.home_last_fps, if (fps > 0) fps.toString() else "-"),
            style = MaterialTheme.typography.labelMedium
        )
        allocated?.let {
            Text(
                text = stringResource(R.string.home_game_ram, it),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** 设备内存占用 */
@Composable
private fun RamCard(modifier: Modifier = Modifier) {
    StatCard(title = "RAM", modifier = modifier) {
        MemoryPreview(
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.labelSmall,
            usedText = { used, total -> "${used.toInt()}/${total.toInt()}MB" }
        )
    }
}

@Composable
private fun ChangelogCard(modifier: Modifier = Modifier) {
    StatCard(title = stringResource(R.string.home_changelog_title), modifier = modifier) {
        Text(
            text = stringResource(R.string.home_changelog_content),
            style = MaterialTheme.typography.labelSmall,
            overflow = TextOverflow.Ellipsis
        )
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
private fun LastLogCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resumed = rememberResumeCount()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val log by produceState<Pair<File, String>?>(null, version, resumed) {
        value = withContext(Dispatchers.IO) {
            version?.getLatestLog()?.takeIf { it.exists() }?.let { it to readTail(it) }
        }
    }

    StatCard(
        title = stringResource(R.string.home_last_log),
        modifier = modifier,
        onClick = log?.let { { shareFile(context, it.first) } }
    ) {
        Text(
            text = log?.second ?: stringResource(R.string.home_last_log_none),
            style = MaterialTheme.typography.labelSmall,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** 按修改时间取最新的截图 */
internal fun latestScreenshots(dir: File, count: Int): List<File> =
    dir.listFiles { file -> file.isFile && file.extension.equals("png", ignoreCase = true) }
        ?.sortedByDescending { it.lastModified() }
        ?.take(count)
        .orEmpty()

@Composable
private fun ScreenshotsCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resumed = rememberResumeCount()
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val shots by produceState(emptyList<File>(), version, resumed) {
        value = withContext(Dispatchers.IO) {
            version?.let { latestScreenshots(File(it.getGameDir(), "screenshots"), 3) }.orEmpty()
        }
    }

    StatCard(title = stringResource(R.string.home_screenshots), modifier = modifier) {
        if (shots.isEmpty()) {
            Text(
                text = stringResource(R.string.home_screenshots_none),
                style = MaterialTheme.typography.labelSmall
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                shots.forEach { shot ->
                    AsyncImage(
                        model = shot,
                        contentDescription = shot.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { shareFile(context, shot) }
                    )
                }
                //不足三张时占位，保持缩略图大小一致
                repeat(3 - shots.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
