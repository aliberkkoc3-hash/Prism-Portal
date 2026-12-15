package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.prismcrew.prismPortal.states.AppReleaseInfo

@Composable
fun OtaUpdateDialog(
    updateInfo: AppReleaseInfo,
    isDownloading: Boolean,
    progress: Int,
    onConfirmUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isDownloading,
            dismissOnClickOutside = !isDownloading
        )
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
            border = BorderStroke(1.5.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // NEON İKON ROZETİ
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.CardHighlight)
                        .border(1.5.dp, PrismTheme.AccentCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = "Güncelleme",
                        tint = PrismTheme.AccentCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // YENİ SÜRÜM ROZETİ
                Text(
                    text = "YENİ SÜRÜM • v${updateInfo.versionName}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                    color = PrismTheme.AccentPink,
                    modifier = Modifier
                        .background(PrismTheme.AccentPink.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "PrismPortal Güncellendi!",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // YENİLİKLER KUTUSU
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0B0E1A))
                        .border(1.dp, PrismTheme.BorderGlow, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Neler Yeni?",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrismTheme.AccentCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = updateInfo.releaseNotes.ifBlank {
                                "Performans iyileştirmeleri, güvenlik güncellemeleri ve yeni ekosistem özellikleri hazır!"
                            },
                            fontSize = 13.sp,
                            color = PrismTheme.TextPrimary,
                            lineHeight = 19.sp
                        )
                    }
                }

                // İNDİRME İLERLEME ÇUBUĞU
                if (isDownloading) {
                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Paket indiriliyor...",
                            fontSize = 12.sp,
                            color = PrismTheme.TextMuted
                        )
                        Text(
                            text = "%$progress",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrismTheme.AccentCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(PrismTheme.BorderDark)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((progress.coerceIn(0, 100)) / 100f)
                                .clip(RoundedCornerShape(50))
                                .background(PrismTheme.PrismGradient)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // ŞİMDİ GÜNCELLE GRADIENT BUTONU
                Button(
                    enabled = !isDownloading,
                    onClick = onConfirmUpdate,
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDownloading) "Yükleniyor..." else "Şimdi Güncelle",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                if (!isDownloading) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Daha Sonra Hatırlat",
                            fontSize = 12.sp,
                            color = PrismTheme.TextMuted
                        )
                    }
                }
            }
        }
    }
}
