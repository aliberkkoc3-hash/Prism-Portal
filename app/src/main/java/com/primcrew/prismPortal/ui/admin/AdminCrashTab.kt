package com.prismcrew.prismPortal.ui.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AdminCrashTab(
    crashList: List<CrashReportItem>,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    if (crashList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Harika! Henüz hiç çökme raporu yok.", color = PrismTheme.AccentGreen)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(crashList) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
                    border = BorderStroke(1.dp, PrismTheme.AccentPink.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("@${item.username} • ${item.deviceInfo}", fontWeight = FontWeight.Bold, color = PrismTheme.AccentPink, fontSize = 13.sp)
                                Text(item.dateStr, color = PrismTheme.TextMuted, fontSize = 11.sp)
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(item.report))
                                onShowMessage("Hata dökümü kopyalandı!")
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala", tint = PrismTheme.AccentCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.report.take(350) + if (item.report.length > 350) "..." else "",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = PrismTheme.TextPrimary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}
