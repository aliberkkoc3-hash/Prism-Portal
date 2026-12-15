package com.prismcrew.prismPortal.states

enum class Screen {
    Loading,
    Login,
    Register,
    RegisterCode,
    Dashboard,
    AdminPanel,
    Profile,
    Messages
}

data class AnnouncementItem(
    val id: Long = 0L,
    val tag: String,
    val title: String,
    val content: String,
    val date: String,
    val seenBy: List<String> = emptyList()
)

data class RegisterCodeItem(
    val id: Long,
    val username: String,
    val email: String,
    val code: String,
    val isVerified: Boolean
)

data class CrashReportItem(
    val id: Long,
    val username: String,
    val deviceInfo: String,
    val report: String,
    val dateStr: String
)


data class AppReleaseInfo(
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String
)
