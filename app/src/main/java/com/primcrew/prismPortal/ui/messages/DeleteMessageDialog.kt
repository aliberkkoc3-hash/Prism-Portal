package com.prismcrew.prismPortal.ui.messages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.DirectMessageItem
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun DeleteMessageDialog(
    message: DirectMessageItem,
    isMine: Boolean,
    onDeleteForEveryone: () -> Unit,
    onDeleteForMe: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PrismTheme.CardDark,
        icon = {
            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = PrismTheme.AccentPink, modifier = Modifier.size(32.dp))
        },
        title = {
            Text("Mesajı Sil", fontWeight = FontWeight.ExtraBold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "\"${message.content.take(60)}${if (message.content.length > 60) "..." else ""}\"",
                    fontSize = 12.sp,
                    color = PrismTheme.TextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (isMine) {
                    Button(
                        onClick = onDeleteForEveryone,
                        colors = ButtonDefaults.buttonColors(containerColor = PrismTheme.AccentPink),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Herkesten Sil", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                OutlinedButton(
                    onClick = onDeleteForMe,
                    border = BorderStroke(1.dp, PrismTheme.AccentCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Benden Sil", fontWeight = FontWeight.Bold, color = PrismTheme.AccentCyan)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = PrismTheme.TextMuted)
            }
        }
    )
}
