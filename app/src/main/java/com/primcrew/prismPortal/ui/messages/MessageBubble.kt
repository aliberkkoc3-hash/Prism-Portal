package com.prismcrew.prismPortal.ui.messages

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.states.DirectMessageItem
import com.prismcrew.prismPortal.ui.PrismTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    msg: DirectMessageItem,
    isMine: Boolean,
    onLongClick: () -> Unit
) {
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (isMine) 18.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 18.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 75.dp, max = 275.dp)
                .clip(bubbleShape)
                .background(
                    if (isMine) {
                        Brush.linearGradient(colors = listOf(Color(0xFF6A1B9A), Color(0xFFC2185B)))
                    } else {
                        Brush.linearGradient(colors = listOf(Color(0xFF14192E), Color(0xFF1A2038)))
                    }
                )
                .border(
                    1.dp,
                    if (isMine) PrismTheme.AccentPink.copy(alpha = 0.65f)
                    else PrismTheme.AccentCyan.copy(alpha = 0.35f),
                    bubbleShape
                )
                .combinedClickable(onClick = {}, onLongClick = onLongClick)
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Column {
                Text(
                    text = msg.content,
                    fontSize = 13.5.sp,
                    color = Color.White,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg.timeLabel,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    if (isMine) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (msg.isRead) "✓✓" else "✓",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (msg.isRead) PrismTheme.AccentCyan else Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
