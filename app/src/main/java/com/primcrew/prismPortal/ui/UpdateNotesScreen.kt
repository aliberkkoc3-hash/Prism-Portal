package com.prismcrew.prismPortal.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.updates.UpdateFeatureItem
import com.prismcrew.prismPortal.ui.updates.UpdateNoteCard

@Composable
fun UpdateNotesScreen(
    versionName: String = "2.0.2",
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    val features = remember {
        listOf(
            UpdateFeatureItem(
                badge = "YENİ • GÜVENLİK",
                title = "Prism Engine Code & Şifremi Unuttum",
                description = "Profiline özel 9 haneli Engine Code eklendi. Giriş ekranından e-posta ve Engine Code ile şifreni anında sıfırlayabilirsin.",
                accent = PrismTheme.AccentCyan
            ),
            UpdateFeatureItem(
                badge = "EKOSİSTEM",
                title = "Dashboard Erişimlerim Sekmesi",
                description = "Ana ekrandaki Erişimlerim sekmesinden Prism Crew, Prism Engine ve Prism Net yetki durumlarını anlık kontrol et.",
                accent = PrismTheme.AccentGreen
            ),
            UpdateFeatureItem(
                badge = "GELİŞMİŞ DM",
                title = "Gelen Kutusu, Canlı Yazıyor & Profil Kartı",
                description = "Okunmamış mesaj sayaçlı Gelen Kutusu, canlı 'yazıyor...' göstergesi ve tıklanabilir üye profil kartları eklendi.",
                accent = PrismTheme.AccentPink
            ),
            UpdateFeatureItem(
                badge = "AKILLI OTA",
                title = "Otomatik Geri Sayımlı Güncelleme",
                description = "Yeni sürümler için belirlenen mühlet sonunda uygulama kendini otomatik olarak en güncel sürüme yükseltir.",
                accent = Color(0xFFFFB74D)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(PrismTheme.CardHighlight)
                .border(1.5.dp, PrismTheme.AccentCyan, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Yenilikler",
                tint = PrismTheme.AccentCyan,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "GÜNCELLEME NOTLARI • v$versionName",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
            color = PrismTheme.AccentPink,
            modifier = Modifier
                .background(PrismTheme.AccentPink.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "PrismPortal v$versionName Yayında!",
            style = TextStyle(
                brush = PrismTheme.PrismGradient,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(features) { item ->
                UpdateNoteCard(item)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                prefs.edit().putBoolean("seen_update_notes_$versionName", true).apply()
                onContinue()
            },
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
                Text(
                    text = "Harika, Panele Geç!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
