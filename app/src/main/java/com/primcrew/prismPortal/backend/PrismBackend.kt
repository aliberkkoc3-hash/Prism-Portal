package com.prismcrew.prismPortal.backend

import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
import com.prismcrew.prismPortal.states.CrashReportItem
import com.prismcrew.prismPortal.states.RegisterCodeItem
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object PrismBackend {

    private const val SUPABASE_URL = "https://rphdvzroscxlmmdzureh.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InJwaGR2enJvc2N4bG1tZHp1cmVoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTcyODI2MDUsImV4cCI6MjExMjg1ODYwNX0.Y9sEIbA32qvBIxKypWFl9jUJOfQmnQ0oGRW4USRG_Ic"

    const val ADMIN_UID = "8528f9c2-53fa-4c0a-aac9-a04a5289a14b"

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
        fun fetchAnnouncements(callback: AnnouncementsCallback) {
        Thread {
            try {
                val url = URL("$SUPABASE_URL/rest/v1/announcements?select=*&order=id.desc")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
                }

                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val arr = JSONArray(body)
                    val items = mutableListOf<AnnouncementItem>()

                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val seenArr = obj.optJSONArray("seen_by")
                        val seenList = mutableListOf<String>()
                        if (seenArr != null) {
                            for (j in 0 until seenArr.length()) {
                                seenList.add(seenArr.optString(j))
                            }
                        }

                        items.add(
                            AnnouncementItem(
                                id = obj.optLong("id", 0L),
                                tag = obj.optString("tag", "DUYURU"),
                                title = obj.optString("title", ""),
                                content = obj.optString("content", ""),
                                date = obj.optString("date_label", ""),
                                seenBy = seenList
                            )
                        )
                    }
                    callback.onLoaded(items)
                } else {
                    callback.onError("Duyurular alınamadı (${conn.responseCode})")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun markAnnouncementsSeen(ids: List<Long>, username: String) {
        if (ids.isEmpty() || username.isBlank()) return
        Thread {
            for (id in ids) {
                try {
                    val payload = JSONObject().apply {
                        put("p_announcement_id", id)
                        put("p_username", username.trim())
                    }
                    sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/mark_announcement_seen", payload.toString(), null)
                } catch (_: Exception) {}
            }
        }.start()
    }

    fun login(email: String, password: String, callback: AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                }

                val response = sendRequest("POST", "$SUPABASE_URL/auth/v1/token?grant_type=password", payload.toString(), null)

                if (response.first == 200) {
                    val resObj = JSONObject(response.second)
                    val token = resObj.optString("access_token")
                    val userId = resObj.optJSONObject("user")?.optString("id") ?: ""
                    val fallbackName = email.substringBefore("@")
                    val username = fetchUsername(userId, token) ?: fallbackName

                    val isVerified = checkUserVerification(userId, token)
                    if (isVerified) {
                        callback.onSuccess(userId, username)
                    } else {
                        callback.onNeedsCode(userId, username, token)
                    }
                } else {
                    callback.onError("Giriş başarısız (${response.first}): ${response.second}")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun register(username: String, email: String, password: String, callback: AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_username", username.trim())
                    put("p_email", email.trim())
                    put("p_password", password.trim())
                }

                val response = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/register_prism_user", payload.toString(), null)

                if (response.first == 200) {
                    val resObj = JSONObject(response.second)
                    if (resObj.has("error")) {
                        callback.onError(resObj.getString("error"))
                    } else {
                        val userId = resObj.optString("user_id")
                        val uname = resObj.optString("username", username)
                        callback.onNeedsCode(userId, uname, "")
                    }
                } else {
                    callback.onError("Kayıt başarısız (${response.first}): ${response.second}")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun verifyRegisterCode(userId: String, username: String, inputCode: String, token: String, callback: CodeVerifyCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId)
                    put("p_code", inputCode.trim())
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/verify_prism_code", payload.toString(), null)

                if (res.first == 200) {
                    if (res.second.trim() == "true") {
                        callback.onVerified(userId, username)
                    } else {
                        callback.onError("Hatalı RegisterCode! Lütfen yöneticiden aldığın kodu kontrol et.")
                    }
                } else {
                    callback.onError("Doğrulama hatası (${res.first}): ${res.second}")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }
    fun fetchUserProfile(username: String, callback: ProfileDataCallback) {
        Thread {
            try {
                val payload = JSONObject().apply { put("p_username", username.trim()) }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/get_prism_profile", payload.toString(), null)
                if (res.first == 200) {
                    val obj = JSONObject(res.second)
                    val bio = obj.optString("bio", "Prism Crew ekosistemi üyesi.")
                    val avatar = obj.optString("avatar_base64", "")
                    callback.onLoaded(bio, avatar)
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun updateUserProfile(
        oldUsername: String,
        newUsername: String,
        bio: String,
        avatarBase64: String,
        callback: SimpleActionCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_old_username", oldUsername.trim())
                    put("p_new_username", newUsername.trim())
                    put("p_bio", bio.trim())
                    put("p_avatar_base64", avatarBase64)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/update_prism_profile", payload.toString(), null)
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Profilin başarıyla güncellendi!")
                } else {
                    callback.onDone(false, "Güncellenemedi (Kullanıcı adı en az 3 karakter olmalı).")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun checkLatestRelease(callback: ReleaseCheckCallback) {
        Thread {
            try {
                val url = URL("$SUPABASE_URL/rest/v1/app_releases?id=eq.1&select=*")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("apikey", SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
                }
                if (conn.responseCode == 200) {
                    val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                    if (arr.length() > 0) {
                        val obj = arr.getJSONObject(0)
                        callback.onResult(
                            AppReleaseInfo(
                                versionName = obj.optString("version_name", "1.6.0"),
                                apkUrl = obj.optString("apk_url", ""),
                                releaseNotes = obj.optString("release_notes", "")
                            )
                        )
                    } else callback.onResult(null)
                } else callback.onResult(null)
            } catch (_: Exception) {
                callback.onResult(null)
            }
        }.start()
    }

    fun adminPublishRelease(
        adminUid: String,
        adminPassword: String,
        version: String,
        apkUrl: String,
        notes: String,
        callback: SimpleActionCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_version", version)
                    put("p_apk_url", apkUrl)
                    put("p_notes", notes)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/admin_publish_release", payload.toString(), null)
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Yeni sürüm ($version) OTA olarak yayınlandı!")
                } else {
                    callback.onDone(false, "Sürüm yayınlanamadı.")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }

    fun submitCrashReport(username: String, deviceInfo: String, report: String, callback: SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_username", username)
                    put("p_device", deviceInfo)
                    put("p_report", report)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/submit_crash_report", payload.toString(), null)
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Hata raporu Prism Crew ekibine iletildi!")
                } else {
                    callback.onDone(false, "Rapor gönderilemedi.")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun adminFetchCrashReports(adminUid: String, adminPassword: String, callback: AdminCrashCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/admin_get_crash_reports", payload.toString(), null)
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
                } else {
                    callback.onError("Raporlar alınamadı (${res.first})")
                }
            } catch (e: Exception) {
                callback.onError("Hata: ${e.message}")
            }
        }.start()
    }
    fun verifyAdminPassword(adminUid: String, password: String, callback: SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", password)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/verify_admin_password", payload.toString(), null)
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

    fun adminFetchCodes(adminUid: String, adminPassword: String, callback: AdminCodesCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/admin_get_register_codes", payload.toString(), null)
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
                } else {
                    callback.onError("Kodlar alınamadı (${res.first})")
                }
            } catch (e: Exception) {
                callback.onError("Hata: ${e.message}")
            }
        }.start()
    }

    fun adminApproveUser(adminUid: String, adminPassword: String, codeId: Long, callback: SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_admin_uid", adminUid)
                    put("p_password", adminPassword)
                    put("p_code_id", codeId)
                }
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/admin_approve_user", payload.toString(), null)
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Kullanıcı onaylandı!")
                } else {
                    callback.onDone(false, "Onaylama başarısız.")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }

    fun adminPublishAnnouncement(adminUid: String, adminPassword: String, tag: String, title: String, content: String, date: String, callback: SimpleActionCallback) {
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
                val res = sendRequest("POST", "$SUPABASE_URL/rest/v1/rpc/admin_add_announcement", payload.toString(), null)
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Duyuru canlı olarak yayınlandı!")
                } else {
                    callback.onDone(false, "Duyuru yayınlanamadı.")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }

    private fun checkUserVerification(userId: String, token: String): Boolean {
        return try {
            val url = URL("$SUPABASE_URL/rest/v1/register_codes?user_id=eq.$userId&select=is_verified")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer $token")
            }
            if (conn.responseCode == 200) {
                val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                if (arr.length() == 0) true
                else arr.getJSONObject(0).optBoolean("is_verified", false)
            } else false
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchUsername(userId: String, token: String): String? {
        return try {
            val url = URL("$SUPABASE_URL/rest/v1/profiles?id=eq.$userId&select=username")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("apikey", SUPABASE_ANON_KEY)
                setRequestProperty("Authorization", "Bearer $token")
            }
            if (conn.responseCode == 200) {
                val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                if (arr.length() > 0) arr.getJSONObject(0).optString("username").takeIf { it.isNotEmpty() } else null
            } else null
        } catch (_: Exception) { null }
    }

    private fun sendRequest(method: String, endpoint: String, jsonBody: String, bearerToken: String?): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Prefer", "return=minimal")
            if (!bearerToken.isNullOrEmpty()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            doOutput = true
            outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        return Pair(code, body)
    }
}
