package com.prismcrew.prismPortal.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun WelcomeBanner(username: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = buildAnnotatedString {
                    append("Tekrar hoş geldin, ")
                    withStyle(
                        style = SpanStyle(
                            color = PrismTheme.AccentCyan,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("@$username")
                    }
                },
                fontSize = 18.sp,
                color = PrismTheme.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Prism ekosistemindeki son gelişmeleri aşağıdan takip edebilirsin.",
                fontSize = 12.sp,
                color = PrismTheme.TextMuted
            )
        }
    }
}