package com.movtery.zalithlauncher.ui.screens.game.elements.log_parser

enum class LineLevel { NORMAL, WARN, ERROR }

private val LEVEL = Regex("""[\[/](WARN|ERROR|FATAL)]""")
//时间戳与「[线程/等级]」前缀
private val PREFIX = Regex("""^(\[\d{2}:\d{2}:\d{2}]\s*)?(\[([^\]]*/)?(INFO|WARN|ERROR|DEBUG|FATAL|TRACE)])?:?\s*""")

fun lineLevel(line: String): LineLevel = when (LEVEL.find(line)?.groupValues?.get(1)) {
    null -> LineLevel.NORMAL
    "WARN" -> LineLevel.WARN
    else -> LineLevel.ERROR
}

/** 去掉前缀，让小卡片只显示日志正文 */
fun tidyLogLine(line: String): String = line.replaceFirst(PREFIX, "").ifBlank { line }
