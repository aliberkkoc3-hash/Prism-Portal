package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend

@Composable
fun LoginScreen(
    isLogin: Boolean,
    statusMessage: String?,
    onSwitchMode: () -> Unit,
    onAuthSuccess: (String, String) -> Unit,
    onNeedsCode: (String, String, String) -> Unit,
    onError: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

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
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrismTheme.CardHighlight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChangeHistory,
                        contentDescription = "Prism Portal",
                        tint = PrismTheme.AccentCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Prism Portal",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isLogin) "Prism Crew, Prism Engine ve Prism Net dünyasına giriş yap" else "Tek hesapla tüm Prism ekosistemine katıl",
                    fontSize = 13.sp,
                    color = PrismTheme.TextMuted
                )

                Spacer(modifier = Modifier.height(26.dp))

                if (!isLogin) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Kullanıcı Adı") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrismTheme.PrimaryPurple) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-posta Adresi") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrismTheme.AccentCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Şifre") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrismTheme.AccentPink) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (statusMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = statusMessage,
                        color = PrismTheme.AccentCyan,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank() || (!isLogin && username.isBlank())) {
                            onError("Lütfen tüm alanları doldur knka!")
                            return@Button
                        }
                        isLoading = true
                        if (isLogin) {
                            PrismBackend.login(email.trim(), password.trim(), object : PrismBackend.AuthCallback {
                                override fun onSuccess(userId: String, username: String) {
                                    isLoading = false
                                    onAuthSuccess(userId, username)
                                }
                                override fun onNeedsCode(userId: String, username: String, token: String) {
                                    isLoading = false
                                    onNeedsCode(userId, username, token)
                                }
                                override fun onError(error: String) {
                                    isLoading = false
                                    onError(error)
                                }
                            })
                        } else {
                            PrismBackend.register(username.trim(), email.trim(), password.trim(), object : PrismBackend.AuthCallback {
                                override fun onSuccess(userId: String, username: String) {
                                    isLoading = false
                                    onAuthSuccess(userId, username)
                                }
                                override fun onNeedsCode(userId: String, username: String, token: String) {
                                    isLoading = false
                                    onNeedsCode(userId, username, token)
                                }
                                override fun onError(error: String) {
                                    isLoading = false
                                    onError(error)
                                }
                            })
                        }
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
                                text = if (isLogin) "PrismPortal ile Giriş Yap" else "PrismPortal Hesabı Oluştur",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(onClick = onSwitchMode) {
                    Text(
                        text = if (isLogin) "Hesabın yok mu? Hemen Kayıt Ol" else "Zaten hesabın var mı? Giriş Yap",
                        color = PrismTheme.AccentCyan,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}