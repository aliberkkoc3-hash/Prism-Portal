package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AdminUserItem
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.states.RegisterCodeItem
import org.json.JSONArray
import org.json.JSONObject

object AdminApi {

    fun verifyAdminPassword(adminUid: String, password: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", password)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/verify_admin_password", payload.toString())
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Admin yetkisi doğrulandı!")
                } else {
                    callback.onDone(false, "Hatalı Admin Şifresi veya Yetkisiz UID!")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun adminFetchCodes(adminUid: String, adminPassword: String, callback: PrismBackend.AdminCodesCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_get_register_codes", payload.toString())
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<RegisterCodeItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            RegisterCodeItem(
                                id = obj.optLong("id"),
                                username = obj.optString("username"),
                                email = obj.optString("email"),
                                code = obj.optString("code"),
                                isVerified = obj.optBoolean("is_verified", false)
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else callback.onError("Kodlar alınamadı (${res.first})")
            } catch (e: Exception) { callback.onError("Hata: ${e.message}") }
        }.start()
    }

    fun adminApproveUser(adminUid: String, adminPassword: String, codeId: Long, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_code_id", codeId)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_approve_user", payload.toString())
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Kullanıcı onaylandı!")
                } else callback.onDone(false, "Onaylama başarısız.")
            } catch (e: Exception) { callback.onDone(false, "Hata: ${e.message}") }
        }.start()
    }

    fun adminPublishAnnouncement(adminUid: String, adminPassword: String, tag: String, title: String, content: String, date: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_tag", tag)
                    put("p_title", title)
                    put("p_content", content)
                    put("p_date", date)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_add_announcement", payload.toString())
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Duyuru canlı olarak yayınlandı!")
                } else callback.onDone(false, "Duyuru yayınlanamadı.")
            } catch (e: Exception) { callback.onDone(false, "Hata: ${e.message}") }
        }.start()
    }
    fun adminFetchCrashReports(adminUid: String, adminPassword: String, callback: PrismBackend.AdminCrashCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_get_crash_reports", payload.toString())
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<CrashReportItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            CrashReportItem(
                                id = obj.optLong("id"),
                                username = obj.optString("username", "Anonim"),
                                deviceInfo = obj.optString("device_info", ""),
                                report = obj.optString("report", ""),
                                dateStr = obj.optString("date_str", "")
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else callback.onError("Raporlar alınamadı (${res.first})")
            } catch (e: Exception) { callback.onError("Hata: ${e.message}") }
        }.start()
    }

    fun adminPublishRelease(
        adminUid: String,
        adminPassword: String,
        version: String,
        apkUrl: String,
        notes: String,
        deadlineDays: Int = 3,
        callback: PrismBackend.SimpleActionCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_version", version)
                    put("p_apk_url", apkUrl)
                    put("p_notes", notes)
                    put("p_deadline_days", deadlineDays.coerceIn(1, 4))
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_publish_release", payload.toString())
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Yeni sürüm ($version) $deadlineDays gün mühletle OTA olarak yayınlandı!")
                } else callback.onDone(false, "Sürüm yayınlanamadı.")
            } catch (e: Exception) { callback.onDone(false, "Hata: ${e.message}") }
        }.start()
    }

    fun adminFetchUsers(adminUid: String, adminPassword: String, callback: PrismBackend.AdminUsersCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_get_all_users", payload.toString())
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<AdminUserItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            AdminUserItem(
                                userId = obj.optString("user_id"),
                                username = obj.optString("username"),
                                bio = obj.optString("bio"),
                                appVersion = obj.optString("app_version", "2.0.2"),
                                acceptedLaws = obj.optBoolean("accepted_laws", false),
                                isBanned = obj.optBoolean("is_banned", false),
                                banReason = obj.optString("ban_reason", "")
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else callback.onError("Üyeler alınamadı (${res.first})")
            } catch (e: Exception) { callback.onError("Hata: ${e.message}") }
        }.start()
    }

    fun adminManageUser(adminUid: String, adminPassword: String, targetUid: String, action: String, value: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_target_uid", targetUid)
                    put("p_action", action)
                    put("p_value", value)
                }
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/admin_manage_user", payload.toString())
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "İşlem başarıyla uygulandı!")
                } else callback.onDone(false, "İşlem başarısız.")
            } catch (e: Exception) { callback.onDone(false, "Hata: ${e.message}") }
        }.start()
    }
}