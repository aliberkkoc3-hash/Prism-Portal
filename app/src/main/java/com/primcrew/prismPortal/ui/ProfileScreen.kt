package com.prismcrew.prismPortal.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.PrismLiveService
import com.prismcrew.prismPortal.core.service.SystemAccountHelper
import com.prismcrew.prismPortal.ui.profile.ProfileEditCard
import com.prismcrew.prismPortal.ui.profile.ProfilePreferencesCard
import com.prismcrew.prismPortal.ui.profile.ProfileTopBar
import java.io.ByteArrayOutputStream

@Composable
fun ProfileScreen(
    currentUsername: String,
    onUsernameUpdated: (String) -> Unit,
    onGridToggle: (Boolean) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    var usernameInput by remember { mutableStateOf(currentUsername) }
    var bioInput by remember { mutableStateOf(prefs.getString("saved_bio", "Prism Crew ekosistemi üyesi.") ?: "") }
    var avatarBase64 by remember { mutableStateOf(prefs.getString("saved_avatar", "") ?: "") }
    var engineCode by remember { mutableStateOf(prefs.getString("saved_engine_code", "") ?: "") }
    var followersCount by remember { mutableIntStateOf(0) }
    var followingCount by remember { mutableIntStateOf(0) }
    var isGridEnabled by remember { mutableStateOf(prefs.getBoolean("grid_enabled", true)) }
    var isNotifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(currentUsername) {
        PrismBackend.fetchUserProfile(currentUsername, object : PrismBackend.ProfileDataCallback {
            override fun onLoaded(bio: String, remoteAvatar: String, remoteEngineCode: String) {
                bioInput = bio
                prefs.edit().putString("saved_bio", bio).apply()
                if (remoteAvatar.isNotEmpty()) {
                    avatarBase64 = remoteAvatar
                    prefs.edit().putString("saved_avatar", remoteAvatar).apply()
                }
                if (remoteEngineCode.isNotEmpty()) {
                    engineCode = remoteEngineCode
                    prefs.edit().putString("saved_engine_code", remoteEngineCode).apply()
                }
            }
        })

        PrismBackend.fetchFollowCounts(currentUsername) { followers, following ->
            followersCount = followers
            followingCount = following
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val encoded = encodeImageToSmallBase64(context, uri)
            if (encoded != null) {
                avatarBase64 = encoded
                prefs.edit().putString("saved_avatar", encoded).apply()
                Toast.makeText(context, "Fotoğraf seçildi! Kaydetmeyi unutma.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Fotoğraf işlenemedi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val avatarBitmap = remember(avatarBase64) {
        if (avatarBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }
        Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ProfileTopBar(onBack = onBack)

        Spacer(modifier = Modifier.height(16.dp))

        ProfileEditCard(
            avatarBitmap = avatarBitmap,
            followersCount = followersCount,
            followingCount = followingCount,
            engineCode = engineCode,
            usernameInput = usernameInput,
            onUsernameChange = { usernameInput = it },
            bioInput = bioInput,
            onBioChange = { bioInput = it },
            isSaving = isSaving,
            onPickAvatar = { imagePicker.launch("image/*") },
            onSaveProfile = {
                val cleanName = usernameInput.trim()
                if (cleanName.length < 3) {
                    Toast.makeText(context, "Kullanıcı adı en az 3 karakter olmalı!", Toast.LENGTH_SHORT).show()
                    return@ProfileEditCard
                }
                isSaving = true
                PrismBackend.updateUserProfile(
                    oldUsername = currentUsername,
                    newUsername = cleanName,
                    bio = bioInput,
                    avatarBase64 = avatarBase64,
                    callback = object : PrismBackend.SimpleActionCallback {
                        override fun onDone(success: Boolean, message: String) {
                            Handler(Looper.getMainLooper()).post {
                                isSaving = false
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                if (success) {
                                    prefs.edit()
                                        .putString("saved_username", cleanName)
                                        .putString("saved_bio", bioInput.trim())
                                        .putString("saved_avatar", avatarBase64)
                                        .apply()
                                    SystemAccountHelper.removeSystemAccount(context)
                                    SystemAccountHelper.addSystemAccount(context, cleanName)
                                    onUsernameUpdated(cleanName)
                                }
                            }
                        }
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        ProfilePreferencesCard(
            isGridEnabled = isGridEnabled,
            onGridToggle = { checked ->
                isGridEnabled = checked
                prefs.edit().putBoolean("grid_enabled", checked).apply()
                onGridToggle(checked)
            },
            isNotifEnabled = isNotifEnabled,
            onNotifToggle = { checked ->
                isNotifEnabled = checked
                prefs.edit().putBoolean("notif_enabled", checked).apply()
                if (checked) PrismLiveService.start(context)
                else PrismLiveService.stop(context)
            },
            onLogout = onLogout
        )
    }
}

private fun encodeImageToSmallBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = BitmapFactory.decodeStream(inputStream) ?: return null
        inputStream.close()

        val maxDim = 220
        val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height)
        val width = (original.width * ratio).toInt().coerceAtLeast(1)
        val height = (original.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(original, width, height, true)

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 78, baos)
        Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}
