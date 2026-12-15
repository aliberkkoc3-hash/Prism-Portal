package com.prismcrew.prismPortal.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.auth.AuthActions
import com.prismcrew.prismPortal.ui.auth.AuthFormFields
import com.prismcrew.prismPortal.ui.auth.AuthHeader

@Composable
fun LoginScreen(
    isLogin: Boolean,
    statusMessage: String? = null,
    onSwitchMode: () -> Unit,
    onAuthSuccess: (String, String) -> Unit,
    onNeedsCode: (String, String, String) -> Unit,
    onError: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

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
                AuthHeader(isLogin = isLogin)

                Spacer(modifier = Modifier.height(24.dp))

                AuthFormFields(
                    isLogin = isLogin,
                    username = username,
                    onUsernameChange = { username = it },
                    email = email,
                    onEmailChange = { email = it },
                    password = password,
                    onPasswordChange = { password = it },
                    errorMessage = localError,
                    statusMessage = statusMessage
                )

                Spacer(modifier = Modifier.height(22.dp))

                AuthActions(
                    isLogin = isLogin,
                    isLoading = isLoading,
                    onSwitchMode = {
                        localError = null
                        onSwitchMode()
                    },
                    onSubmit = {
                        if (email.isBlank() || password.isBlank() || (!isLogin && username.isBlank())) {
                            localError = "Lütfen tüm alanları doldurun."
                            return@AuthActions
                        }
                        isLoading = true
                        localError = null

                        val authCallback = object : PrismBackend.AuthCallback {
                            override fun onSuccess(userId: String, uname: String) {
                                isLoading = false
                                onAuthSuccess(userId, uname)
                            }
                            override fun onNeedsCode(userId: String, uname: String, token: String) {
                                isLoading = false
                                onNeedsCode(userId, uname, token)
                            }
                            override fun onError(error: String) {
                                isLoading = false
                                localError = error
                                onError(error)
                            }
                        }

                        if (isLogin) {
                            PrismBackend.login(email.trim(), password, authCallback)
                        } else {
                            PrismBackend.register(username.trim(), email.trim(), password, authCallback)
                        }
                    }
                )
            }
        }
    }
}