package com.prismcrew.prismPortal.ui.dashboard

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun DashboardTopBar(
    username: String,
    avatarBitmap: Bitmap?,
    isAdmin: Boolean,
    onOpenProfile: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenLaws: () -> Unit,
    onOpenAdmin: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Portal",
            style = TextStyle(
                brush = PrismTheme.PrismGradient,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PrismTheme.PrismGradient)
                    .border(1.5.dp, PrismTheme.AccentCyan, CircleShape)
                    .clickable { onOpenProfile() },
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Profil ve Ayarlar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = username.take(1).uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            IconButton(onClick = onOpenMessages, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Prism DM",
                    tint = PrismTheme.AccentCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onOpenLaws, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = "Kanunlar ve Yaptırımlar",
                    tint = Color(0xFFFFB74D),
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isAdmin) {
                IconButton(onClick = onOpenAdmin, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Panel",
                        tint = PrismTheme.AccentPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Yenile",
                    tint = PrismTheme.AccentCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onLogout, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Çıkış Yap",
                    tint = PrismTheme.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
