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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun MemberCard(
    member: PrismMemberItem,
    isInboxMode: Boolean = false,
    onViewProfile: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenChat: () -> Unit
) {
    val avatarBitmap = remember(member.avatarBase64) {
        if (member.avatarBase64.isBlank()) null
        else try {
            val bytes = Base64.decode(member.avatarBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) { null }
    }

    val statusColor = when (member.statusType.lowercase()) {
        "online" -> PrismTheme.AccentGreen
        "idle" -> Color(0xFFFFB74D)
        else -> PrismTheme.TextMuted
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(
            if (member.unreadCount > 0) 1.5.dp else 1.dp,
            when {
                member.unreadCount > 0 -> PrismTheme.AccentPink
                member.statusType == "online" -> PrismTheme.AccentGreen.copy(alpha = 0.45f)
                else -> PrismTheme.BorderGlow
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { if (isInboxMode) onOpenChat() else onViewProfile() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clickable { onViewProfile() }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(PrismTheme.PrismGradient)
                                .border(1.5.dp, PrismTheme.AccentCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap.asImageBitmap(),
                                    contentDescription = member.username,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = member.username.take(1).uppercase(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                                .border(2.dp, PrismTheme.CardDark, CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "@${member.username}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (member.followsYou && !isInboxMode) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Seni Takip Ediyor",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrismTheme.AccentCyan,
                                        modifier = Modifier
                                            .background(PrismTheme.AccentCyan.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            if (member.unreadCount > 0) {
                                Text(
                                    text = "Yeni (${member.unreadCount})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(PrismTheme.AccentPink, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = member.statusLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor
                            )
                            Text(
                                text = " • ${member.followersCount} Takipçi",
                                fontSize = 11.sp,
                                color = PrismTheme.AccentPink,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (member.isOutdated) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⚠️ Güncel Sürümde Değil",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFB74D),
                                modifier = Modifier
                                    .background(Color(0xFFFFB74D).copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isInboxMode && member.lastMessage.isNotBlank()) "💬 ${member.lastMessage}" else member.bio,
                    fontSize = 12.sp,
                    fontWeight = if (member.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (member.unreadCount > 0) Color.White else PrismTheme.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (member.isFollowing) {
                    OutlinedButton(
                        onClick = onToggleFollow,
                        border = BorderStroke(1.dp, PrismTheme.AccentCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Default.PersonRemove, contentDescription = null, modifier = Modifier.size(15.dp), tint = PrismTheme.AccentCyan)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Takip Ediliyor", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrismTheme.AccentCyan)
                    }
                } else {
                    Button(
                        onClick = onToggleFollow,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.ButtonPurple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Takip Et", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Button(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentPink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isInboxMode) "Sohbeti Aç" else "Mesaj At",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
