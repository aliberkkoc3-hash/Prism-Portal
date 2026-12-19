package com.prismcrew.prismPortal.ui.updates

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

data class UpdateFeatureItem(
    val badge: String,
    val title: String,
    val description: String,
    val accent: Color
)

@Composable
fun UpdateNoteCard(item: UpdateFeatureItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = item.accent,
                    modifier = Modifier
                        .background(item.accent.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.description,
                fontSize = 12.sp,
                color = PrismTheme.TextMuted,
                lineHeight = 17.sp
            )
        }
    }
}
