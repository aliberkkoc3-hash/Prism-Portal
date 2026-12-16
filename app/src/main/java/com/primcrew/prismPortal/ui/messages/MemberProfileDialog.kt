package com.prismcrew.prismPortal.ui.messages

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun MemberProfileDialog(
    member: PrismMemberItem,
    showChatButton: Boolean = true,
    onToggleFollow: () -> Unit,
    onOpenChat: () -> Unit,
    onDismiss: () -> Unit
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

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
            border = BorderStroke(1.5.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = PrismTheme.TextMuted)
                    }
                }

                Box(modifier = Modifier.size(92.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(PrismTheme.PrismGradient)
                            .border(2.dp, PrismTheme.AccentCyan, CircleShape),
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
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                            .border(3.dp, PrismTheme.CardDark, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "@${member.username}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = member.statusLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = statusColor)

                if (member.followsYou) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Seni Takip Ediyor",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrismTheme.AccentCyan,
                        modifier = Modifier
                            .background(PrismTheme.AccentCyan.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0B0E1A))
                        .border(1.dp, PrismTheme.BorderGlow, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "${member.followersCount} Takipçi", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = PrismTheme.AccentPink)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = member.bio, fontSize = 12.5.sp, color = Color(0xFFE0E4F5), textAlign = TextAlign.Center, lineHeight = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (member.isFollowing) {
                        OutlinedButton(
                            onClick = onToggleFollow,
                            border = BorderStroke(1.dp, PrismTheme.AccentCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.PersonRemove, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrismTheme.AccentCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Takip Ediliyor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrismTheme.AccentCyan)
                        }
                    } else {
                        Button(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.ButtonPurple),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Takip Et", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    if (showChatButton) {
                        Button(
                            onClick = { onDismiss(); onOpenChat() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentPink),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mesaj At", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
