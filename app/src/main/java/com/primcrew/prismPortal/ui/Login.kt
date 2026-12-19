package com.prismcrew.prismPortal.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.auth.AuthFormCard
import com.prismcrew.prismPortal.ui.auth.AuthHeader
import com.prismcrew.prismPortal.ui.auth.ForgotPasswordDialog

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
    var showForgotDialog by remember { mutableStateOf(false) }
    var localSuccessMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isLogin) {
        username = ""
        password = ""
        localSuccessMsg = null
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            onDismiss = { showForgotDialog = false },
            onSuccessMessage = { msg ->
                localSuccessMsg = msg
            }
        )
    }
        Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AuthHeader(isLogin = isLogin)

        Spacer(modifier = Modifier.height(26.dp))

        AuthFormCard(
            isLogin = isLogin,
            username = username,
            onUsernameChange = { username = it },
            email = email,
            onEmailChange = { email = it },
            password = password,
            onPasswordChange = { password = it },
            statusMessage = localSuccessMsg ?: statusMessage,
            isLoading = isLoading,
            onSubmit = {
                if (email.isBlank() || password.isBlank() || (!isLogin && username.isBlank())) {
                    onError("Lütfen tüm zorunlu alanları doldurun.")
                    return@AuthFormCard
                }
                if (!isLogin && username.trim().length < 3) {
                    onError("Kullanıcı adı en az 3 karakter olmalıdır.")
                    return@AuthFormCard
                }
                if (password.length < 6) {
                    onError("Şifre en az 6 karakter olmalıdır.")
                    return@AuthFormCard
                }

                isLoading = true
                if (isLogin) {
                    PrismBackend.login(email, password, object : PrismBackend.AuthCallback {
                        override fun onSuccess(userId: String, uname: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onAuthSuccess(userId, uname)
                            }
                        }

                        override fun onNeedsCode(userId: String, uname: String, token: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onNeedsCode(userId, uname, token)
                            }
                        }

                        override fun onError(error: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onError(error)
                            }
                        }
                    })
                } else {
                    PrismBackend.register(username, email, password, object : PrismBackend.AuthCallback {
                        override fun onSuccess(userId: String, msg: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onAuthSuccess(userId, msg)
                            }
                        }

                        override fun onNeedsCode(userId: String, uname: String, token: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onNeedsCode(userId, uname, token)
                            }
                        }

                        override fun onError(error: String) {
                            Handler(Looper.getMainLooper()).post {
                                isLoading = false
                                onError(error)
                            }
                        }
                    })
                }
            }
        )

        if (isLogin) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = { showForgotDialog = true },
                enabled = !isLoading
            ) {
                Text(
                    text = "🔑 Şifremi Unuttum?",
                    color = PrismTheme.AccentPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        TextButton(
            onClick = onSwitchMode,
            enabled = !isLoading
        ) {
            Text(
                text = if (isLogin) "Hesabın yok mu? Prism Ekibine Kayıt Ol"
                else "Zaten hesabın var mı? Giriş Yap",
                color = PrismTheme.AccentCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
