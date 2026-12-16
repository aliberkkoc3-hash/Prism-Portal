package com.prismcrew.prismPortal.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AdminOtaTab(
    adminUid: String,
    adminPassword: String,
    onShowMessage: (String) -> Unit
) {
    var versionInput by remember { mutableStateOf("2.0.1") }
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
                label = { Text("Yeni Sürüm Numarası (Örn: 2.0.1)") },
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
                        onShowMessage("Sürüm numarası ve APK linki zorunludur!")
                        return@Button
                    }
                    isPublishing = true
                    PrismBackend.adminPublishRelease(
                        adminUid = adminUid,
                        adminPassword = adminPassword,
                        version = versionInput,
                        apkUrl = apkUrlInput,
                        notes = notesInput.ifBlank { "Yeni sürüm ve iyileştirmeler hazır!" },
                        callback = object : PrismBackend.SimpleActionCallback {
                            override fun onDone(success: Boolean, message: String) {
                                isPublishing = false
                                onShowMessage(message)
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
