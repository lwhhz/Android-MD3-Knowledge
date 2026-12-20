package com.androidmd3.voyage.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Compose 的 Shapes 只有五个槽位；官方十档的其余档位在这里用命名常量补足
 * （依据 01-Foundations/shape-system.md：0/4/8/12/16/20/28/32/48/full）。
 */
val VoyageShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object VoyageShapeTokens {
    val none = RoundedCornerShape(0.dp)
    val largeIncreased = RoundedCornerShape(20.dp)
    val extraLargeIncreased = RoundedCornerShape(32.dp)
    val extraExtraLarge = RoundedCornerShape(48.dp)
    val full = RoundedCornerShape(percent = 50)

    /** Bottom sheet 顶部圆角：非对称形状，同一套档位作用在部分角上。 */
    val extraLargeTop = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}
