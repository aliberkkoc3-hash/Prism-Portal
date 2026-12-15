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
import com.prismcrew.prismPortal.ui.register.RegisterCodeForm
import com.prismcrew.prismPortal.ui.register.RegisterCodeHeader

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
                RegisterCodeHeader(username = username)

                Spacer(modifier = Modifier.height(24.dp))

                RegisterCodeForm(
                    codeInput = codeInput,
                    onCodeChange = { codeInput = it },
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onBackToLogin = onBackToLogin,
                    onVerifyClick = {
                        if (codeInput.trim().length < 6) {
                            errorMessage = "Lütfen 6 haneli onay kodunu eksiksiz girin yada yapımcıdan ONAYLANDI mesajını aldığında giriş yapma sekmesine geri dönün."
                            return@RegisterCodeForm
                        }
                        isLoading = true
                        errorMessage = null

                        PrismBackend.verifyRegisterCode(
                            userId = userId,
                            username = username,
                            inputCode = codeInput.trim(),
                            token = token,
                            callback = object : PrismBackend.CodeVerifyCallback {
                                override fun onVerified(verifiedUid: String, verifiedUname: String) {
                                    isLoading = false
                                    onVerifiedSuccess(verifiedUid, verifiedUname)
                                }

                                override fun onError(error: String) {
                                    isLoading = false
                                    errorMessage = error
                                }
                            }
                        )
                    }
                )
            }
        }
    }
}
