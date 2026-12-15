package com.prismcrew.prismPortal.ui

import android.Manifest
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.NotificationHelper
import com.prismcrew.prismPortal.core.service.OtaUpdateHelper
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    userId: String,
    userEmail: String,
    onOpenProfile: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    val username = userEmail
    val isAdmin = userId == PrismBackend.ADMIN_UID
    val currentAppVersion = "1.7.0"

    var avatarBase64 by remember { mutableStateOf(prefs.getString("saved_avatar", "") ?: "") }
    val avatarBitmap = remember(avatarBase64) {
        if (avatarBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }

    var availableUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }

    var announcements by remember { mutableStateOf<List<AnnouncementItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    fun loadAnnouncements(silent: Boolean = false) {
        if (!silent) {
            isLoading = true
            errorMessage = null
        }
        PrismBackend.fetchAnnouncements(object : PrismBackend.AnnouncementsCallback {
            override fun onLoaded(list: List<AnnouncementItem>) {
                if (list.isNotEmpty()) {
                    val newest = list.first()
                    val lastSeenTitle = prefs.getString("last_seen_announcement", "") ?: ""
                    val isNotifEnabled = prefs.getBoolean("notif_enabled", true)

                    if (lastSeenTitle != newest.title) {
                        prefs.edit().putString("last_seen_announcement", newest.title).apply()
                        if (lastSeenTitle.isNotEmpty() && isNotifEnabled) {
                            NotificationHelper.showAnnouncementNotification(
                                context = context,
                                tag = newest.tag,
                                title = newest.title,
                                content = newest.content
                            )
                        }
                    }

                    val unseenIds = list.filter { item ->
                        item.seenBy.none { it.equals(username, ignoreCase = true) }
                    }.map { it.id }
                    if (unseenIds.isNotEmpty()) {
                        PrismBackend.markAnnouncementsSeen(unseenIds, username)
                    }
                }

                announcements = list
                isLoading = false
                errorMessage = null
            }

            override fun onError(error: String) {
                if (!silent) {
                    errorMessage = error
                    isLoading = false
                }
            }
        })
    }

    LaunchedEffect(Unit) {
        PrismBackend.checkLatestRelease(object : PrismBackend.ReleaseCheckCallback {
            override fun onResult(release: AppReleaseInfo?) {
                if (release != null &&
                    release.apkUrl.isNotBlank() &&
                    release.versionName.trim() != currentAppVersion
                ) {
                    Handler(Looper.getMainLooper()).post {
                        availableUpdate = release
                    }
                }
            }
        })

        PrismBackend.fetchUserProfile(username, object : PrismBackend.ProfileDataCallback {
            override fun onLoaded(bio: String, remoteAvatar: String) {
                if (remoteAvatar.isNotEmpty()) {
                    avatarBase64 = remoteAvatar
                    prefs.edit().putString("saved_avatar", remoteAvatar).apply()
                }
            }
        })

        NotificationHelper.createNotificationChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        loadAnnouncements(silent = false)
        while (true) {
            delay(20_000L)
            loadAnnouncements(silent = true)
        }
    }
    if (availableUpdate != null) {
        val updateInfo = availableUpdate!!
        AlertDialog(
            onDismissRequest = { if (!isDownloadingUpdate) availableUpdate = null },
            containerColor = PrismTheme.CardDark,
            icon = {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = "Güncelleme",
                    tint = PrismTheme.AccentCyan,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Yeni Güncelleme: v${updateInfo.versionName}",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            },
            text = {
                Column {
                    Text(
                        text = updateInfo.releaseNotes.ifBlank { "Yeni özellikler ve performans iyileştirmeleri hazır!" },
                        fontSize = 13.sp,
                        color = PrismTheme.TextMuted
                    )
                    if (isDownloadingUpdate) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress / 100f },
                            color = PrismTheme.AccentCyan,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "İndiriliyor: %$downloadProgress",
                            fontSize = 12.sp,
                            color = PrismTheme.AccentCyan
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloadingUpdate,
                    onClick = {
                        isDownloadingUpdate = true
                        downloadProgress = 0
                        OtaUpdateHelper.downloadAndInstallApk(
                            context = context,
                            apkUrl = updateInfo.apkUrl,
                            onProgress = { pct -> downloadProgress = pct },
                            onError = { err ->
                                isDownloadingUpdate = false
                                Handler(Looper.getMainLooper()).post {
                                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.ButtonPurple)
                ) {
                    Text(
                        text = if (isDownloadingUpdate) "Yükleniyor..." else "Şimdi Güncelle",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                if (!isDownloadingUpdate) {
                    TextButton(onClick = { availableUpdate = null }) {
                        Text("Daha Sonra", color = PrismTheme.TextMuted)
                    }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Portal",
                style = TextStyle(
                    brush = PrismTheme.PrismGradient,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.PrismGradient)
                        .border(1.5.dp, PrismTheme.AccentCyan, CircleShape)
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = "Profil ve Ayarlar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = username.take(1).uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(onClick = onOpenMessages) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Prism DM",
                        tint = PrismTheme.AccentCyan
                    )
                }

                if (isAdmin) {
                    IconButton(onClick = onOpenAdmin) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = PrismTheme.AccentPink
                        )
                    }
                }

                IconButton(onClick = { loadAnnouncements(silent = false) }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Yenile",
                        tint = PrismTheme.AccentCyan
                    )
                }

                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Çıkış Yap",
                        tint = PrismTheme.TextPrimary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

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

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Duyurular",
                    tint = PrismTheme.AccentPink,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Canlı Duyurular",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrismTheme.TextPrimary
                )
            }

            Text(
                text = "• 20 sn'de bir güncellenir",
                fontSize = 11.sp,
                color = PrismTheme.AccentGreen
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrismTheme.AccentCyan)
                }
            }
            errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = errorMessage!!, color = PrismTheme.AccentPink, fontSize = 13.sp)
                }
            }
            announcements.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz duyuru bulunmuyor.", color = PrismTheme.TextMuted, fontSize = 13.sp)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(announcements) { item ->
                        AnnouncementCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementCard(item: AnnouncementItem) {
    val tagColor = when (item.tag.uppercase()) {
        "YENİ" -> PrismTheme.AccentCyan
        "ÖNEMLİ", "UYARI" -> PrismTheme.AccentPink
        "GÜNCELLEME" -> PrismTheme.AccentGreen
        else -> PrismTheme.PrimaryPurple
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, PrismTheme.BorderGlow)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tagColor,
                    modifier = Modifier
                        .background(tagColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    text = item.date,
                    fontSize = 11.sp,
                    color = PrismTheme.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrismTheme.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.content,
                fontSize = 13.sp,
                color = PrismTheme.TextMuted,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val seenCount = item.seenBy.size
                if (seenCount > 0) {
                    Text(
                        text = "✓✓ Görüldü • $seenCount kişi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrismTheme.AccentCyan
                    )
                } else {
                    Text(
                        text = "✓ Gönderildi",
                        fontSize = 11.sp,
                        color = PrismTheme.TextDim
                    )
                }
            }
        }
    }
}
