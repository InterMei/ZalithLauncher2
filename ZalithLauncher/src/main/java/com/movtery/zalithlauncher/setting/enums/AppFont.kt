package com.movtery.zalithlauncher.setting.enums

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.movtery.zalithlauncher.R

/**
 * 启动器界面字体
 */
enum class AppFont(val nameRes: Int, val family: FontFamily) {
    DEFAULT(R.string.app_font_default, FontFamily.Default),
    /** Monocraft (SIL OFL 1.1)，见 assets/licenses */
    MINECRAFT(R.string.app_font_minecraft, FontFamily(Font(R.font.monocraft))),
    SERIF(R.string.app_font_serif, FontFamily.Serif),
    MONOSPACE(R.string.app_font_monospace, FontFamily.Monospace),
    CURSIVE(R.string.app_font_cursive, FontFamily.Cursive)
}
