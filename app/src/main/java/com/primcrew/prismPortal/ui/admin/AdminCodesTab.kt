package com.prismcrew.prismPortal.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.RegisterCodeItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AdminCodesTab(
    adminUid: String,
    adminPassword: String,
    codeList: List<RegisterCodeItem>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    when {
        isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrismTheme.AccentCyan)
            }
        }
        codeList.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Henüz kayıt kodu talebi bulunmuyor.", color = PrismTheme.TextMuted)
            }
        }
        else -> {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(codeList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                        border = BorderStroke(
                            1.dp,
                            if (item.isVerified) PrismTheme.AccentGreen.copy(alpha = 0.4f)
                            else PrismTheme.AccentPink.copy(alpha = 0.6f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("@${item.username}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                                    Text(item.email, color = PrismTheme.TextMuted, fontSize = 12.sp)
                                }

                                Text(
                                    text = if (item.isVerified) "ONAYLI" else "BEKLİYOR",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isVerified) PrismTheme.AccentGreen else PrismTheme.AccentPink,
                                    modifier = Modifier
                                        .background(
                                            (if (item.isVerified) PrismTheme.AccentGreen else PrismTheme.AccentPink).copy(alpha = 0.15f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "KOD: ${item.code}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp,
                                    color = PrismTheme.AccentCyan
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(item.code))
                                            onShowMessage("${item.code} kopyalandı!")
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrismTheme.AccentCyan)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Kopyala", fontSize = 12.sp, color = Color.White)
                                    }

                                    if (!item.isVerified) {
                                        Button(
                                            onClick = {
                                                PrismBackend.adminApproveUser(adminUid, adminPassword, item.id, object : PrismBackend.SimpleActionCallback {
                                                    override fun onDone(success: Boolean, message: String) {
                                                        onShowMessage(message)
                                                        if (success) onRefresh()
                                                    }
                                                })
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentGreen),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("Onayla", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
