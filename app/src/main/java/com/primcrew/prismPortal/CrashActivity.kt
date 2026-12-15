package com.prismcrew.prismPortal

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.PrismGridBackground
import com.prismcrew.prismPortal.ui.PrismTheme

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = intent.getStringExtra("CRASH_REPORT") ?: "Bilinmeyen sistem hatası."

        setContent {
            val context = LocalContext.current
            var isSending by remember { mutableStateOf(false) }
            var isSent by remember { mutableStateOf(false) }

            MaterialTheme(colorScheme = PrismTheme.ColorScheme) {
                PrismGridBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = "Hata Raporu",
                            tint = PrismTheme.AccentPink,
                            modifier = Modifier.size(54.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Sistem Hatası Yakalandı",
                            style = TextStyle(
                                brush = PrismTheme.PrismGradient,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Beklenmedik bir hata oluştu. Raporu doğrudan Prism Crew ekibine iletebilirsin.",
                            fontSize = 12.sp,
                            color = PrismTheme.TextMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                            border = BorderStroke(1.dp, PrismTheme.AccentPink.copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = report,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = PrismTheme.TextPrimary,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (isSent || isSending) return@OutlinedButton
                                    isSending = true
                                    val prefs = context.getSharedPreferences("PrismPortalPrefs", MODE_PRIVATE)
                                    val uname = prefs.getString("saved_username", "Anonim") ?: "Anonim"
                                    val device = "${Build.MANUFACTURER} ${Build.MODEL}"

                                    PrismBackend.submitCrashReport(
                                        username = uname,
                                        deviceInfo = device,
                                        report = report,
                                        callback = object : PrismBackend.SimpleActionCallback {
                                            override fun onDone(success: Boolean, message: String) {
                                                Handler(Looper.getMainLooper()).post {
                                                    isSending = false
                                                    if (success) isSent = true
                                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = if (isSent) PrismTheme.AccentGreen else PrismTheme.AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isSending -> "Gönderiliyor..."
                                        isSent -> "✓ İletildi"
                                        else -> "Raporu Gönder"
                                    },
                                    color = if (isSent) PrismTheme.AccentGreen else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    val restartIntent = Intent(context, MainActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    }
                                    context.startActivity(restartIntent)
                                    finish()
                                },
                                contentPadding = PaddingValues(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(PrismTheme.ButtonGradient),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Yeniden Başlat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
