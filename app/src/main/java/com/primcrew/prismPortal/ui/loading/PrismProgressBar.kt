package com.prismcrew.prismPortal.ui.loading

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun PrismProgressBar(message: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "prism_bar_anim")
    val barOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_slide"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
}
