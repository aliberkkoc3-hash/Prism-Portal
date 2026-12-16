package com.prismcrew.prismPortal.ui.messages

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.DirectMessageItem
import com.prismcrew.prismPortal.states.PrismMemberItem
import com.prismcrew.prismPortal.ui.PrismTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatRoomView(
    currentUserId: String,
    partner: PrismMemberItem,
    onOpenPartnerProfile: () -> Unit,
    onBackToMembers: () -> Unit
) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf<List<DirectMessageItem>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var isPartnerTyping by remember { mutableStateOf(false) }
    var selectedMsg by remember { mutableStateOf<DirectMessageItem?>(null) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    fun loadMessages(scrollToBottom: Boolean = false) {
        PrismBackend.fetchConversation(currentUserId, partner.userId, object : PrismBackend.MessagesCallback {
            override fun onLoaded(list: List<DirectMessageItem>) {
                val hadNew = list.size > messages.size
                messages = list
                if ((scrollToBottom || hadNew) && list.isNotEmpty()) {
                    coroutineScope.launch { listState.scrollToItem(list.size - 1) }
                }
            }
            override fun onError(error: String) {}
        })
    }

    fun sendQuickOrText(rawText: String) {
        if (partner.isOutdated) return
        val clean = rawText.trim()
        if (clean.isEmpty() || isSending) return
        isSending = true
        PrismBackend.setTyping(currentUserId, "")
        PrismBackend.sendMessage(currentUserId, partner.userId, clean, object : PrismBackend.SimpleActionCallback {
            override fun onDone(success: Boolean, message: String) {
                isSending = false
                if (success) loadMessages(scrollToBottom = true)
            }
        })
    }

    LaunchedEffect(partner.userId) {
        loadMessages(scrollToBottom = true)
        while (true) {
            delay(2500L)
            loadMessages(scrollToBottom = false)
            PrismBackend.checkPartnerTyping(partner.userId, currentUserId) { typing ->
                isPartnerTyping = typing
            }
        }
    }

    if (selectedMsg != null) {
        val target = selectedMsg!!
        DeleteMessageDialog(
            message = target,
            isMine = target.senderId == currentUserId,
            onDeleteForEveryone = {
                selectedMsg = null
                messages = messages.filterNot { it.id == target.id }
                PrismBackend.deleteMessage(target.id, currentUserId, "everyone", object : PrismBackend.SimpleActionCallback {
                    override fun onDone(success: Boolean, message: String) {
                        Handler(Looper.getMainLooper()).post { Toast.makeText(context, "Herkesten silindi", Toast.LENGTH_SHORT).show() }
                        loadMessages(false)
                    }
                })
            },
            onDeleteForMe = {
                selectedMsg = null
                messages = messages.filterNot { it.id == target.id }
                PrismBackend.deleteMessage(target.id, currentUserId, "me", object : PrismBackend.SimpleActionCallback {
                    override fun onDone(success: Boolean, message: String) {
                        Handler(Looper.getMainLooper()).post { Toast.makeText(context, "Benden silindi", Toast.LENGTH_SHORT).show() }
                        loadMessages(false)
                    }
                })
            },
            onDismiss = { selectedMsg = null }
        )
    }
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        ChatTopBar(
            partner = partner,
            isPartnerTyping = isPartnerTyping,
            onOpenProfile = onOpenPartnerProfile,
            onBack = onBackToMembers
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (messages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (partner.isOutdated) "🔒 @${partner.username} güncel sürümü yüklediğinde sohbet açılacak."
                    else "👋 @${partner.username} kullanıcısına ilk mesajını gönder!",
                    fontSize = 13.sp,
                    color = if (partner.isOutdated) Color(0xFFFFB74D) else PrismTheme.TextMuted
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    MessageBubble(
                        msg = msg,
                        isMine = msg.senderId == currentUserId,
                        onLongClick = { selectedMsg = msg }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (partner.isOutdated) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF26160C)),
                border = BorderStroke(1.dp, Color(0xFFFFB74D).copy(alpha = 0.8f))
            ) {
                Text(
                    text = "🔒 @${partner.username} güncel sürümde olmadığı için mesaj gönderimi kilitlendi.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB74D),
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            val quickEmojis = listOf("👋 Selam!", "🔥", "🚀", "😂", "❤️", "👍")
            LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickEmojis) { item ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PrismTheme.CardDark.copy(alpha = 0.9f))
                            .border(1.dp, PrismTheme.BorderGlow, RoundedCornerShape(50))
                            .clickable { sendQuickOrText(item) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(text = item, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { newVal ->
                        inputText = newVal
                        if (newVal.isNotBlank()) PrismBackend.setTyping(currentUserId, partner.userId)
                        else PrismBackend.setTyping(currentUserId, "")
                    },
                    placeholder = { Text("Mesajını yaz...", fontSize = 13.sp, color = PrismTheme.TextMuted) },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                val canSend = inputText.isNotBlank() && !isSending
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (canSend) PrismTheme.ButtonGradient else Brush.linearGradient(listOf(PrismTheme.CardDark, PrismTheme.CardDark)))
                        .border(1.dp, if (canSend) PrismTheme.AccentCyan else PrismTheme.BorderDark, CircleShape)
                        .clickable(enabled = canSend) {
                            val msg = inputText
                            inputText = ""
                            sendQuickOrText(msg)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gönder", tint = if (canSend) Color.White else PrismTheme.TextMuted, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
