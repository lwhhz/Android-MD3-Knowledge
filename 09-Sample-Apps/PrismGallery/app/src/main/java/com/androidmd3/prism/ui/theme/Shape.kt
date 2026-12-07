package com.androidmd3.prism.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 形状档位只取 4 / 8 / 12 / 16 / 28（知识库 07-Development-Rules/android-ui-rules.md C3）。
 * 相册网格里的缩略图用 medium(12dp)，大图容器用 large(16dp)，底部工具条用 extraLarge(28dp)。
 */
val PrismShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
