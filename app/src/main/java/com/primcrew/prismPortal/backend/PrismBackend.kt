package com.prismcrew.prismPortal.backend

import com.prismcrew.prismPortal.backend.api.*
import com.prismcrew.prismPortal.states.*

object PrismBackend {

    const val ADMIN_UID = SupabaseClient.ADMIN_UID

    interface AuthCallback {
        fun onSuccess(userId: String, username: String)
        fun onNeedsCode(userId: String, username: String, token: String)
        fun onError(error: String)
    }

    interface CodeVerifyCallback {
        fun onVerified(userId: String, username: String)
        fun onError(error: String)
    }

    interface AnnouncementsCallback {
        fun onLoaded(list: List<AnnouncementItem>)
        fun onError(error: String)
    }

    interface AdminCodesCallback {
        fun onLoaded(list: List<RegisterCodeItem>)
        fun onError(error: String)
    }

    interface AdminUsersCallback {
        fun onLoaded(list: List<AdminUserItem>)
        fun onError(error: String)
    }

    interface AdminCrashCallback {
        fun onLoaded(list: List<CrashReportItem>)
        fun onError(error: String)
    }

    interface MembersCallback {
        fun onLoaded(list: List<PrismMemberItem>)
        fun onError(error: String)
    }

    interface MessagesCallback {
        fun onLoaded(list: List<DirectMessageItem>)
        fun onError(error: String)
    }

    interface ReleaseCheckCallback {
        fun onResult(release: AppReleaseInfo?)
    }

    interface SimpleActionCallback {
        fun onDone(success: Boolean, message: String)
    }

    interface ProfileDataCallback {
        fun onLoaded(bio: String, avatarBase64: String, engineCode: String = "")
    }

    interface UsernameSyncCallback {
        fun onSynced(latestUsername: String)
    }

    // Auth
    fun login(email: String, password: String, callback: AuthCallback) = AuthApi.login(email, password, callback)
    fun register(username: String, email: String, password: String, callback: AuthCallback) = AuthApi.register(username, email, password, callback)
    fun verifyRegisterCode(userId: String, username: String, inputCode: String, token: String, callback: CodeVerifyCallback) =
        AuthApi.verifyRegisterCode(userId, username, inputCode, callback)
    fun resetPasswordWithEngineCode(email: String, engineCode: String, newPassword: String, callback: SimpleActionCallback) =
        AuthApi.resetPasswordWithEngineCode(email, engineCode, newPassword, callback)

    // Profile & Laws & Access
    fun fetchUsernameById(userId: String, callback: UsernameSyncCallback) = ProfileApi.fetchUsernameById(userId, callback)
    fun fetchIdentityById(userId: String, callback: (String, String) -> Unit) = ProfileApi.fetchIdentityById(userId, callback)
    fun fetchUserProfile(username: String, callback: ProfileDataCallback) = ProfileApi.fetchUserProfile(username, callback)
    fun fetchUserAccess(userId: String, callback: (UserAccessInfo) -> Unit) = ProfileApi.fetchUserAccess(userId, callback)
    fun updateUserProfile(oldUsername: String, newUsername: String, bio: String, avatarBase64: String, callback: SimpleActionCallback) =
        ProfileApi.updateUserProfile(oldUsername, newUsername, bio, avatarBase64, callback)
    fun checkLawsAccepted(userId: String, callback: (Boolean) -> Unit) = ProfileApi.checkLawsAccepted(userId, callback)
    fun acceptPrismLaws(userId: String, callback: SimpleActionCallback) = ProfileApi.acceptPrismLaws(userId, callback)
    // Social & DM
    fun fetchMembers(viewerId: String, callback: MembersCallback) = SocialApi.fetchMembers(viewerId, callback)
    fun toggleFollow(followerId: String, followingId: String, callback: (Boolean) -> Unit) = SocialApi.toggleFollow(followerId, followingId, callback)
    fun fetchConversation(userId: String, partnerId: String, callback: MessagesCallback) = SocialApi.fetchConversation(userId, partnerId, callback)
    fun sendMessage(senderId: String, receiverId: String, content: String, callback: SimpleActionCallback) = SocialApi.sendMessage(senderId, receiverId, content, callback)
    fun deleteMessage(msgId: Long, userId: String, mode: String, callback: SimpleActionCallback) = SocialApi.deleteMessage(msgId, userId, mode, callback)
    fun fetchFollowCounts(username: String, callback: (Int, Int) -> Unit) = SocialApi.fetchFollowCounts(username, callback)
    fun updatePresence(userId: String, state: String, version: String = "2.0.2") = SocialApi.updatePresence(userId, state, version)
    fun fetchLatestUnreadDm(userId: String, callback: (Long, String, String) -> Unit) = SocialApi.fetchLatestUnreadDm(userId, callback)
    fun setTyping(userId: String, partnerId: String) = SocialApi.setTyping(userId, partnerId)
    fun checkPartnerTyping(partnerId: String, viewerId: String, callback: (Boolean) -> Unit) = SocialApi.checkPartnerTyping(partnerId, viewerId, callback)

    // Content & OTA & Crash
    fun fetchAnnouncements(callback: AnnouncementsCallback) = ContentApi.fetchAnnouncements(callback)
    fun markAnnouncementsSeen(ids: List<Long>, username: String) = ContentApi.markAnnouncementsSeen(ids, username)
    fun checkLatestRelease(callback: ReleaseCheckCallback) = ContentApi.checkLatestRelease(callback)
    fun submitCrashReport(username: String, deviceInfo: String, report: String, callback: SimpleActionCallback) =
        ContentApi.submitCrashReport(username, deviceInfo, report, callback)

    // Admin
    fun verifyAdminPassword(adminUid: String, password: String, callback: SimpleActionCallback) = AdminApi.verifyAdminPassword(adminUid, password, callback)
    fun adminFetchCodes(adminUid: String, adminPassword: String, callback: AdminCodesCallback) = AdminApi.adminFetchCodes(adminUid, adminPassword, callback)
    fun adminApproveUser(adminUid: String, adminPassword: String, codeId: Long, callback: SimpleActionCallback) = AdminApi.adminApproveUser(adminUid, adminPassword, codeId, callback)
    fun adminFetchUsers(adminUid: String, adminPassword: String, callback: AdminUsersCallback) = AdminApi.adminFetchUsers(adminUid, adminPassword, callback)
    fun adminManageUser(adminUid: String, adminPassword: String, targetUid: String, action: String, value: String, callback: SimpleActionCallback) =
        AdminApi.adminManageUser(adminUid, adminPassword, targetUid, action, value, callback)
    fun adminPublishAnnouncement(adminUid: String, adminPassword: String, tag: String, title: String, content: String, date: String, callback: SimpleActionCallback) =
        AdminApi.adminPublishAnnouncement(adminUid, adminPassword, tag, title, content, date, callback)
    fun adminFetchCrashReports(adminUid: String, adminPassword: String, callback: AdminCrashCallback) = AdminApi.adminFetchCrashReports(adminUid, adminPassword, callback)
    fun adminPublishRelease(adminUid: String, adminPassword: String, version: String, apkUrl: String, notes: String, deadlineDays: Int = 3, callback: SimpleActionCallback) =
        AdminApi.adminPublishRelease(adminUid, adminPassword, version, apkUrl, notes, deadlineDays, callback)
}