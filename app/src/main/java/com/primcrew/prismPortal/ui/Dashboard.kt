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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.NotificationHelper
import com.prismcrew.prismPortal.core.service.OtaUpdateHelper
import com.prismcrew.prismPortal.core.service.SystemAccountHelper
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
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
    val currentAppVersion = "2.0.0"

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
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableIntStateOf(0) }

    var announcements by remember { mutableStateOf<List<AnnouncementItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    fun syncIdentityFromServer() {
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
        syncIdentityFromServer()

        PrismBackend.checkLatestRelease(object : PrismBackend.ReleaseCheckCallback {
            override fun onResult(release: AppReleaseInfo?) {
                if (release != null &&
                    release.apkUrl.isNotBlank() &&
                    release.versionName.trim() != currentAppVersion
                ) {
                    Handler(Looper.getMainLooper()).post { availableUpdate = release }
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
            syncIdentityFromServer()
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
                syncIdentityFromServer()
                loadAnnouncements(silent = false)
            },
            onLogout = onLogout
        )
        Spacer(modifier = Modifier.height(14.dp))
        WelcomeBanner(username = username)
        Spacer(modifier = Modifier.height(22.dp))
        AnnouncementsFeed(
            announcements = announcements,
            isLoading = isLoading,
            errorMessage = errorMessage
        )
    }
}
