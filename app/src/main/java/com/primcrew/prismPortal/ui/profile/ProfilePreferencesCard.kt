package com.prismcrew.prismPortal.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun ProfilePreferencesCard(
    isGridEnabled: Boolean,
    onGridToggle: (Boolean) -> Unit,
    isNotifEnabled: Boolean,
    onNotifToggle: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.BorderGlow)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Uygulama Tercihleri",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hareketli Grid Arka Plan", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text("Kayan siber ızgara efektini aç veya kapat", fontSize = 11.sp, color = PrismTheme.TextMuted)
                    }
                    Switch(
                        checked = isGridEnabled,
                        onCheckedChange = onGridToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrismTheme.ButtonPurple)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = PrismTheme.BorderDark)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Canlı Duyuru Bildirimleri", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text("Uygulama kapalıyken bile 5 sn'de bir anlık bildirim al", fontSize = 11.sp, color = PrismTheme.TextMuted)
                    }
                    Switch(
                        checked = isNotifEnabled,
                        onCheckedChange = onNotifToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrismTheme.AccentCyan)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onLogout,
            border = BorderStroke(1.dp, PrismTheme.AccentPink),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = PrismTheme.AccentPink, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Hesaptan Güvenli Çıkış Yap", color = PrismTheme.AccentPink, fontWeight = FontWeight.Bold)
        }
    }
}
