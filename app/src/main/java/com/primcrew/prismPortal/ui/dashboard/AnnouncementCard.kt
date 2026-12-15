package com.prismcrew.prismPortal.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
fun AnnouncementCard(item: AnnouncementItem) {
    val tagColor = when (item.tag.uppercase()) {
        "YENİ" -> PrismTheme.AccentCyan
        "ÖNEMLİ", "UYARI" -> PrismTheme.AccentPink
        "GÜNCELLEME" -> PrismTheme.AccentGreen
        else -> PrismTheme.PrimaryPurple
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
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

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val seenCount = item.seenBy.size
                if (seenCount > 0) {
                    Text(
                        text = "✓✓ Görüldü • $seenCount kişi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrismTheme.AccentCyan
                    )
                } else {
                    Text(
                        text = "✓ Gönderildi",
                        fontSize = 11.sp,
                        color = PrismTheme.TextDim
                    )
                }
            }
        }
    }
}
