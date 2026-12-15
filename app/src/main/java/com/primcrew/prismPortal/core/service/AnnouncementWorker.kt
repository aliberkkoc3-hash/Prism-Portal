package com.prismcrew.prismPortal.core.service

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AnnouncementItem
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class AnnouncementWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val prefs = appContext.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE)
        val savedUser = prefs.getString("saved_username", "") ?: ""

        // Kullanıcı çıkış yapmışsa arka planda bildirim atma
        if (savedUser.isEmpty()) return Result.success()

        val latch = CountDownLatch(1)
        var isSuccess = true

        PrismBackend.fetchAnnouncements(object : PrismBackend.AnnouncementsCallback {
            override fun onLoaded(list: List<AnnouncementItem>) {
                if (list.isNotEmpty()) {
                    val newest = list.first()
                    val lastSeenTitle = prefs.getString("last_seen_announcement", "") ?: ""

                    if (lastSeenTitle != newest.title) {
                        prefs.edit().putString("last_seen_announcement", newest.title).apply()
                        if (lastSeenTitle.isNotEmpty()) {
                            NotificationHelper.showAnnouncementNotification(
                                context = appContext,
                                tag = newest.tag,
                                title = newest.title,
                                content = newest.content
                            )
                        }
                    }
                }
                latch.countDown()
            }

            override fun onError(error: String) {
                isSuccess = false
                latch.countDown()
            }
        })

        // İsteğin tamamlanmasını en fazla 15 saniye bekle
        latch.await(15, TimeUnit.SECONDS)
        return if (isSuccess) Result.success() else Result.retry()
    }
}
