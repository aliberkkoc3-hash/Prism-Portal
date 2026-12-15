package com.prismcrew.prismPortal.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.states.RegisterCodeItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(adminUid: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var isUnlocked by remember { mutableStateOf(false) }
    var verifiedPassword by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    if (!isUnlocked) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(PrismTheme.CardHighlight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Admin Güvenlik",
                            tint = PrismTheme.AccentPink,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "ADMIN DOĞRULAMA",
                        style = TextStyle(
                            brush = PrismTheme.PrismGradient,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Yönetici paneline erişmek için özel Admin şifreni gir.",
                        fontSize = 13.sp,
                        color = PrismTheme.TextMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Admin Şifresi") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrismTheme.AccentPink) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (authError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = authError!!, color = PrismTheme.AccentPink, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (passwordInput.isBlank()) {
                                authError = "Lütfen şifreyi gir knka!"
                                return@Button
                            }
                            isVerifying = true
                            authError = null
                            PrismBackend.verifyAdminPassword(adminUid, passwordInput, object : PrismBackend.SimpleActionCallback {
                                override fun onDone(success: Boolean, message: String) {
                                    isVerifying = false
                                    if (success) {
                                        verifiedPassword = passwordInput
                                        isUnlocked = true
                                    } else {
                                        authError = message
                                    }
                                }
                            })
                        },
                        enabled = !isVerifying,
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PrismTheme.ButtonGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Kilidi Aç", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = onBack) {
                        Text("Panele Geri Dön", color = PrismTheme.TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }
        return
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Kodlar, 1: Duyuru, 2: Hatalar, 3: OTA
    var codeList by remember { mutableStateOf<List<RegisterCodeItem>>(emptyList()) }
    var crashList by remember { mutableStateOf<List<CrashReportItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadAllData() {
        isLoading = true
        PrismBackend.adminFetchCodes(adminUid, verifiedPassword, object : PrismBackend.AdminCodesCallback {
            override fun onLoaded(list: List<RegisterCodeItem>) {
                codeList = list
                isLoading = false
            }
            override fun onError(error: String) {
                isLoading = false
                showSafeToast(context, error)
            }
        })
        PrismBackend.adminFetchCrashReports(adminUid, verifiedPassword, object : PrismBackend.AdminCrashCallback {
            override fun onLoaded(list: List<CrashReportItem>) {
                crashList = list
            }
            override fun onError(error: String) {}
        })
    }

    LaunchedEffect(Unit) {
        loadAllData()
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
                Text(
                    text = "Admin Kontrol Merkezi",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            IconButton(onClick = { loadAllData() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Yenile", tint = PrismTheme.AccentCyan)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) PrismTheme.ButtonPurple else PrismTheme.CardDark
                )
            ) {
                Text("Kodlar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) PrismTheme.ButtonPurple else PrismTheme.CardDark
                )
            ) {
                Text("Duyuru", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = 2 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 2) PrismTheme.AccentPink else PrismTheme.CardDark
                )
            ) {
                Text("Hata (${crashList.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = 3 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 3) PrismTheme.AccentCyan else PrismTheme.CardDark
                )
            ) {
                Text(
                    "OTA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == 3) Color.Black else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (selectedTab == 0) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrismTheme.AccentCyan)
                }
            } else if (codeList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Henüz kayıt kodu talebi bulunmuyor.", color = PrismTheme.TextMuted)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(codeList) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                            border = BorderStroke(
                                1.dp,
                                if (item.isVerified) PrismTheme.AccentGreen.copy(alpha = 0.4f)
                                else PrismTheme.AccentPink.copy(alpha = 0.6f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("@${item.username}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                                        Text(item.email, color = PrismTheme.TextMuted, fontSize = 12.sp)
                                    }

                                    Text(
                                        text = if (item.isVerified) "ONAYLI" else "BEKLİYOR",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isVerified) PrismTheme.AccentGreen else PrismTheme.AccentPink,
                                        modifier = Modifier
                                            .background(
                                                (if (item.isVerified) PrismTheme.AccentGreen else PrismTheme.AccentPink).copy(alpha = 0.15f),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "KOD: ${item.code}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                        color = PrismTheme.AccentCyan
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(item.code))
                                                showSafeToast(context, "${item.code} kopyalandı!")
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrismTheme.AccentCyan)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Kopyala", fontSize = 12.sp, color = Color.White)
                                        }

                                        if (!item.isVerified) {
                                            Button(
                                                onClick = {
                                                    PrismBackend.adminApproveUser(adminUid, verifiedPassword, item.id, object : PrismBackend.SimpleActionCallback {
                                                        override fun onDone(success: Boolean, message: String) {
                                                            showSafeToast(context, message)
                                                            if (success) loadAllData()
                                                        }
                                                    })
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentGreen),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Onayla", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (selectedTab == 3) {
            var versionInput by remember { mutableStateOf("2.0.0") }
            var apkUrlInput by remember { mutableStateOf("") }
            var notesInput by remember { mutableStateOf("") }
            var isPublishing by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("OTA Uygulama Güncellemesi Yayınla", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Supabase Storage'a yüklediğin APK linkini gir; tüm kullanıcılara otomatik güncelleme penceresi düşsün.",
                        fontSize = 12.sp,
                        color = PrismTheme.TextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = versionInput,
                        onValueChange = { versionInput = it },
                        label = { Text("Yeni Sürüm Numarası (Örn: 2.0.0)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = apkUrlInput,
                        onValueChange = { apkUrlInput = it },
                        label = { Text("Direkt APK İndirme Linki (Supabase Storage)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Yenilikler / Sürüm Notu") },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (versionInput.isBlank() || apkUrlInput.isBlank()) {
                                showSafeToast(context, "Sürüm numarası ve APK linki zorunludur!")
                                return@Button
                            }
                            isPublishing = true
                            PrismBackend.adminPublishRelease(
                                adminUid = adminUid,
                                adminPassword = verifiedPassword,
                                version = versionInput,
                                apkUrl = apkUrlInput,
                                notes = notesInput.ifBlank { "Yeni sürüm ve iyileştirmeler hazır!" },
                                callback = object : PrismBackend.SimpleActionCallback {
                                    override fun onDone(success: Boolean, message: String) {
                                        isPublishing = false
                                        showSafeToast(context, message)
                                        if (success) {
                                            apkUrlInput = ""
                                            notesInput = ""
                                        }
                                    }
                                }
                            )
                        },
                        enabled = !isPublishing,
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(PrismTheme.ButtonGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPublishing) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            else Text("OTA Güncellemesini Yayınla", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

private fun showSafeToast(context: Context, msg: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
}
