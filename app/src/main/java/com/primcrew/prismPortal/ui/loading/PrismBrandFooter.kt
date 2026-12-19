package com.prismcrew.prismPortal.ui.loading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun PrismBrandFooter(
    version: String = "v2.0.2",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(bottom = 28.dp),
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
            text = version,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = PrismTheme.AccentCyan.copy(alpha = 0.85f)
        )
    }
}
