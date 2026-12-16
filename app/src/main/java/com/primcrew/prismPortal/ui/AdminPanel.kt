package com.prismcrew.prismPortal.ui

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AdminUserItem
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.states.RegisterCodeItem
import com.prismcrew.prismPortal.ui.admin.*

@Composable
fun AdminPanelScreen(adminUid: String, onBack: () -> Unit) {
    val context = LocalContext.current

    var isUnlocked by remember { mutableStateOf(false) }
    var verifiedPassword by remember { mutableStateOf("") }

    if (!isUnlocked) {
        AdminLockScreen(
            adminUid = adminUid,
            onUnlocked = { pwd ->
                verifiedPassword = pwd
                isUnlocked = true
            },
            onBack = onBack
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var codeList by remember { mutableStateOf<List<RegisterCodeItem>>(emptyList()) }
    var userList by remember { mutableStateOf<List<AdminUserItem>>(emptyList()) }
    var crashList by remember { mutableStateOf<List<CrashReportItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    fun showToast(msg: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun loadAllData() {
        isLoading = true
        PrismBackend.adminFetchCodes(adminUid, verifiedPassword, object : PrismBackend.AdminCodesCallback {
            override fun onLoaded(list: List<RegisterCodeItem>) {
                codeList = list
                isLoading = false
            }
            override fun onError(error: String) {
                isLoading = false
                showToast(error)
            }
        })
        PrismBackend.adminFetchUsers(adminUid, verifiedPassword, object : PrismBackend.AdminUsersCallback {
            override fun onLoaded(list: List<AdminUserItem>) { userList = list }
            override fun onError(error: String) {}
        })
        PrismBackend.adminFetchCrashReports(adminUid, verifiedPassword, object : PrismBackend.AdminCrashCallback {
            override fun onLoaded(list: List<CrashReportItem>) { crashList = list }
            override fun onError(error: String) {}
        })
    }

    LaunchedEffect(Unit) { loadAllData() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
                Text(
                    text = "Admin Kontrol Merkezi",
                    style = TextStyle(
                        brush = PrismTheme.PrismGradient,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
            IconButton(onClick = { loadAllData() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Yenile", tint = PrismTheme.AccentCyan)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val tabs = listOf("Kodlar", "Üyeler", "Duyuru", "Hata(${crashList.size})", "OTA")
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                val bgColor = when {
                    !isSelected -> PrismTheme.CardDark
                    index == 1 -> PrismTheme.AccentGreen
                    index == 3 -> PrismTheme.AccentPink
                    index == 4 -> PrismTheme.AccentCyan
                    else -> PrismTheme.ButtonPurple
                }
                val textColor = if (isSelected && (index == 1 || index == 4)) Color.Black else Color.White

                Button(
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bgColor)
                ) {
                    Text(title, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> AdminCodesTab(adminUid, verifiedPassword, codeList, isLoading, ::loadAllData, ::showToast)
            1 -> AdminUsersTab(adminUid, verifiedPassword, userList, ::loadAllData, ::showToast)
            2 -> AdminAnnouncementTab(adminUid, verifiedPassword, ::showToast)
            3 -> AdminCrashTab(crashList, ::showToast)
            4 -> AdminOtaTab(adminUid, verifiedPassword, ::showToast)
        }
    }
}
