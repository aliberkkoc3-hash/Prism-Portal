package com.prismcrew.prismPortal.ui.laws

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun LawsSanctionsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E0B16)),
        border = BorderStroke(1.5.dp, PrismTheme.AccentPink)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Yaptırımlar",
                    tint = PrismTheme.AccentPink,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RESMİ YAPTIRIMLAR VE CEZA TABLOSU",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = PrismTheme.AccentPink
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            SanctionRow(
                level = "1. DERECE İHLAL • DÜZEN BOZMA",
                penalty = "24 Saat - 7 Gün Geçici Askıya Alma (banned_until)",
                detail = "Gereksiz etiketleme, hafif flood veya sohbet akışını bozma.",
                badgeColor = PrismTheme.AccentCyan
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = PrismTheme.BorderDark)

            SanctionRow(
                level = "2. DERECE İHLAL • REKLAM & SABOTAJ",
                penalty = "15 Gün - 30 Gün Ağır Askıya Alma",
                detail = "İzinsiz tanıtım, spam saldırısı, yönetimi gereksiz meşgul etme.",
                badgeColor = Color(0xFFFFB74D)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = PrismTheme.BorderDark)

            SanctionRow(
                level = "3. DERECE AĞIR SUÇ • SIFIR TOLERANS",
                penalty = "SÜRESİZ KALICI BAN & SİSTEMDEN İHRAÇ",
                detail = "Küfür, hakaret, tehdit, doxxing, zararlı link, yan hesap veya açık istismarı.",
                badgeColor = PrismTheme.AccentPink
            )
        }
    }
}

@Composable
private fun SanctionRow(level: String, penalty: String, detail: String, badgeColor: Color) {
    Column {
        Text(
            text = level,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = badgeColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = penalty,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .background(badgeColor.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = detail,
            fontSize = 11.sp,
            color = PrismTheme.TextMuted,
            lineHeight = 15.sp
        )
    }
}
