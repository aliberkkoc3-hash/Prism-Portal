package com.prismcrew.prismPortal.ui.auth

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun ForgotPasswordDialog(
    onDismiss: () -> Unit,
    onSuccessMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var emailInput by remember { mutableStateOf("") }
    var engineCodeInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark),
            border = BorderStroke(1.5.dp, PrismTheme.CardBorderGradient)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.LockReset,
                    contentDescription = "Şifre Sıfırla",
                    tint = PrismTheme.AccentCyan,
                    modifier = Modifier.size(38.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Şifremi Unuttum",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Hesabına ait e-posta adresini ve profilindeki 9 haneli Prism Engine Code bilgisini girerek yeni şifreni belirle.",
                    fontSize = 11.5.sp,
                    color = PrismTheme.TextMuted,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it; errorText = null },
                    label = { Text("E-posta Adresi", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrismTheme.PrimaryPurple) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = engineCodeInput,
                    onValueChange = { if (it.length <= 9) { engineCodeInput = it.uppercase(); errorText = null } },
                    label = { Text("9 Haneli Prism Engine Code", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = PrismTheme.AccentCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = newPasswordInput,
                    onValueChange = { newPasswordInput = it; errorText = null },
                    label = { Text("Yeni Şifre (En az 6 karakter)", fontSize = 12.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        fontSize = 11.5.sp,
                        color = PrismTheme.AccentPink,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (emailInput.isBlank() || engineCodeInput.isBlank() || newPasswordInput.length < 6) {
                            errorText = "Lütfen tüm alanları eksiksiz doldurun."
                            return@Button
                        }
                        isLoading = true
                        PrismBackend.resetPasswordWithEngineCode(
                            email = emailInput,
                            engineCode = engineCodeInput,
                            newPassword = newPasswordInput,
                            callback = object : PrismBackend.SimpleActionCallback {
                                override fun onDone(success: Boolean, message: String) {
                                    Handler(Looper.getMainLooper()).post {
                                        isLoading = false
                                        if (success) {
                                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                            onSuccessMessage(message)
                                            onDismiss()
                                        } else {
                                            errorText = message
                                        }
                                    }
                                }
                            }
                        )
                    },
                    enabled = !isLoading,
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(PrismTheme.ButtonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Şifremi Güncelle", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                TextButton(onClick = onDismiss, enabled = !isLoading) {
                    Text("Vazgeç", color = PrismTheme.TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
