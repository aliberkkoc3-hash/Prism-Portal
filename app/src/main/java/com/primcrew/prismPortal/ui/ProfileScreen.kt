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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.NotificationHelper
import com.prismcrew.prismPortal.core.service.SystemAccountHelper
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

    var newNameInput by remember { mutableStateOf(currentUsername) }
    var bioInput by remember { mutableStateOf(prefs.getString("saved_bio", "Prism Crew ekosistemi üyesi.") ?: "") }
    var avatarBase64 by remember { mutableStateOf(prefs.getString("saved_avatar", "") ?: "") }
    var isUpdating by remember { mutableStateOf(false) }

    var isGridEnabled by remember { mutableStateOf(prefs.getBoolean("grid_enabled", true)) }
    var isNotifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }

    // Buluttan güncel Biyo ve Profil Fotosunu çek
    LaunchedEffect(currentUsername) {
        PrismBackend.fetchUserProfile(currentUsername, object : PrismBackend.ProfileDataCallback {
            override fun onLoaded(bio: String, remoteAvatar: String) {
                bioInput = bio
                prefs.edit().putString("saved_bio", bio).apply()
                if (remoteAvatar.isNotEmpty()) {
                    avatarBase64 = remoteAvatar
                    prefs.edit().putString("saved_avatar", remoteAvatar).apply()
                }
            }
        })
    }

    // Galeriden Fotoğraf Seçici
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val encoded = encodeUriToBase64(context, uri)
            if (encoded != null) {
                avatarBase64 = encoded
                prefs.edit().putString("saved_avatar", encoded).apply()
                showProfileToast(context, "Fotoğraf seçildi! Kaydetmeyi unutma.")
            } else {
                showProfileToast(context, "Fotoğraf okunamadı.")
            }
        }
    }

    val avatarBitmap = remember(avatarBase64) { decodeBase64ToBitmap(avatarBase64) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color.White)
            }
            Text(
                text = "Profil & Ayarlar",
                style = TextStyle(
                    brush = PrismTheme.PrismGradient,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TIKLANABİLİR PROFİL FOTOĞRAFI ALANI
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.PrismGradient)
                        .border(2.dp, PrismTheme.AccentCyan, CircleShape)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = "Profil Fotoğrafı",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = currentUsername.take(1).uppercase(),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Fotoğrafı değiştirmek için dokun",
                    fontSize = 11.sp,
                    color = PrismTheme.AccentCyan,
                    modifier = Modifier.clickable { imagePickerLauncher.launch("image/*") }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "@$currentUsername",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = bioInput.ifBlank { "Biyografi eklenmemiş." },
                    fontSize = 13.sp,
                    color = PrismTheme.TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "✓ Resmi Prism Portal Hesabı",
                    fontSize = 11.sp,
                    color = PrismTheme.AccentGreen
                )
            }
        }
                Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.BorderGlow)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Profilini Düzenle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = newNameInput,
                    onValueChange = { newNameInput = it },
                    label = { Text("Kullanıcı Adı") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrismTheme.PrimaryPurple) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bioInput,
                    onValueChange = { if (it.length <= 140) bioInput = it },
                    label = { Text("Biyografi (Maks. 140 karakter)") },
                    leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, tint = PrismTheme.AccentCyan) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmed = newNameInput.trim()
                        if (trimmed.length < 3) {
                            showProfileToast(context, "Kullanıcı adı en az 3 karakter olmalı!")
                            return@Button
                        }
                        isUpdating = true
                        PrismBackend.updateUserProfile(
                            oldUsername = currentUsername,
                            newUsername = trimmed,
                            bio = bioInput,
                            avatarBase64 = avatarBase64,
                            callback = object : PrismBackend.SimpleActionCallback {
                                override fun onDone(success: Boolean, message: String) {
                                    isUpdating = false
                                    showProfileToast(context, message)
                                    if (success) {
                                        prefs.edit()
                                            .putString("saved_username", trimmed)
                                            .putString("saved_bio", bioInput.trim())
                                            .putString("saved_avatar", avatarBase64)
                                            .apply()
                                        SystemAccountHelper.addSystemAccount(context, trimmed)
                                        onUsernameUpdated(trimmed)
                                    }
                                }
                            }
                        )
                    },
                    enabled = !isUpdating,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PrismTheme.ButtonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Profili Kaydet", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.BorderGlow)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Görünüm & Bildirim Ayarları",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hareketli Grid Arka Plan", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Siber kareli ızgara animasyonunu göster", color = PrismTheme.TextMuted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isGridEnabled,
                        onCheckedChange = {
                            isGridEnabled = it
                            prefs.edit().putBoolean("grid_enabled", it).apply()
                            onGridToggle(it)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Canlı Duyuru Bildirimleri", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Yeni duyurularda bildirim gönder", color = PrismTheme.TextMuted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isNotifEnabled,
                        onCheckedChange = {
                            isNotifEnabled = it
                            prefs.edit().putBoolean("notif_enabled", it).apply()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        NotificationHelper.showAnnouncementNotification(
                            context = context,
                            tag = "TEST",
                            title = "PrismPortal Bildirim Testi",
                            content = "Bildirim sistemin sorunsuz çalışıyor @$currentUsername!"
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PrismTheme.AccentCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test Bildirimi Gönder", color = Color.White, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLogout,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentPink.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, PrismTheme.AccentPink),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = PrismTheme.AccentPink, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Hesaptan Güvenli Çıkış Yap", color = PrismTheme.AccentPink, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Prism Portal v1.4 • Prism Crew (PCSL v1.0)",
            fontSize = 11.sp,
            color = PrismTheme.TextDim,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

private fun encodeUriToBase64(context: Context, uri: Uri): String? {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val original = BitmapFactory.decodeStream(input)
        input.close()
        // Veritabanında hızlı yüklenmesi için 220x220 boyutuna optimize et
        val scaled = Bitmap.createScaledBitmap(original, 220, 220, true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

private fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
    if (base64Str.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

private fun showProfileToast(context: Context, msg: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
}
