package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AnnouncementItem
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(userEmail: String, onLogout: () -> Unit) {
    val username = userEmail
    var announcements by remember { mutableStateOf<List<AnnouncementItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadAnnouncements(silent: Boolean = false) {
        if (!silent) {
            isLoading = true
            errorMessage = null
        }
        PrismBackend.fetchAnnouncements(object : PrismBackend.AnnouncementsCallback {
            override fun onLoaded(list: List<AnnouncementItem>) {
                announcements = list
                isLoading = false
                errorMessage = null
            }

            override fun onError(error: String) {
                if (!silent) {
                    errorMessage = error
                    isLoading = false
                }
            }
        })
    }

    LaunchedEffect(Unit) {
        loadAnnouncements(silent = false)
        while (true) {
            delay(20_000L)
            loadAnnouncements(silent = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrismTheme.BgDark)
            .background(PrismTheme.BgRadialGlow)
            .padding(20.dp)
    ) {
        // ÜST BAR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prism Portal",
                style = TextStyle(
                    brush = PrismTheme.PrismGradient,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            )

            Row {
                IconButton(onClick = { loadAnnouncements(silent = false) }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Yenile",
                        tint = PrismTheme.AccentCyan
                    )
                }
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Çıkış Yap",
                        tint = PrismTheme.TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // KARŞILAMA BANNER'I (Prizma Kenarlıklı)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
            border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("Tekrar hoş geldin, ")
                        withStyle(
                            style = SpanStyle(
                                color = PrismTheme.AccentCyan,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("@$username")
                        }
                    },
                    fontSize = 18.sp,
                    color = PrismTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Prism ekosistemindeki son gelişmeleri aşağıdan takip edebilirsin.",
                    fontSize = 12.sp,
                    color = PrismTheme.TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // DUYURULAR BAŞLIĞI VE 20 SN NOTU
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Duyurular",
                    tint = PrismTheme.AccentPink,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Canlı Duyurular",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrismTheme.TextPrimary
                )
            }

            Text(
                text = "• 20 sn'de bir güncellenir",
                fontSize = 11.sp,
                color = PrismTheme.AccentGreen
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // DUYURU LİSTESİ
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrismTheme.AccentCyan)
                }
            }
            errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = errorMessage!!, color = PrismTheme.AccentPink, fontSize = 13.sp)
                }
            }
            announcements.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Henüz duyuru bulunmuyor.", color = PrismTheme.TextMuted, fontSize = 13.sp)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(announcements) { item ->
                        AnnouncementCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementCard(item: AnnouncementItem) {
    // Etikete göre dinamik vurgu rengi
    val tagColor = when (item.tag.uppercase()) {
        "YENİ" -> PrismTheme.AccentCyan
        "ÖNEMLİ", "UYARI" -> PrismTheme.AccentPink
        "GÜNCELLEME" -> PrismTheme.AccentGreen
        else -> PrismTheme.PrimaryPurple
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
        border = BorderStroke(1.dp, PrismTheme.BorderGlow)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tagColor,
                    modifier = Modifier
                        .background(tagColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    text = item.date,
                    fontSize = 11.sp,
                    color = PrismTheme.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrismTheme.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.content,
                fontSize = 13.sp,
                color = PrismTheme.TextMuted,
                lineHeight = 19.sp
            )
        }
    }
}
