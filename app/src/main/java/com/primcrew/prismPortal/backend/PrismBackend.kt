package com.prismcrew.prismPortal.backend

import com.prismcrew.prismPortal.states.AnnouncementItem
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object PrismBackend {

    private const val SUPABASE_URL = "https://rphdvzroscxlmmdzureh.supabase.co"
    private const val SUPABASE_ANON_KEY = "sb_publishable_vYZRqsVDKZEueeYLkx72Ew_EJJpCIau"

    interface AuthCallback {
        fun onSuccess(message: String)
        fun onError(error: String)
    }

    interface AnnouncementsCallback {
        fun onLoaded(list: List<AnnouncementItem>)
        fun onError(error: String)
    }

    // CANLI DUYURULARI SUPABASE'DEN ÇEKME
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
                        items.add(
                            AnnouncementItem(
                                tag = obj.optString("tag", "DUYURU"),
                                title = obj.optString("title", ""),
                                content = obj.optString("content", ""),
                                date = obj.optString("date_label", "")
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

    // GİRİŞ İŞLEMİ + KULLANICI ADINI ÇEKME
    fun login(email: String, password: String, callback: AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                }

                val response = sendPostRequest("$SUPABASE_URL/auth/v1/token?grant_type=password", payload.toString(), null)

                if (response.first == 200) {
                    val resObj = JSONObject(response.second)
                    val token = resObj.optString("access_token")
                    val userId = resObj.optJSONObject("user")?.optString("id") ?: ""

                    val fallbackName = email.substringBefore("@")
                    val username = if (userId.isNotEmpty() && token.isNotEmpty()) {
                        fetchUsername(userId, token) ?: fallbackName
                    } else {
                        fallbackName
                    }

                    callback.onSuccess(username)
                } else {
                    callback.onError("Giriş başarısız (${response.first}): E-posta veya şifre hatalı.")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    // KAYIT VE PROFİL OLUŞTURMA İŞLEMİ
    fun register(username: String, email: String, password: String, callback: AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                    put("data", JSONObject().apply {
                        put("display_name", username)
                        put("full_name", username)
                    })
                }

                val response = sendPostRequest("$SUPABASE_URL/auth/v1/signup", payload.toString(), null)

                if (response.first == 200) {
                    val resObj = JSONObject(response.second)
                    val token = resObj.optString("access_token")
                    val userId = resObj.optJSONObject("user")?.optString("id") ?: ""

                    if (userId.isNotEmpty() && token.isNotEmpty()) {
                        saveProfileToDatabase(userId, username, email, token)
                    }
                    callback.onSuccess("PrismPortal hesabın oluşturuldu! Şimdi giriş yapabilirsin.")
                } else {
                    callback.onError("Kayıt başarısız (${response.first}): Bilgileri kontrol et.")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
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
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val arr = JSONArray(body)
                if (arr.length() > 0) {
                    arr.getJSONObject(0).optString("username").takeIf { it.isNotEmpty() }
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun saveProfileToDatabase(userId: String, username: String, email: String, token: String) {
        try {
            val profile = JSONObject().apply {
                put("id", userId)
                put("username", username)
                put("email", email)
            }
            sendPostRequest("$SUPABASE_URL/rest/v1/profiles", profile.toString(), token)
        } catch (_: Exception) {}
    }

    private fun sendPostRequest(endpoint: String, jsonBody: String, bearerToken: String?): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Content-Type", "application/json")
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
