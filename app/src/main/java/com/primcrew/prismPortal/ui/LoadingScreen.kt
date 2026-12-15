package com.prismcrew.prismPortal.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoadingScreen(message: String = "Prism Portal hazırlanıyor...") {
    val infiniteTransition = rememberInfiniteTransition(label = "prism_loading_v2")

    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rot"
    )

    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rot"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val barOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_slide"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    PrismTheme.PrimaryPurple.copy(alpha = 0.35f),
                                    PrismTheme.AccentCyan.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeOuter = 3.5.dp.toPx()
                    val strokeInner = 2.dp.toPx()

                    drawArc(
                        brush = PrismTheme.PrismGradient,
                        startAngle = outerRotation,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                    )

                    val inset = 14.dp.toPx()
                    drawArc(
                        color = PrismTheme.AccentCyan.copy(alpha = 0.65f),
                        startAngle = innerRotation,
                        sweepAngle = 290f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - inset * 2,
                            size.height - inset * 2
                        ),
                        style = Stroke(
                            width = strokeInner,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                        )
                    )
                }

                Canvas(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(pulse)
                ) {
                    val w = size.width
                    val h = size.height

                    val hexPath = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.84f, h * 0.31f)
                        lineTo(w * 0.84f, h * 0.69f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(w * 0.16f, h * 0.69f)
                        lineTo(w * 0.16f, h * 0.31f)
                        close()
                    }
                    drawPath(path = hexPath, color = Color(0xFF121522))
                    drawPath(
                        path = hexPath,
                        color = Color(0xFF00F0FF),
                        style = Stroke(width = 2.4.dp.toPx())
                    )

                    val prismPath = Path().apply {
                        moveTo(w * 0.50f, h * 0.28f)
                        lineTo(w * 0.72f, h * 0.68f)
                        lineTo(w * 0.28f, h * 0.68f)
                        close()
                    }
                    drawPath(path = prismPath, color = Color(0xFF8A2BE2))
                    drawPath(
                        path = prismPath,
                        color = Color(0xFFFF2A85),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.10f, h * 0.50f),
                        end = Offset(w * 0.38f, h * 0.50f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF00F0FF),
                        start = Offset(w * 0.62f, h * 0.45f),
                        end = Offset(w * 0.90f, h * 0.35f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFF2A85),
                        start = Offset(w * 0.64f, h * 0.50f),
                        end = Offset(w * 0.92f, h * 0.50f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFA5D6A7),
                        start = Offset(w * 0.62f, h * 0.55f),
                        end = Offset(w * 0.90f, h * 0.65f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
                        Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "PrismPortal",
                style = TextStyle(
                    brush = PrismTheme.PrismGradient,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "BEYOND THE SPECTRUM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp,
                color = PrismTheme.AccentCyan.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PrismTheme.BorderDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(85.dp)
                        .align(
                            when {
                                barOffset < -0.33f -> Alignment.CenterStart
                                barOffset > 0.33f -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                        )
                        .clip(RoundedCornerShape(50))
                        .background(PrismTheme.PrismGradient)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = message,
                fontSize = 13.sp,
                color = PrismTheme.TextMuted
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Powered by Prism Crew",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = PrismTheme.TextMuted
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "v1.5.0",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = PrismTheme.AccentCyan.copy(alpha = 0.85f)
            )
        }
    }
}
