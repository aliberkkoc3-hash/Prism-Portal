package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend

@Composable
fun RegisterCodeScreen(
    userId: String,
    username: String,
    token: String,
    onVerifiedSuccess: (String, String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "RegisterCode",
                        tint = PrismTheme.AccentPink,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "KAYIT KODUN NEDİR?",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Merhaba @$username! Hesabının aktifleşmesi için Prism Crew yöneticisinden aldığın 6 haneli onay kodunu gir.",
                    fontSize = 13.sp,
                    color = PrismTheme.TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { if (it.length <= 6) codeInput = it },
                    label = { Text("6 Haneli Kayıt Kodun ") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = PrismTheme.AccentCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        color = PrismTheme.AccentPink,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        if (codeInput.length < 6) {
                            errorMessage = "Lütfen 6 haneli kodu eksiksiz gir knka!"
                            return@Button
                        }
                        isLoading = true
                        errorMessage = null
                        PrismBackend.verifyRegisterCode(
                            userId = userId,
                            username = username,
                            inputCode = codeInput,
                            token = token,
                            callback = object : PrismBackend.CodeVerifyCallback {
                                override fun onVerified(verifiedUserId: String, verifiedUsername: String) {
                                    isLoading = false
                                    onVerifiedSuccess(verifiedUserId, verifiedUsername)
                                }
                                override fun onError(error: String) {
                                    isLoading = false
                                    errorMessage = error
                                }
                            }
                        )
                    },
                    enabled = !isLoading,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PrismTheme.ButtonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "Kodu Doğrula ve Giriş Yap",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(onClick = onBackToLogin) {
                    Text(
                        text = "Farklı bir hesapla giriş yap",
                        color = PrismTheme.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
