package com.prismcrew.prismPortal.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun ColumnScope.AnnouncementsFeed(
    announcements: List<AnnouncementItem>,
    isLoading: Boolean,
    errorMessage: String?
) {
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

    when {
        isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrismTheme.AccentCyan)
            }
        }
        errorMessage != null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = errorMessage, color = PrismTheme.AccentPink, fontSize = 13.sp)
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