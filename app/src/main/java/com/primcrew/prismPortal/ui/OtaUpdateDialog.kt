package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
    remainingMillis: Long,
    isDownloading: Boolean,
    progress: Int,
    onConfirmUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val isMandatory = remainingMillis <= 0L

    // Süre dolduysa kullanıcıdan onay beklemeden indirmeyi OTOMATİK başlat!
    LaunchedEffect(isMandatory) {
        if (isMandatory && !isDownloading) {
            onConfirmUpdate()
        }
    }

    val remainingText = if (isMandatory) {
        "Süre doldu! Otomatik güncelleme başlatıldı..."
    } else {
        val totalHours = remainingMillis / (1000L * 60 * 60)
        val days = totalHours / 24
        val hours = totalHours % 24
        if (days > 0) "Zorunlu güncellemeye: $days gün $hours saat kaldı"
        else "Zorunlu güncellemeye: $hours saat kaldı"
    }

    Dialog(
        onDismissRequest = { if (!isDownloading && !isMandatory) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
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
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.CardHighlight)
                        .border(1.5.dp, PrismTheme.AccentCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "Güncelleme",
                        tint = PrismTheme.AccentCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isMandatory) "ZORUNLU OTOMATİK GÜNCELLEME" else "YENİ SÜRÜM MEVCUT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp,
                    color = PrismTheme.AccentPink,
                    modifier = Modifier
                        .background(PrismTheme.AccentPink.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "PrismPortal v${updateInfo.versionName}",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = remainingText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isMandatory) PrismTheme.AccentPink else Color(0xFFFFB74D),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = updateInfo.releaseNotes,
                    fontSize = 12.5.sp,
                    color = PrismTheme.TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        color = PrismTheme.AccentCyan,
                        trackColor = PrismTheme.BorderDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Otomatik indiriliyor... %$progress",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrismTheme.AccentCyan
                    )
                } else {
                    Button(
                        onClick = onConfirmUpdate,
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
                            Text(
                                text = "Hemen Güncelle ve Kur",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (!isMandatory) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = onDismiss) {
                            Text("Daha Sonra", color = PrismTheme.TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
