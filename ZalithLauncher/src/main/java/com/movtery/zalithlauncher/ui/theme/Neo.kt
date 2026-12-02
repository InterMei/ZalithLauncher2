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

/** Neo-brutalism：几乎直角的圆角 */
val NeoShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp),
)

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
