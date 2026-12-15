package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import org.json.JSONArray
import org.json.JSONObject

object AuthApi {

    fun login(email: String, password: String, callback: PrismBackend.AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                }
                val response = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/auth/v1/token?grant_type=password",
                    payload.toString()
                )

                if (response.first == 200) {
                    val resObj = JSONObject(response.second)
                    val token = resObj.optString("access_token")
                    val userId = resObj.optJSONObject("user")?.optString("id") ?: ""
                    val fallbackName = email.substringBefore("@")
                    val username = fetchUsername(userId, token) ?: fallbackName

                    if (checkUserVerification(userId, token)) {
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

    fun register(username: String, email: String, password: String, callback: PrismBackend.AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_username", username.trim())
                    put("p_email", email.trim())
                    put("p_password", password.trim())
                }
                val response = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/register_prism_user",
                    payload.toString()
                )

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

    fun verifyRegisterCode(userId: String, username: String, inputCode: String, callback: PrismBackend.CodeVerifyCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId)
                    put("p_code", inputCode.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/verify_prism_code",
                    payload.toString()
                )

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

    private fun checkUserVerification(userId: String, token: String): Boolean {
        return try {
            val res = SupabaseClient.getRequest(
                "${SupabaseClient.SUPABASE_URL}/rest/v1/register_codes?user_id=eq.$userId&select=is_verified",
                token
            )
            if (res.first == 200) {
                val arr = JSONArray(res.second)
                if (arr.length() == 0) true
                else arr.getJSONObject(0).optBoolean("is_verified", false)
            } else false
        } catch (_: Exception) { false }
    }

    private fun fetchUsername(userId: String, token: String): String? {
        return try {
            val res = SupabaseClient.getRequest(
                "${SupabaseClient.SUPABASE_URL}/rest/v1/profiles?id=eq.$userId&select=username",
                token
            )
            if (res.first == 200) {
                val arr = JSONArray(res.second)
                if (arr.length() > 0) arr.getJSONObject(0).optString("username").takeIf { it.isNotEmpty() } else null
            } else null
        } catch (_: Exception) { null }
    }
}
