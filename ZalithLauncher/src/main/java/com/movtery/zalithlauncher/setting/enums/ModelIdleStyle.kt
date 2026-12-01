package com.movtery.zalithlauncher.setting.enums

import androidx.annotation.StringRes
import com.movtery.petlib.PetAnimation
import com.movtery.zalithlauncher.R

/** 主页玩家模型的待机动画 */
enum class ModelIdleStyle(@StringRes val nameRes: Int, val animation: PetAnimation) {
    CLASSIC(R.string.model_idle_classic, PetAnimation.Idle),
    BREATHING(R.string.model_idle_breathing, PetAnimation.Breathing)
}
