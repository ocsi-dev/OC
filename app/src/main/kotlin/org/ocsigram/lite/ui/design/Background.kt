package org.ocsigram.lite.ui.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import org.ocsigram.lite.ui.design.foundation.LocalOcsiDarkTheme

@Composable
fun OcsiBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalOcsiDarkTheme.current
    val top by animateColorAsState(
        if (dark) Color(0xFF1D1D75) else colors.surface,
        tween(300),
        label = "backgroundTop",
    )
    val bottom = if (dark) colors.surface else colors.surfaceContainer
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(0f to top, 0.4f to bottom, 1f to bottom),
            )
            .drawWithCache {
                fun blob(color: Color, x: Float, y: Float, r: Float): Triple<Brush, Offset, Float> {
                    val center = Offset(size.width * x, size.height * y)
                    val radius = size.width * r
                    val brush = Brush.radialGradient(listOf(color, Color.Transparent), center, radius)
                    return Triple(brush, center, radius)
                }
                val blobs = if (!dark) {
                    listOf(
                        blob(colors.primary.copy(alpha = 0.20f), 0.05f, 0.08f, 0.85f),
                        blob(colors.secondary.copy(alpha = 0.20f), 1f, 0.3f, 0.75f),
                        blob(colors.tertiary.copy(alpha = 0.18f), 0.2f, 0.95f, 0.9f),
                    )
                } else {
                    listOf(
                        blob(colors.primaryContainer.copy(alpha = 0.7f), 0.05f, 0.08f, 0.85f),
                        blob(colors.secondaryContainer.copy(alpha = 0.6f), 1f, 0.3f, 0.75f),
                        blob(colors.primaryContainer.copy(alpha = 0.4f), 0.2f, 0.95f, 0.9f),
                    )
                }
                onDrawBehind {
                    blobs.forEach { (brush, center, radius) ->
                        drawCircle(brush, radius, center)
                    }
                }
            },
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
            content()
        }
    }
}
