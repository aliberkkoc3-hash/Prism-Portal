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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.messages.ChatRoomView
import com.prismcrew.prismPortal.ui.messages.MemberCard
import com.prismcrew.prismPortal.ui.messages.MessagesTopBar

@Composable
fun MessagesScreen(
    currentUserId: String,
    onBack: () -> Unit
) {
    var members by remember { mutableStateOf<List<PrismMemberItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var activeChatPartner by remember { mutableStateOf<PrismMemberItem?>(null) }

    fun loadMembers() {
        isLoading = true
        PrismBackend.fetchMembers(currentUserId, object : PrismBackend.MembersCallback {
            override fun onLoaded(list: List<PrismMemberItem>) {
                members = list
                isLoading = false
            }
            override fun onError(error: String) {
                isLoading = false
            }
        })
    }

    LaunchedEffect(currentUserId) {
        loadMembers()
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
                onBackToMembers = {
                    activeChatPartner = null
                    loadMembers()
                }
            )
        } else {
            MessagesTopBar(onBack = onBack)

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Prism üyesi ara (@kullanici)...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrismTheme.AccentCyan) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            val filtered = members.filter {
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
                        Text("Eşleşen Prism üyesi bulunamadı.", color = PrismTheme.TextMuted, fontSize = 13.sp)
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
                                onToggleFollow = {
                                    PrismBackend.toggleFollow(currentUserId, member.userId) { nowFollowing ->
                                        members = members.map {
                                            if (it.userId == member.userId) {
                                                it.copy(
                                                    isFollowing = nowFollowing,
                                                    followersCount = if (nowFollowing) it.followersCount + 1 else (it.followersCount - 1).coerceAtLeast(0)
                                                )
                                            } else it
                                        }
                                    }
                                },
                                onOpenChat = {
                                    activeChatPartner = member
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
