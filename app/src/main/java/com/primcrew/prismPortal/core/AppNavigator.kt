package com.prismcrew.prismPortal.core

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.prismcrew.prismPortal.states.Screen
import com.prismcrew.prismPortal.ui.DashboardScreen
import com.prismcrew.prismPortal.ui.LoginScreen

@Composable
fun AppNavigator() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    // Cihaz hafızasında kayıtlı oturum var mı kontrol et
    val savedUsername = remember { prefs.getString("saved_username", "") ?: "" }

    var currentScreen by remember {
        mutableStateOf(if (savedUsername.isNotEmpty()) Screen.Dashboard else Screen.Login)
    }
    var username by remember { mutableStateOf(savedUsername) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    when (currentScreen) {
        Screen.Login -> LoginScreen(
            isLogin = true,
            statusMessage = statusMessage,
            onSwitchMode = {
                statusMessage = null
                currentScreen = Screen.Register
            },
            onAuthSuccess = { loggedUsername ->
                statusMessage = null
                username = loggedUsername
                // Oturumu cihaza kaydet
                prefs.edit().putString("saved_username", loggedUsername).apply()
                currentScreen = Screen.Dashboard
            },
            onError = { err -> statusMessage = err }
        )

        Screen.Register -> LoginScreen(
            isLogin = false,
            statusMessage = statusMessage,
            onSwitchMode = {
                statusMessage = null
                currentScreen = Screen.Login
            },
            onAuthSuccess = { msg ->
                statusMessage = msg
                currentScreen = Screen.Login
            },
            onError = { err -> statusMessage = err }
        )

        Screen.Dashboard -> DashboardScreen(
            userEmail = username,
            onLogout = {
                // Oturumu cihazdan sil
                prefs.edit().remove("saved_username").apply()
                username = ""
                currentScreen = Screen.Login
            }
        )
    }
}
