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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.core.service.PrismLiveService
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

    var usernameInput by remember { mutableStateOf(currentUsername) }
    var bioInput by remember { mutableStateOf(prefs.getString("saved_bio", "Prism Crew ekosistemi üyesi.") ?: "") }
    var avatarBase64 by remember { mutableStateOf(prefs.getString("saved_avatar", "") ?: "") }
    var isGridEnabled by remember { mutableStateOf(prefs.getBoolean("grid_enabled", true)) }
    var isNotifEnabled by remember { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var isSaving by remember { mutableStateOf(false) }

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
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.PrismGradient)
                        .border(2.dp, PrismTheme.AccentCyan, CircleShape)
                        .clickable { imagePicker.launch("image/*") },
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
                            text = usernameInput.take(1).uppercase(),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PrismTheme.CardDark)
                            .border(1.dp, PrismTheme.AccentCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Fotoğraf Değiştir",
                            tint = PrismTheme.AccentCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Fotoğraf değiştirmek için dokun",
                    fontSize = 11.sp,
                    color = PrismTheme.AccentCyan
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = { usernameInput = it },
                    label = { Text("Kullanıcı Adı") },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = PrismTheme.PrimaryPurple) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bioInput,
                    onValueChange = { if (it.length <= 140) bioInput = it },
                    label = { Text("Biyografi (Maks. 140 karakter)") },
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = PrismTheme.AccentCyan) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val cleanName = usernameInput.trim()
                        if (cleanName.length < 3) {
                            Toast.makeText(context, "Kullanıcı adı en az 3 karakter olmalı!", Toast.LENGTH_SHORT).show()
                            return@Button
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
                    },
                    enabled = !isSaving,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(14.dp),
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
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Profili Kaydet", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.BorderGlow)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Uygulama Tercihleri",
                    fontSize = 15.sp,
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
                        Text("Hareketli Grid Arka Plan", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text("Kayan siber ızgara efektini aç veya kapat", fontSize = 11.sp, color = PrismTheme.TextMuted)
                    }
                    Switch(
                        checked = isGridEnabled,
                        onCheckedChange = { checked ->
                            isGridEnabled = checked
                            prefs.edit().putBoolean("grid_enabled", checked).apply()
                            onGridToggle(checked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrismTheme.ButtonPurple)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = PrismTheme.BorderDark)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Canlı Duyuru Bildirimleri", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text("Uygulama kapalıyken bile 5 sn'de bir anlık bildirim al", fontSize = 11.sp, color = PrismTheme.TextMuted)
                    }
                    Switch(
                        checked = isNotifEnabled,
                        onCheckedChange = { checked ->
                            isNotifEnabled = checked
                            prefs.edit().putBoolean("notif_enabled", checked).apply()
                            if (checked) {
                                PrismLiveService.start(context)
                            } else {
                                PrismLiveService.stop(context)
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrismTheme.AccentCyan)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onLogout,
            border = BorderStroke(1.dp, PrismTheme.AccentPink),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = PrismTheme.AccentPink, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Hesaptan Güvenli Çıkış Yap", color = PrismTheme.AccentPink, fontWeight = FontWeight.Bold)
        }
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
