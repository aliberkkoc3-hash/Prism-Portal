package com.prismcrew.prismPortal.ui.messages

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun ChatTopBar(
    partner: PrismMemberItem,
    isPartnerTyping: Boolean = false,
    onOpenProfile: () -> Unit = {},
    onBack: () -> Unit
) {
    val partnerBitmap = remember(partner.avatarBase64) {
        if (partner.avatarBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(partner.avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }

    val statusColor = when {
        isPartnerTyping -> PrismTheme.AccentCyan
        partner.statusType.lowercase() == "online" -> PrismTheme.AccentGreen
        partner.statusType.lowercase() == "idle" -> Color(0xFFFFB74D)
        else -> PrismTheme.TextMuted
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenProfile() }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(44.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(PrismTheme.PrismGradient)
                            .border(1.5.dp, PrismTheme.AccentCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (partnerBitmap != null) {
                            Image(
                                bitmap = partnerBitmap.asImageBitmap(),
                                contentDescription = partner.username,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = partner.username.take(1).uppercase(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                            .border(2.dp, PrismTheme.CardDark, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "@${partner.username}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isPartnerTyping) "✍️ yazıyor..." else partner.statusLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                    if (partner.isOutdated) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "⚠️ Güncel Sürümde Değil",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB74D)
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Koruma",
                tint = PrismTheme.AccentPink.copy(alpha = 0.85f),
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(18.dp)
            )
        }
    }
}
