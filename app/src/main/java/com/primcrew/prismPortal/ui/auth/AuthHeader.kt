package com.prismcrew.prismPortal.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AuthHeader(isLogin: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(PrismTheme.CardHighlight),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(44.dp)) {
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
                drawPath(path = hexPath, color = Color(0xFF00F0FF), style = Stroke(width = 2.dp.toPx()))

                val prismPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.28f)
                    lineTo(w * 0.72f, h * 0.68f)
                    lineTo(w * 0.28f, h * 0.68f)
                    close()
                }
                drawPath(path = prismPath, color = Color(0xFF8A2BE2))
                drawPath(path = prismPath, color = Color(0xFFFF2A85), style = Stroke(width = 1.6.dp.toPx()))

                drawLine(Color.White, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.38f, h * 0.50f), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(Color(0xFF00F0FF), Offset(w * 0.62f, h * 0.45f), Offset(w * 0.90f, h * 0.35f), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(Color(0xFFFF2A85), Offset(w * 0.64f, h * 0.50f), Offset(w * 0.92f, h * 0.50f), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(Color(0xFFA5D6A7), Offset(w * 0.62f, h * 0.55f), Offset(w * 0.90f, h * 0.65f), 1.6.dp.toPx(), StrokeCap.Round)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Prism Portal",
            style = TextStyle(
                brush = PrismTheme.PrismGradient,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isLogin) "Prism ekosistemine giriş yap" else "Yeni Prism hesabı oluştur",
            fontSize = 13.sp,
            color = PrismTheme.TextMuted,
            textAlign = TextAlign.Center
        )
    }
}