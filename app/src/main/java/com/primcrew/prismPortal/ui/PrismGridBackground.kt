package com.prismcrew.prismPortal.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PrismGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val gridSizeDp = 36.dp

    val infiniteTransition = rememberInfiniteTransition(label = "prism_grid_anim")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_scroll"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080A14)) // Görseldeki derin gece laciverti-siyah zemin
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = gridSizeDp.toPx()
            val shift = progress * step

            // Dikey hareketli grid çizgileri
            var x = -step + shift
            while (x < size.width + step) {
                drawLine(
                    color = Color(0xFF282E54).copy(alpha = 0.45f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += step
            }

            // Yatay hareketli grid çizgileri
            var y = -step + shift
            while (y < size.height + step) {
                drawLine(
                    color = Color(0xFF282E54).copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += step
            }

            // Merkezde hafif mor/lacivert derinlik halesi
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3A1C71).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.maxDimension * 0.65f
                )
            )
        }

        content()
    }
}
