package com.prismcrew.prismPortal.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AdminUserItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AdminUsersTab(
    adminUid: String,
    adminPassword: String,
    userList: List<AdminUserItem>,
    onRefresh: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUser by remember { mutableStateOf<AdminUserItem?>(null) }

    if (selectedUser != null) {
        val target = selectedUser!!
        var nameInput by remember { mutableStateOf(target.username) }
        var bioInput by remember { mutableStateOf(target.bio) }
        var reasonInput by remember { mutableStateOf("") }

        fun runAction(action: String, value: String) {
            selectedUser = null
            PrismBackend.adminManageUser(adminUid, adminPassword, target.userId, action, value, object : PrismBackend.SimpleActionCallback {
                override fun onDone(success: Boolean, message: String) {
                    onShowMessage(message)
                    if (success) onRefresh()
                }
            })
        }

        AlertDialog(
            onDismissRequest = { selectedUser = null },
            containerColor = PrismTheme.CardDark,
            title = {
                Text("@${target.username} Yönetimi", fontWeight = FontWeight.ExtraBold, color = PrismTheme.AccentCyan)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Yeni Kullanıcı Adı", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { runAction("rename", nameInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.ButtonPurple),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("Adını Güncelle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Yeni Biyografi", fontSize = 12.sp) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { runAction("bio", bioInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentCyan),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Text("Biyografiyi Güncelle", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }

                    HorizontalDivider(color = PrismTheme.BorderDark)

                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = { Text("Yaptırım Sebebi (Opsiyonel)", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { runAction("ban_24h", reasonInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D)),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                            Text("24 Saat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Button(
                            onClick = { runAction("ban_7d", reasonInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8A65)),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                            Text("7 Gün", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Button(
                            onClick = { runAction("ban_perm", reasonInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentPink),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                            Text("Süresiz Ban", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        if (target.isBanned) {
                            OutlinedButton(
                                onClick = { runAction("unban", "") },
                                border = BorderStroke(1.dp, PrismTheme.AccentGreen),
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Text("Banı Kaldır", fontSize = 11.sp, color = PrismTheme.AccentGreen)
                            }
                        }
                        OutlinedButton(
                            onClick = { runAction("reset_laws", "") },
                            border = BorderStroke(1.dp, PrismTheme.TextMuted),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                            Text("Kanun Sıfırla", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) {
                    Text("Kapat", color = PrismTheme.TextMuted)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Üye ara (@kullanici)...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrismTheme.AccentCyan) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        val filtered = userList.filter {
            it.username.contains(searchQuery.trim(), ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Üye bulunamadı.", color = PrismTheme.TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.userId }) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                        border = BorderStroke(
                            1.dp,
                            if (user.isBanned) PrismTheme.AccentPink else PrismTheme.BorderGlow
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("@${user.username}", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 15.sp)
                                    Text(
                                        text = "Sürüm: v${user.appVersion} • ${if (user.acceptedLaws) "✅ Kanun Onaylı" else "⚠️ Kanun Bekliyor"}",
                                        fontSize = 11.sp,
                                        color = if (user.acceptedLaws) PrismTheme.AccentCyan else Color(0xFFFFB74D)
                                    )
                                }

                                Button(
                                    onClick = { selectedUser = user },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.ButtonPurple),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Yönet", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = user.bio,
                                fontSize = 12.sp,
                                color = PrismTheme.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (user.isBanned) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(PrismTheme.AccentPink.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Default.Block, contentDescription = null, tint = PrismTheme.AccentPink, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("YASAKLI: ${user.banReason}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = PrismTheme.AccentPink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
