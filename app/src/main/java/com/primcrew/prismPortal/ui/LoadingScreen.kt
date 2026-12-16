package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.loading.PrismAnimatedLogo
import com.prismcrew.prismPortal.ui.loading.PrismBrandFooter
import com.prismcrew.prismPortal.ui.loading.PrismProgressBar

@Composable
fun LoadingScreen(message: String = "Prism Portal hazırlanıyor...") {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            PrismAnimatedLogo()

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Prism Portal",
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

            PrismProgressBar(message = message)
        }

        PrismBrandFooter(
            version = "v2.0.1",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
