/*
 * Adapted from ZalithLauncher2Plus (https://github.com/Star1xr/ZalithLauncher2Plus), GPL-3.0
 */

package com.movtery.zalithlauncher.game.version.installed

import com.movtery.zalithlauncher.setting.launcherMMKV
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** 按天记录游戏时长 */
object PlayTimeRepository {
    private fun dayFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun key(day: String) = "pt_day_$day"

    /** 包括今天在内的最近 [count] 天，从旧到新 */
    fun lastDays(count: Int, now: Date = Date()): List<String> {
        val format = dayFormat()
        return (count - 1 downTo 0).map { back ->
            val calendar = Calendar.getInstance().apply {
                time = now
                add(Calendar.DAY_OF_YEAR, -back)
            }
            format.format(calendar.time)
        }
    }

    fun getPlayTime(day: String): Long = launcherMMKV().getLong(key(day), 0L)

    //shortcut: 跨零点的会话全部计入结束当天；需要精确统计时再拆分
    fun record(durationMs: Long) {
        if (durationMs <= 0) return
        val day = dayFormat().format(Date())
        launcherMMKV().putLong(key(day), getPlayTime(day) + durationMs).apply()
    }
}
