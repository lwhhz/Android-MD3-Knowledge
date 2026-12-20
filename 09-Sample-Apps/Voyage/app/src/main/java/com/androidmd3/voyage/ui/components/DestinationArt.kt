package com.androidmd3.voyage.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path

/**
 * 目的地艺术图：不用网络图片，全部由主题语义角色生成。
 * 换主题（浅/深/动态取色）时插画会自动跟着变，也避免裸色值。
 */
@Composable
fun DestinationArt(seed: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.primaryContainer,
                        colors.tertiaryContainer,
                        colors.secondaryContainer,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                )
            )

            val sunX = w * (0.22f + (seed % 3) * 0.22f)
            val sunY = h * (0.24f + (seed % 2) * 0.12f)
            drawCircle(
                color = colors.secondary.copy(alpha = 0.55f),
                radius = h * 0.15f,
                center = Offset(sunX, sunY),
            )

            val back = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.12f, h * 0.62f)
                lineTo(w * 0.42f, h * 0.34f)
                lineTo(w * 0.66f, h * 0.66f)
                lineTo(w * 0.86f, h * 0.44f)
                lineTo(w, h * 0.60f)
                lineTo(w, h)
                close()
            }
            drawPath(back, color = colors.surfaceContainerHighest.copy(alpha = 0.62f))

            val front = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.28f, h * 0.70f)
                lineTo(w * 0.52f, h * 0.86f)
                lineTo(w * 0.74f, h * 0.58f)
                lineTo(w, h * 0.80f)
                lineTo(w, h)
                close()
            }
            drawPath(front, color = colors.primary.copy(alpha = 0.42f))

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(colors.surface.copy(alpha = 0f), colors.surface.copy(alpha = 0.28f)),
                )
            )
        }
    }
}
