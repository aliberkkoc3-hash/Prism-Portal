package com.prismcrew.prismPortal.ui.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun RegisterCodeHeader(username: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(PrismTheme.CardHighlight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Key,
                contentDescription = "RegisterCode",
                tint = PrismTheme.AccentCyan,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "ONAY KODUN NEDİR?",
            style = TextStyle(
                brush = PrismTheme.PrismGradient,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Hoş geldin @$username! Hesabını aktifleştirmek için yöneticiden aldığın 6 haneli Onay Kodu'nu gir yada yönetici ONAYLANDI msajını gönderdiğinde tekrar giriş yapma sayfasına git.",
            fontSize = 13.sp,
            color = PrismTheme.TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )
    }
}
