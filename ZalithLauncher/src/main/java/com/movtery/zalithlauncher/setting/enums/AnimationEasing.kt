package com.movtery.zalithlauncher.setting.enums

import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.EaseOutElastic
import androidx.compose.animation.core.Easing
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.utils.animation.EnterTranslateEasing

/**
 * 界面进场动画的缓动方式
 */
enum class AnimationEasing(val nameRes: Int, val easing: Easing) {
    DEFAULT(R.string.animation_easing_default, EnterTranslateEasing),
    BACK(R.string.animation_easing_back, EaseOutBack),
    BOUNCE(R.string.animation_easing_bounce, EaseOutBounce),
    ELASTIC(R.string.animation_easing_elastic, EaseOutElastic),
    EASE_IN(R.string.animation_easing_in, EaseIn),
    EASE_OUT(R.string.animation_easing_out, EaseOut),
    EASE_IN_OUT(R.string.animation_easing_in_out, EaseInOut)
}
