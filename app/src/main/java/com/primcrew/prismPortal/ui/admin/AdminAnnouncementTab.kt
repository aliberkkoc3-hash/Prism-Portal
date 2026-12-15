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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminAnnouncementTab(
    adminUid: String,
    adminPassword: String,
    onShowMessage: (String) -> Unit
) {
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
            Text("Yeni Canlı Duyuru Yayınla", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = tagInput,
                onValueChange = { tagInput = it.uppercase() },
                label = { Text("Etiket (YENİ, ÖNEMLİ, GÜNCELLEME)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Duyuru Başlığı") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = contentInput,
                onValueChange = { contentInput = it },
                label = { Text("Duyuru Açıklaması") },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (titleInput.isBlank() || contentInput.isBlank()) {
                        onShowMessage("Başlık ve açıklama boş olamaz!")
                        return@Button
                    }
                    isSending = true
                    PrismBackend.adminPublishAnnouncement(
                        adminUid = adminUid,
                        adminPassword = adminPassword,
                        tag = tagInput.ifBlank { "DUYURU" },
                        title = titleInput,
                        content = contentInput,
                        date = todayStr,
                        callback = object : PrismBackend.SimpleActionCallback {
                            override fun onDone(success: Boolean, message: String) {
                                isSending = false
                                onShowMessage(message)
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
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(PrismTheme.ButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSending) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text("Duyuruyu Yayınla", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
