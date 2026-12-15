package com.prismcrew.prismPortal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.prismcrew.prismPortal.core.AppNavigator
import com.prismcrew.prismPortal.ui.PrismTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // İstersen PrismFiles'daki CrashHandler ve FontLoader'ı da buraya ekleyebilirsin knka:
        // CrashHandler.install(this)

        setContent {
            MaterialTheme(
                colorScheme = PrismTheme.ColorScheme,
                typography = PrismTheme.AppTypography
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PrismTheme.BgDark
                ) {
                    AppNavigator()
                }
            }
        }
    }
}
