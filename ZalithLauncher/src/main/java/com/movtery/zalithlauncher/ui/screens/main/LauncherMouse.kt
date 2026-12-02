package com.movtery.zalithlauncher.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.control.mouse.MousePointer

/**
 * 在启动器界面显示鼠标指针：跟随最近一次触摸/悬停位置，不拦截任何事件。
 * shortcut: 只做显示（指针样式固定为箭头），不模拟虚拟鼠标的移动手势
 */
@Composable
fun LauncherMouseOverlay(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!LauncherSettings.launcherShowMouse.state) {
        Box(modifier = modifier) { content() }
        return
    }
    var position by remember { mutableStateOf<Offset?>(null) }
    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    //Initial 阶段只观察，不消费，子组件照常响应
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.lastOrNull()?.let { position = it.position }
                }
            }
        }
    ) {
        content()
        position?.let { pos ->
            MousePointer(
                modifier = Modifier.offset { IntOffset(pos.x.toInt(), pos.y.toInt()) },
                mouseFile = null,
            )
        }
    }
}
