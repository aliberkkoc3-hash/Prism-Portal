package com.prismcrew.prismPortal.backend

import com.prismcrew.prismPortal.backend.api.*
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.states.RegisterCodeItem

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

    interface AdminCrashCallback {
        fun onLoaded(list: List<CrashReportItem>)
        fun onError(error: String)
    }

    interface ReleaseCheckCallback {
        fun onResult(release: AppReleaseInfo?)
    }

    interface SimpleActionCallback {
        fun onDone(success: Boolean, message: String)
    }

    interface ProfileDataCallback {
        fun onLoaded(bio: String, avatarBase64: String)
    }

    interface UsernameSyncCallback {
        fun onSynced(latestUsername: String)
    }

    // Auth
    fun login(email: String, password: String, callback: AuthCallback) = AuthApi.login(email, password, callback)
    fun register(username: String, email: String, password: String, callback: AuthCallback) = AuthApi.register(username, email, password, callback)
    fun verifyRegisterCode(userId: String, username: String, inputCode: String, token: String, callback: CodeVerifyCallback) =
        AuthApi.verifyRegisterCode(userId, username, inputCode, callback)

    // Profile
    fun fetchUsernameById(userId: String, callback: UsernameSyncCallback) = ProfileApi.fetchUsernameById(userId, callback)
    fun fetchUserProfile(username: String, callback: ProfileDataCallback) = ProfileApi.fetchUserProfile(username, callback)
    fun updateUserProfile(oldUsername: String, newUsername: String, bio: String, avatarBase64: String, callback: SimpleActionCallback) =
        ProfileApi.updateUserProfile(oldUsername, newUsername, bio, avatarBase64, callback)

    // Content & OTA & Crash
    fun fetchAnnouncements(callback: AnnouncementsCallback) = ContentApi.fetchAnnouncements(callback)
    fun markAnnouncementsSeen(ids: List<Long>, username: String) = ContentApi.markAnnouncementsSeen(ids, username)
    fun checkLatestRelease(callback: ReleaseCheckCallback) = ContentApi.checkLatestRelease(callback)
    fun submitCrashReport(username: String, deviceInfo: String, report: String, callback: SimpleActionCallback) =
        ContentApi.submitCrashReport(username, deviceInfo, report, callback)

    // Admin
    fun verifyAdminPassword(adminUid: String, password: String, callback: SimpleActionCallback) =
        AdminApi.verifyAdminPassword(adminUid, password, callback)
    fun adminFetchCodes(adminUid: String, adminPassword: String, callback: AdminCodesCallback) =
        AdminApi.adminFetchCodes(adminUid, adminPassword, callback)
    fun adminApproveUser(adminUid: String, adminPassword: String, codeId: Long, callback: SimpleActionCallback) =
        AdminApi.adminApproveUser(adminUid, adminPassword, codeId, callback)
    fun adminPublishAnnouncement(adminUid: String, adminPassword: String, tag: String, title: String, content: String, date: String, callback: SimpleActionCallback) =
        AdminApi.adminPublishAnnouncement(adminUid, adminPassword, tag, title, content, date, callback)
    fun adminFetchCrashReports(adminUid: String, adminPassword: String, callback: AdminCrashCallback) =
        AdminApi.adminFetchCrashReports(adminUid, adminPassword, callback)
    fun adminPublishRelease(adminUid: String, adminPassword: String, version: String, apkUrl: String, notes: String, callback: SimpleActionCallback) =
        AdminApi.adminPublishRelease(adminUid, adminPassword, version, apkUrl, notes, callback)
}
