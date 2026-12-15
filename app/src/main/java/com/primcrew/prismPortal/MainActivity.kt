package com.prismcrew.prismPortal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.prismcrew.prismPortal.core.AppNavigator
import com.prismcrew.prismPortal.core.CrashHandler
import com.prismcrew.prismPortal.core.service.AnnouncementWorker
import com.prismcrew.prismPortal.core.service.PrismLiveService
import com.prismcrew.prismPortal.ui.PrismTheme
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Beklenmedik uygulama hatalarını yakalayan özel PrismPortal CrashHandler
        CrashHandler.install(this)

        // Uygulama kapalıyken bile her 5 saniyede bir canlı duyuru dinleyen arka plan servisi
        PrismLiveService.start(this)

        // Ek güvenlik olarak her 15 dakikada bir senkronizasyon yapan WorkManager işçisi
        scheduleBackgroundAnnouncements()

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

    private fun scheduleBackgroundAnnouncements() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<AnnouncementWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "PrismPortalBackgroundSync",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}