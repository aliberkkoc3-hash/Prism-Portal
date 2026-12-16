package com.prismcrew.prismPortal.core.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.prismcrew.prismPortal.MainActivity
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AnnouncementItem

class PrismLiveService : Service() {

    private var isRunning = false
    private val liveChannelId = "prism_live_sync_channel"
    private val liveNotifId = 9001

    override fun onCreate() {
        super.onCreate()
        createLiveChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("notif_enabled", true)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(liveNotifId, buildPersistentNotification())

        if (!isRunning) {
            isRunning = true
            startPollingLoop()
        }

        return START_STICKY
    }

    private fun startPollingLoop() {
        Thread {
            while (isRunning) {
                try {
                    val prefs = getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE)
                    val isNotifEnabled = prefs.getBoolean("notif_enabled", true)
                    val savedUser = prefs.getString("saved_username", "") ?: ""
                    val savedUid = prefs.getString("saved_uid", "") ?: ""

                    if (!isNotifEnabled || savedUser.isEmpty()) {
                        isRunning = false
                        stopSelf()
                        break
                    }

                    PrismBackend.fetchAnnouncements(object : PrismBackend.AnnouncementsCallback {
                        override fun onLoaded(list: List<AnnouncementItem>) {
                            if (list.isNotEmpty()) {
                                val newest = list.first()
                                val lastSeenTitle = prefs.getString("last_seen_announcement", "") ?: ""
                                if (lastSeenTitle != newest.title) {
                                    prefs.edit().putString("last_seen_announcement", newest.title).apply()
                                    if (lastSeenTitle.isNotEmpty()) {
                                        NotificationHelper.showAnnouncementNotification(
                                            context = applicationContext,
                                            tag = newest.tag,
                                            title = newest.title,
                                            content = newest.content
                                        )
                                    }
                                }
                            }
                        }

                        override fun onError(error: String) {}
                    })

                    if (savedUid.isNotEmpty()) {
                        PrismBackend.fetchLatestUnreadDm(savedUid) { msgId, sender, content ->
                            val lastNotifiedDmId = prefs.getLong("last_notified_dm_id", 0L)
                            if (msgId > lastNotifiedDmId) {
                                prefs.edit().putLong("last_notified_dm_id", msgId).apply()
                                NotificationHelper.showDmNotification(
                                    context = applicationContext,
                                    msgId = msgId,
                                    senderUsername = sender,
                                    content = content
                                )
                            }
                        }
                    }

                    Thread.sleep(5000L)
                } catch (_: Exception) {
                    try {
                        Thread.sleep(10000L)
                    } catch (_: Exception) {}
                }
            }
        }.start()
    }
    private fun createLiveChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                liveChannelId,
                "PrismPortal Canlı Bağlantı",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Uygulama kapalıyken anlık duyuruları ve DM mesajlarını dinler"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildPersistentNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, liveChannelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("PrismPortal Canlı Bağlantı Aktif")
            .setContentText("Anlık duyurular ve DM dinleniyor")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val restartIntent = Intent(applicationContext, PrismLiveService::class.java)
        val pendingIntent = PendingIntent.getService(
            applicationContext,
            1,
            restartIntent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.set(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + 1500L,
            pendingIntent
        )
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            val prefs = context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("notif_enabled", true)) return
            val intent = Intent(context, PrismLiveService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, PrismLiveService::class.java))
        }
    }
}
