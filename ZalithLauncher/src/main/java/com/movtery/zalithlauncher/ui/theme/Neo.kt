package com.movtery.zalithlauncher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings

/** 按设置里的圆角大小（Dp）生成各档形状：0 为直角 */
fun neoShapes(radius: Int): Shapes {
    fun r(factor: Float) = RoundedCornerShape((radius * factor).dp)
    return Shapes(
        extraSmall = r(0.25f), small = r(0.5f), medium = r(0.75f), large = r(1f), extraLarge = r(1.25f)
    )
}

/** 设置卡片的外圈圆角，跟随圆角设置 */
@Composable
fun neoOuterRadius(): Dp = LauncherSettings.launcherCornerRadius.state.dp

/** 粗描边，颜色随明暗主题取最高对比色 */
@Composable
fun neoBorder(): BorderStroke = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)

/**
 * 硬阴影：同形状、无模糊、向右下偏移。
 * shortcut: 阴影画在控件边界之外，被父级裁剪时会缺一块，遇到再给容器加内边距
 */
fun Modifier.neoShadow(shape: Shape, color: Color, offset: Dp = 3.dp): Modifier = drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(offset.toPx(), offset.toPx()) { drawOutline(outline, color) }
}
