package com.prismcrew.prismPortal.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.laws.LawsHeader
import com.prismcrew.prismPortal.ui.laws.LawsRulesList
import kotlinx.coroutines.delay

@Composable
fun LawsScreen(
    userId: String,
    isReadOnly: Boolean = false,
    onLawsAccepted: () -> Unit,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    var hasScrolledToBottom by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(if (isReadOnly) 0 else 8) }
    var isChecked by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(isReadOnly) {
        if (!isReadOnly) {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    val canInteractWithCheckbox = hasScrolledToBottom && remainingSeconds == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (isReadOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Anayasa & Yaptırımlar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrismTheme.AccentCyan
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        LawsHeader()

        Spacer(modifier = Modifier.height(14.dp))

        LawsRulesList(
            onReachedBottom = { hasScrolledToBottom = true }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isReadOnly) {
            Button(
                onClick = onBack,
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrismTheme.ButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Panele Geri Dön",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canInteractWithCheckbox && !isSubmitting) {
                        isChecked = !isChecked
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
                border = BorderStroke(
                    1.dp,
                    when {
                        isChecked -> PrismTheme.AccentGreen
                        canInteractWithCheckbox -> PrismTheme.AccentCyan
                        else -> PrismTheme.BorderDark
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        enabled = canInteractWithCheckbox && !isSubmitting,
                        onCheckedChange = { isChecked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = PrismTheme.AccentGreen,
                            uncheckedColor = PrismTheme.AccentPink
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            !hasScrolledToBottom -> "Onay kutusunu açmak için tüm kanunları ve yaptırımlar tablosunu en aşağıya kadar kaydırın."
                            remainingSeconds > 0 -> "Lütfen yaptırımları inceleyin... (${remainingSeconds} sn kaldı)"
                            else -> "7 Bölüm, 27 Madde ve tüm Yaptırımları okudum, anladım ve kayıtsız şartsız kabul ediyorum."
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (canInteractWithCheckbox) Color.White else PrismTheme.TextMuted,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    isSubmitting = true
                    PrismBackend.acceptPrismLaws(userId, object : PrismBackend.SimpleActionCallback {
                        override fun onDone(success: Boolean, message: String) {
                            Handler(Looper.getMainLooper()).post {
                                isSubmitting = false
                                prefs.edit().putBoolean("laws_accepted_$userId", true).apply()
                                onLawsAccepted()
                            }
                        }
                    })
                },
                enabled = isChecked && !isSubmitting,
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = PrismTheme.CardDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isChecked) PrismTheme.ButtonGradient
                            else SolidColor(PrismTheme.BorderDark)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = when {
                                !hasScrolledToBottom -> "Önce En Aşağıya Kadar Okuyun"
                                remainingSeconds > 0 -> "Okuma Süresi (${remainingSeconds} sn)"
                                !isChecked -> "Onay Kutusunu İşaretleyin"
                                else -> "Kanunları ve Yaptırımları Kabul Et"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isChecked) Color.White else PrismTheme.TextMuted
                        )
                    }
                }
            }
        }
    }
}
