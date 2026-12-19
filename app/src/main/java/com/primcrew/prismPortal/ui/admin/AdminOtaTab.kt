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
    var otaVersion by remember { mutableStateOf("") }
    var otaUrl by remember { mutableStateOf("") }
    var otaNotes by remember { mutableStateOf("") }
    var selectedDays by remember { mutableIntStateOf(3) }
    var isPublishingOta by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
        border = BorderStroke(1.dp, PrismTheme.BorderGlow)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Uygulama İçi OTA Güncelleme Yayınla",
                fontWeight = FontWeight.Bold,
                color = PrismTheme.AccentCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Supabase Storage 'releases' klasörüne yüklediğin imzalı APK bağlantısını ve zorunlu geçiş süresini (1-4 gün) belirle.",
                fontSize = 11.sp,
                color = PrismTheme.TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = otaVersion,
                onValueChange = { otaVersion = it },
                label = { Text("Yeni Sürüm Numarası (Örn: 2.0.2)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = otaUrl,
                onValueChange = { otaUrl = it },
                label = { Text("İmzalı APK İndirme Linki (Supabase Public URL)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = otaNotes,
                onValueChange = { otaNotes = it },
                label = { Text("Güncelleme Notları (Yenilikler)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
                        Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Otomatik Zorunlu Güncelleme Süresi (Mühlet):",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 2, 3, 4).forEach { day ->
                    val isSelected = selectedDays == day
                    Button(
                        onClick = { selectedDays = day },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) PrismTheme.AccentCyan else Color(0xFF0E1324)
                        ),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Text(
                            text = "$day Gün",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (otaVersion.isBlank() || otaUrl.isBlank()) {
                        onShowMessage("Sürüm ve APK linki boş bırakılamaz!")
                        return@Button
                    }
                    isPublishingOta = true
                    PrismBackend.adminPublishRelease(
                        adminUid = adminUid,
                        adminPassword = adminPassword,
                        version = otaVersion,
                        apkUrl = otaUrl,
                        notes = otaNotes.ifBlank { "Yeni özellikler ve performans iyileştirmeleri." },
                        deadlineDays = selectedDays,
                        callback = object : PrismBackend.SimpleActionCallback {
                            override fun onDone(success: Boolean, message: String) {
                                isPublishingOta = false
                                onShowMessage(message)
                                if (success) {
                                    otaVersion = ""
                                    otaUrl = ""
                                    otaNotes = ""
                                }
                            }
                        }
                    )
                },
                enabled = !isPublishingOta,
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(PrismTheme.ButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPublishingOta) "Yayınlanıyor..." else "OTA Güncellemesini Yayınla ($selectedDays Gün)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
