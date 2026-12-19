package com.prismcrew.prismPortal.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.UserAccessInfo
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AccessStatusTab(accessInfo: UserAccessInfo) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AccessItemCard(
                title = "Prism Crew Erişimi",
                codeKey = "has_crew_access",
                description = "Ana topluluk kanalları, ekip operasyonları ve Crew içeriklerine erişim yetkisi.",
                hasAccess = accessInfo.hasCrewAccess,
                icon = Icons.Default.Groups
            )
        }

        item {
            AccessItemCard(
                title = "Prism Engine Erişimi",
                codeKey = "has_engine_access",
                description = "Prism Engine geliştirici araçları, özel modüller ve motor altyapısına erişim yetkisi.",
                hasAccess = accessInfo.hasEngineAccess,
                icon = Icons.Default.Memory
            )
        }

        item {
            AccessItemCard(
                title = "Prism Net Erişimi",
                codeKey = "has_net_access",
                description = "Prism Net ağ servisleri, bulut bağlantıları ve özel sunucu geçitlerine erişim yetkisi.",
                hasAccess = accessInfo.hasNetAccess,
                icon = Icons.Default.Language
            )
        }
    }
}

@Composable
private fun AccessItemCard(
    title: String,
    codeKey: String,
    description: String,
    hasAccess: Boolean,
    icon: ImageVector
) {
    val statusColor = if (hasAccess) PrismTheme.AccentGreen else PrismTheme.AccentPink

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = title, tint = statusColor, modifier = Modifier.size(22.dp))
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(text = codeKey, fontSize = 10.5.sp, color = PrismTheme.TextMuted)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = if (hasAccess) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasAccess) "ERİŞİM VAR" else "ERİŞİM YOK",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = Color(0xFFD0D6EC),
                lineHeight = 17.sp
            )
        }
    }
}
