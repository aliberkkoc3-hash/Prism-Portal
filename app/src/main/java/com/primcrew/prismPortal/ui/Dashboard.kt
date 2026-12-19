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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.NotificationHelper
import com.prismcrew.prismPortal.core.service.OtaUpdateHelper
import com.prismcrew.prismPortal.core.service.SystemAccountHelper
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
import com.prismcrew.prismPortal.states.UserAccessInfo
import com.prismcrew.prismPortal.ui.dashboard.AccessStatusTab
import com.prismcrew.prismPortal.ui.dashboard.AnnouncementsFeed
import com.prismcrew.prismPortal.ui.dashboard.BioChangedDialog
import com.prismcrew.prismPortal.ui.dashboard.DashboardTopBar
import com.prismcrew.prismPortal.ui.dashboard.UsernameChangedDialog
import com.prismcrew.prismPortal.ui.dashboard.WelcomeBanner
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    userId: String,
    userEmail: String,
    onUsernameSynced: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenLaws: () -> Unit,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    val username = userEmail
    val isAdmin = userId == PrismBackend.ADMIN_UID
    val currentAppVersion = "2.0.2"

    var selectedTab by remember { mutableIntStateOf(0) }
    var accessInfo by remember { mutableStateOf(UserAccessInfo()) }

    var avatarBase64 by remember { mutableStateOf(prefs.getString("saved_avatar", "") ?: "") }
    val avatarBitmap = remember(avatarBase64) {
        if (avatarBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }

    var renamedPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    var updatedBioDialog by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var updateRemainingMillis by remember { mutableLongStateOf(0L) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }

    var announcements by remember { mutableStateOf<List<AnnouncementItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
        fun syncIdentityAndAccess() {
        PrismBackend.fetchIdentityById(userId) { latestUsername, latestBio ->
            Handler(Looper.getMainLooper()).post {
                if (latestUsername != username && renamedPair == null) {
                    renamedPair = Pair(username, latestUsername)
                }

                val savedBio = prefs.getString("saved_bio", "") ?: ""
                if (savedBio.isEmpty()) {
                    prefs.edit().putString("saved_bio", latestBio).apply()
                } else if (savedBio != latestBio && updatedBioDialog == null) {
                    updatedBioDialog = latestBio
                }
            }
        }

        PrismBackend.fetchUserAccess(userId) { info ->
            Handler(Looper.getMainLooper()).post {
                accessInfo = info
            }
        }
    }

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
        syncIdentityAndAccess()

        PrismBackend.checkLatestRelease(object : PrismBackend.ReleaseCheckCallback {
            override fun onResult(release: AppReleaseInfo?) {
                if (release != null &&
                    release.apkUrl.isNotBlank() &&
                    release.versionName.trim() != currentAppVersion
                ) {
                    val ver = release.versionName.trim()
                    val firstSeenKey = "ota_first_seen_$ver"
                    val now = System.currentTimeMillis()
                    var firstSeen = prefs.getLong(firstSeenKey, 0L)
                    if (firstSeen == 0L) {
                        firstSeen = now
                        prefs.edit().putLong(firstSeenKey, firstSeen).apply()
                    }
                    val graceMillis = release.deadlineDays.coerceIn(1, 4) * 24L * 60L * 60L * 1000L
                    val remaining = (firstSeen + graceMillis) - now

                    Handler(Looper.getMainLooper()).post {
                        updateRemainingMillis = remaining
                        availableUpdate = release
                    }
                }
            }
        })

        PrismBackend.fetchUserProfile(username, object : PrismBackend.ProfileDataCallback {
            override fun onLoaded(bio: String, remoteAvatar: String, remoteEngineCode: String) {
                if (remoteAvatar.isNotEmpty()) {
                    avatarBase64 = remoteAvatar
                    prefs.edit().putString("saved_avatar", remoteAvatar).apply()
                }
                if (remoteEngineCode.isNotEmpty()) {
                    prefs.edit().putString("saved_engine_code", remoteEngineCode).apply()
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
            syncIdentityAndAccess()
            loadAnnouncements(silent = true)
        }
    }
    if (renamedPair != null) {
        val (oldName, newName) = renamedPair!!
        UsernameChangedDialog(
            oldUsername = oldName,
            newUsername = newName,
            onConfirm = {
                prefs.edit().putString("saved_username", newName).apply()
                SystemAccountHelper.removeSystemAccount(context)
                SystemAccountHelper.addSystemAccount(context, newName)
                renamedPair = null
                onUsernameSynced(newName)
            }
        )
    }

    if (updatedBioDialog != null) {
        val newBioText = updatedBioDialog!!
        BioChangedDialog(
            newBio = newBioText,
            onConfirm = {
                prefs.edit().putString("saved_bio", newBioText).apply()
                updatedBioDialog = null
            }
        )
    }

    if (availableUpdate != null) {
        OtaUpdateDialog(
            updateInfo = availableUpdate!!,
            remainingMillis = updateRemainingMillis,
            isDownloading = isDownloadingUpdate,
            progress = downloadProgress,
            onConfirmUpdate = {
                isDownloadingUpdate = true
                downloadProgress = 0
                OtaUpdateHelper.downloadAndInstallApk(
                    context = context,
                    apkUrl = availableUpdate!!.apkUrl,
                    onProgress = { pct -> downloadProgress = pct },
                    onError = { err ->
                        isDownloadingUpdate = false
                        Handler(Looper.getMainLooper()).post {
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    }
                )
            },
            onDismiss = { availableUpdate = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        DashboardTopBar(
            username = username,
            avatarBitmap = avatarBitmap,
            isAdmin = isAdmin,
            onOpenProfile = onOpenProfile,
            onOpenMessages = onOpenMessages,
            onOpenLaws = onOpenLaws,
            onOpenAdmin = onOpenAdmin,
            onRefresh = {
                syncIdentityAndAccess()
                loadAnnouncements(silent = false)
            },
            onLogout = onLogout
        )
        Spacer(modifier = Modifier.height(14.dp))
        WelcomeBanner(username = username)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedTab = 0 },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) PrismTheme.ButtonPurple else PrismTheme.CardDark
                ),
                modifier = Modifier.weight(1f).height(42.dp)
            ) {
                Text(
                    text = "📢 Duyurular",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Button(
                onClick = { selectedTab = 1 },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) PrismTheme.AccentCyan else PrismTheme.CardDark
                ),
                modifier = Modifier.weight(1f).height(42.dp)
            ) {
                Text(
                    text = "🔐 Erişimlerim",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == 1) Color.Black else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            AnnouncementsFeed(
                announcements = announcements,
                isLoading = isLoading,
                errorMessage = errorMessage
            )
        } else {
            AccessStatusTab(accessInfo = accessInfo)
        }
    }
}