package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.messages.ChatRoomView
import com.prismcrew.prismPortal.ui.messages.MemberCard
import com.prismcrew.prismPortal.ui.messages.MemberProfileDialog
import com.prismcrew.prismPortal.ui.messages.MessagesTopBar
import kotlinx.coroutines.delay

@Composable
fun MessagesScreen(
    currentUserId: String,
    onBack: () -> Unit
) {
    var members by remember { mutableStateOf<List<PrismMemberItem>>(emptyList()) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Gelen Kutusu, 1: Keşfet
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var activeChatPartner by remember { mutableStateOf<PrismMemberItem?>(null) }
    var selectedProfileMember by remember { mutableStateOf<PrismMemberItem?>(null) }

    fun loadMembers(silent: Boolean = false) {
        if (!silent) isLoading = true
        PrismBackend.fetchMembers(currentUserId, object : PrismBackend.MembersCallback {
            override fun onLoaded(list: List<PrismMemberItem>) {
                members = list
                isLoading = false
            }
            override fun onError(error: String) {
                if (!silent) isLoading = false
            }
        })
    }

    fun handleToggleFollow(target: PrismMemberItem) {
        PrismBackend.toggleFollow(currentUserId, target.userId) { nowFollowing ->
            members = members.map {
                if (it.userId == target.userId) {
                    val updated = it.copy(
                        isFollowing = nowFollowing,
                        followersCount = if (nowFollowing) it.followersCount + 1 else (it.followersCount - 1).coerceAtLeast(0)
                    )
                    if (selectedProfileMember?.userId == target.userId) selectedProfileMember = updated
                    if (activeChatPartner?.userId == target.userId) activeChatPartner = updated
                    updated
                } else it
            }
        }
    }

    LaunchedEffect(currentUserId) {
        loadMembers(silent = false)
        while (true) {
            delay(5000L)
            if (activeChatPartner == null) loadMembers(silent = true)
        }
    }

    if (selectedProfileMember != null) {
        val target = selectedProfileMember!!
        MemberProfileDialog(
            member = target,
            showChatButton = activeChatPartner == null,
            onToggleFollow = { handleToggleFollow(target) },
            onOpenChat = { activeChatPartner = target },
            onDismiss = { selectedProfileMember = null }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (activeChatPartner != null) {
            ChatRoomView(
                currentUserId = currentUserId,
                partner = activeChatPartner!!,
                onOpenPartnerProfile = { selectedProfileMember = activeChatPartner },
                onBackToMembers = {
                    activeChatPartner = null
                    loadMembers(silent = false)
                }
            )
        } else {
            MessagesTopBar(onBack = onBack)

            Spacer(modifier = Modifier.height(10.dp))

            val totalUnread = members.sumOf { it.unreadCount }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { selectedTab = 0 },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 0) PrismTheme.AccentPink else PrismTheme.CardDark
                    ),
                    modifier = Modifier.weight(1f).height(42.dp)
                ) {
                    Text(
                        text = if (totalUnread > 0) "📩 Gelen Kutusu ($totalUnread)" else "📩 Gelen Kutusu",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = { selectedTab = 1 },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTab == 1) PrismTheme.ButtonPurple else PrismTheme.CardDark
                    ),
                    modifier = Modifier.weight(1f).height(42.dp)
                ) {
                    Text(
                        text = "🔍 Keşfet (${members.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = if (selectedTab == 0) "Sohbetlerde ara..." else "Prism üyesi ara (@kullanici)...",
                        fontSize = 13.sp
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrismTheme.AccentCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            val baseList = if (selectedTab == 0) {
                members
                    .filter { it.lastMessageId > 0L || it.unreadCount > 0 }
                    .sortedByDescending { it.lastMessageId }
            } else {
                members
            }

            val filtered = baseList.filter {
                it.username.contains(searchQuery.trim(), ignoreCase = true) ||
                it.bio.contains(searchQuery.trim(), ignoreCase = true)
            }

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrismTheme.AccentCyan)
                    }
                }
                filtered.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (selectedTab == 0) "Gelen kutun henüz boş. 'Keşfet' sekmesinden sohbet başlat!"
                            else "Eşleşen Prism üyesi bulunamadı.",
                            color = PrismTheme.TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.userId }) { member ->
                            MemberCard(
                                member = member,
                                isInboxMode = selectedTab == 0,
                                onViewProfile = { selectedProfileMember = member },
                                onToggleFollow = { handleToggleFollow(member) },
                                onOpenChat = { activeChatPartner = member }
                            )
                        }
                    }
                }
            }
        }
    }
}
