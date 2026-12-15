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
    var selectedTab by remember { mutableIntStateOf(0) }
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
                    text = "Kontrol Merkezi",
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
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) PrismTheme.ButtonPurple else PrismTheme.CardDark
                )
            ) {
                Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Kodlar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) PrismTheme.ButtonPurple else PrismTheme.CardDark
                )
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Duyuru", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = 2 },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 2) PrismTheme.AccentPink else PrismTheme.CardDark
                )
            ) {
                Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hatalar (${crashList.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
        if (selectedTab == 1) {
            var tagInput by remember { mutableStateOf("YENİ") }
            var titleInput by remember { mutableStateOf("") }
            var contentInput by remember { mutableStateOf("") }
            var isSending by remember { mutableStateOf(false) }

            val todayStr = remember {
                SimpleDateFormat("d MMMM yyyy", Locale("tr", "TR")).format(Date())
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Yeni Canlı Duyuru Yayınla",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yayınladığın duyuru 20 saniye içinde tüm kullanıcıların ekranına düşer.",
                        fontSize = 12.sp,
                        color = PrismTheme.TextMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it.uppercase() },
                        label = { Text("Etiket (YENİ, ÖNEMLİ, GÜNCELLEME)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Duyuru Başlığı") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = contentInput,
                        onValueChange = { contentInput = it },
                        label = { Text("Duyuru Açıklaması") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (titleInput.isBlank() || contentInput.isBlank()) {
                                showSafeToast(context, "Başlık ve açıklama boş olamaz!")
                                return@Button
                            }
                            isSending = true
                            PrismBackend.adminPublishAnnouncement(
                                adminUid = adminUid,
                                adminPassword = verifiedPassword,
                                tag = tagInput.ifBlank { "DUYURU" },
                                title = titleInput,
                                content = contentInput,
                                date = todayStr,
                                callback = object : PrismBackend.SimpleActionCallback {
                                    override fun onDone(success: Boolean, message: String) {
                                        isSending = false
                                        showSafeToast(context, message)
                                        if (success) {
                                            titleInput = ""
                                            contentInput = ""
                                        }
                                    }
                                }
                            )
                        },
                        enabled = !isSending,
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
                            if (isSending) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Duyuruyu Yayınla", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 2) {
            if (crashList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Helal Olsun Müq Bir Uygulama Kodlamışsın! Şanslısın Ki Çökme Raporu Yok.", color = PrismTheme.AccentGreen)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(crashList) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                            border = BorderStroke(1.dp, PrismTheme.AccentPink.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("@${item.username} • ${item.deviceInfo}", fontWeight = FontWeight.Bold, color = PrismTheme.AccentPink, fontSize = 13.sp)
                                        Text(item.dateStr, color = PrismTheme.TextMuted, fontSize = 11.sp)
                                    }

                                    IconButton(onClick = {
                                        clipboard.setText(AnnotatedString(item.report))
                                        showSafeToast(context, "Hata dökümü kopyalandı!")
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala", tint = PrismTheme.AccentCyan)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = item.report.take(350) + if (item.report.length > 350) "..." else "",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = PrismTheme.TextPrimary,
                                    lineHeight = 15.sp
                                )
                            }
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
