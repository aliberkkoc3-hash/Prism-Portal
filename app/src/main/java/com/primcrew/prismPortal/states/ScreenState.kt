package com.prismcrew.prismPortal.states

enum class Screen {
    Loading,
    Login,
    Register,
    RegisterCode,
    Laws,
    LawsView,
    UpdateNotes,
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

data class AdminUserItem(
    val userId: String,
    val username: String,
    val bio: String,
    val appVersion: String,
    val acceptedLaws: Boolean,
    val isBanned: Boolean,
    val banReason: String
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
    val releaseNotes: String,
    val deadlineDays: Int = 2
)

data class PrismMemberItem(
    val userId: String,
    val username: String,
    val bio: String,
    val avatarBase64: String,
    val isFollowing: Boolean,
    val followsYou: Boolean,
    val followersCount: Int,
    val statusType: String = "offline",
    val statusLabel: String = "Son görülme Bilinmiyor",
    val isOutdated: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessage: String = "",
    val lastMessageId: Long = 0L
)

data class DirectMessageItem(
    val id: Long,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val isRead: Boolean,
    val timeLabel: String,
    val isDeleted: Boolean = false
)

data class UserAccessInfo(
    val hasCrewAccess: Boolean = false,
    val hasEngineAccess: Boolean = false,
    val hasNetAccess: Boolean = false
)