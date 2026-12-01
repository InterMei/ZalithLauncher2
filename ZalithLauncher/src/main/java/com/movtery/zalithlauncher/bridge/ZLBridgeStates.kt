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

package com.movtery.zalithlauncher.bridge

import com.movtery.inputmap.keycodes.OPEN_CHAT
import com.movtery.inputmap.keycodes.OPEN_CHAT_VALUE
import com.movtery.zalithlauncher.game.keycodes.mapToKeycode
import androidx.compose.ui.input.pointer.PointerIcon
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.view.PointerIcon as NativePointerIcon

object ZLBridgeStates {

    private val _cursorMode = MutableStateFlow(CURSOR_ENABLED)
    /** 状态：指针模式（启用、禁用） */
    val cursorMode = _cursorMode.asStateFlow()

    /**
     * 变更指针模式
     */
    @JvmStatic
    fun changeCursorMode(mode: Int) {
        require(mode in 0..1)
        this._cursorMode.update { mode }
        //重新抓取指针说明聊天栏已经关闭
        if (mode == CURSOR_DISABLED) _chatOpen.value = false
    }

    private val _chatOpen = MutableStateFlow(false)
    /** 状态：聊天栏是否由聊天键或指令键打开 */
    val chatOpen = _chatOpen.asStateFlow()

    /**
     * 记录游戏内按下的按键，只有抓取指针时按下聊天键或指令键才算打开聊天栏
     */
    @JvmStatic
    fun onKeyDown(keycode: Int) {
        if (_cursorMode.value != CURSOR_DISABLED) return
        onKeyDown(
            keycode,
            listOfNotNull(
                mapToKeycode(OPEN_CHAT, OPEN_CHAT_VALUE),
                mapToKeycode("key_key.command", "key.keyboard.slash")
            )
        )
    }

    internal fun onKeyDown(keycode: Int, chatKeys: List<Int>) {
        if (_cursorMode.value == CURSOR_DISABLED) _chatOpen.value = keycode in chatKeys
    }

    private val _cursorShape = MutableStateFlow(CursorShape.Arrow)
    /** 状态：指针形状 */
    val cursorShape = _cursorShape.asStateFlow()

    /**
     * 变更指针形状
     */
    @JvmStatic
    fun changeCursorShape(shape: CursorShape) {
        _cursorShape.update { shape }
    }

    @JvmStatic
    private val _windowChangeKey = MutableStateFlow(false)
    /** 状态：窗口变更刷新key */
    val windowChangeKey = _windowChangeKey.asStateFlow()

    fun onWindowChange() {
        this._windowChangeKey.update { old -> old.not() }
    }
}

/** 指针:启用 */
const val CURSOR_ENABLED = 1
/** 指针:禁用 */
const val CURSOR_DISABLED = 0

/**
 * 指针形状（目前仅支持箭头、输入、手型）
 */
enum class CursorShape(
    val composeIcon: PointerIcon
) {
    /**
     * 箭头
     */
    Arrow(PointerIcon.Default),

    /**
     * 输入
     */
    IBeam(PointerIcon.Text),

    /**
     * 手形
     */
    Hand(PointerIcon.Hand),

    /**
     * 十字
     */
    CrossHair(PointerIcon.Crosshair),

    /**
     * 调整大小（上下）
     */
    ResizeNS(PointerIcon(NativePointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)),

    /**
     * 调整大小（左右）
     */
    ResizeEW(PointerIcon(NativePointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)),

    /**
     * 调整大小（全部方向）
     */
    ResizeAll(PointerIcon(NativePointerIcon.TYPE_ALL_SCROLL)),

    /**
     * 禁止/无效操作
     */
    NotAllowed(PointerIcon(NativePointerIcon.TYPE_NO_DROP))
}