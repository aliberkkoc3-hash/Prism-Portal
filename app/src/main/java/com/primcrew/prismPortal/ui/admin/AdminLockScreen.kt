package com.prismcrew.prismPortal.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun AdminLockScreen(
    adminUid: String,
    onUnlocked: (String) -> Unit,
    onBack: () -> Unit
) {
    var passwordInput by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
            border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrismTheme.CardHighlight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Admin Güvenlik",
                        tint = PrismTheme.AccentPink,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ADMIN DOĞRULAMA",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Yönetici paneline erişmek için özel Admin şifreni gir.",
                    fontSize = 13.sp,
                    color = PrismTheme.TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Gizli Admin Şifresi") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrismTheme.AccentPink) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (authError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = authError!!, color = PrismTheme.AccentPink, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (passwordInput.isBlank()) {
                            authError = "Lütfen şifreyi gir knka!"
                            return@Button
                        }
                        isVerifying = true
                        authError = null
                        PrismBackend.verifyAdminPassword(adminUid, passwordInput, object : PrismBackend.SimpleActionCallback {
                            override fun onDone(success: Boolean, message: String) {
                                isVerifying = false
                                if (success) onUnlocked(passwordInput)
                                else authError = message
                            }
                        })
                    },
                    enabled = !isVerifying,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(PrismTheme.ButtonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isVerifying) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Kilidi Aç", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = onBack) {
                    Text("Panele Geri Dön", color = PrismTheme.TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
