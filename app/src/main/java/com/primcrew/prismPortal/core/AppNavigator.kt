package com.prismcrew.prismPortal.core

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.prismcrew.prismPortal.core.service.SystemAccountHelper
import com.prismcrew.prismPortal.states.Screen
import com.prismcrew.prismPortal.ui.AdminPanelScreen
import com.prismcrew.prismPortal.ui.DashboardScreen
import com.prismcrew.prismPortal.ui.LoadingScreen
import com.prismcrew.prismPortal.ui.LoginScreen
import com.prismcrew.prismPortal.ui.MessagesScreen
import com.prismcrew.prismPortal.ui.PrismGridBackground
import com.prismcrew.prismPortal.ui.ProfileScreen
import com.prismcrew.prismPortal.ui.RegisterCodeScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavigator() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("PrismPortalPrefs", Context.MODE_PRIVATE) }

    val savedUid = remember { prefs.getString("saved_uid", "") ?: "" }
    val savedUsername = remember { prefs.getString("saved_username", "") ?: "" }
    var isGridEnabled by remember { mutableStateOf(prefs.getBoolean("grid_enabled", true)) }

    var currentScreen by remember { mutableStateOf(Screen.Loading) }
    var targetScreen by remember {
        mutableStateOf(if (savedUsername.isNotEmpty()) Screen.Dashboard else Screen.Login)
    }
    var loadingText by remember { mutableStateOf("PrismPortal başlatılıyor...") }

    var userId by remember { mutableStateOf(savedUid) }
    var username by remember { mutableStateOf(savedUsername) }
    var pendingUserId by remember { mutableStateOf("") }
    var pendingToken by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (savedUsername.isNotEmpty()) {
            SystemAccountHelper.addSystemAccount(context, savedUsername)
        }
    }

    LaunchedEffect(currentScreen, targetScreen) {
        if (currentScreen == Screen.Loading) {
            delay(1300L)
            currentScreen = targetScreen
        }
    }

    fun navigateWithLoading(destination: Screen, message: String) {
        loadingText = message
        targetScreen = destination
        currentScreen = Screen.Loading
    }
    val content: @Composable () -> Unit = {
        when (currentScreen) {
            Screen.Loading -> LoadingScreen(message = loadingText)

            Screen.Login -> LoginScreen(
                isLogin = true,
                statusMessage = statusMessage,
                onSwitchMode = {
                    statusMessage = null
                    currentScreen = Screen.Register
                },
                onAuthSuccess = { loggedUid, loggedUsername ->
                    statusMessage = null
                    userId = loggedUid
                    username = loggedUsername
                    prefs.edit()
                        .putString("saved_uid", loggedUid)
                        .putString("saved_username", loggedUsername)
                        .apply()
                    SystemAccountHelper.addSystemAccount(context, loggedUsername)
                    navigateWithLoading(Screen.Dashboard, "Hoş geldin @$loggedUsername, panel hazırlanıyor...")
                },
                onNeedsCode = { uid, uname, tok ->
                    pendingUserId = uid
                    username = uname
                    pendingToken = tok
                    navigateWithLoading(Screen.RegisterCode, "Onay kodu doğrulama ekranına yönlendiriliyorsunuz...")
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
                onAuthSuccess = { _, msg ->
                    statusMessage = msg
                    currentScreen = Screen.Login
                },
                onNeedsCode = { uid, uname, tok ->
                    pendingUserId = uid
                    username = uname
                    pendingToken = tok
                    navigateWithLoading(Screen.RegisterCode, "Hesap oluşturuldu! Onay ekranı hazırlanıyor...")
                },
                onError = { err -> statusMessage = err }
            )

            Screen.RegisterCode -> RegisterCodeScreen(
                userId = pendingUserId,
                username = username,
                token = pendingToken,
                onVerifiedSuccess = { verifiedUid, verifiedUsername ->
                    userId = verifiedUid
                    username = verifiedUsername
                    prefs.edit()
                        .putString("saved_uid", verifiedUid)
                        .putString("saved_username", verifiedUsername)
                        .apply()
                    SystemAccountHelper.addSystemAccount(context, verifiedUsername)
                    navigateWithLoading(Screen.Dashboard, "Kod onaylandı! Prism ekosistemine giriş yapılıyor...")
                },
                onBackToLogin = {
                    currentScreen = Screen.Login
                }
            )

            Screen.Dashboard -> DashboardScreen(
                userId = userId,
                userEmail = username,
                onUsernameSynced = { newName ->
                    username = newName
                },
                onOpenProfile = {
                    currentScreen = Screen.Profile
                },
                onOpenMessages = {
                    currentScreen = Screen.Messages
                },
                onOpenAdmin = {
                    currentScreen = Screen.AdminPanel
                },
                onLogout = {
                    prefs.edit().remove("saved_uid").remove("saved_username").apply()
                    SystemAccountHelper.removeSystemAccount(context)
                    userId = ""
                    username = ""
                    navigateWithLoading(Screen.Login, "Güvenli çıkış yapılıyor...")
                }
            )

            Screen.Messages -> MessagesScreen(
                onBack = {
                    currentScreen = Screen.Dashboard
                }
            )

            Screen.Profile -> ProfileScreen(
                currentUsername = username,
                onUsernameUpdated = { updatedName ->
                    username = updatedName
                },
                onGridToggle = { enabled ->
                    isGridEnabled = enabled
                },
                onBack = {
                    currentScreen = Screen.Dashboard
                },
                onLogout = {
                    prefs.edit().remove("saved_uid").remove("saved_username").apply()
                    SystemAccountHelper.removeSystemAccount(context)
                    userId = ""
                    username = ""
                    navigateWithLoading(Screen.Login, "Güvenli çıkış yapılıyor...")
                }
            )

            Screen.AdminPanel -> AdminPanelScreen(
                adminUid = userId,
                onBack = {
                    currentScreen = Screen.Dashboard
                }
            )
        }
    }

    if (isGridEnabled) {
        PrismGridBackground { content() }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF080A14))) { content() }
    }
}