package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import org.json.JSONObject

object AuthApi {

    fun login(email: String, password: String, callback: PrismBackend.AuthCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("email", email.trim())
                    put("password", password.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/auth/v1/token?grant_type=password",
                    payload.toString()
                )
                if (res.first == 200) {
                    val json = JSONObject(res.second)
                    val user = json.getJSONObject("user")
                    val uid = user.getString("id")
                    val uname = user.optJSONObject("user_metadata")?.optString("username")?.takeIf { it.isNotEmpty() }
                        ?: email.substringBefore("@")
                    val token = json.optString("access_token", "")

                    val checkPayload = JSONObject().apply { put("p_user_id", uid) }
                    val checkRes = SupabaseClient.postRequest(
                        "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/check_prism_access",
                        checkPayload.toString()
                    )
                    if (checkRes.first == 200) {
                        val status = checkRes.second.trim().removeSurrounding("\"")
                        when {
                            status == "OK" -> callback.onSuccess(uid, uname)
                            status == "NEEDS_CODE" -> callback.onNeedsCode(uid, uname, token)
                            status.startsWith("BANNED:") -> {
                                val reason = status.removePrefix("BANNED:").trim()
                                callback.onError("Hesabınız askıya alındı: $reason")
                            }
                            else -> callback.onError("Erişim yetkisi reddedildi ($status).")
                        }
                    } else {
                        callback.onError("Yetki kontrolü başarısız (${checkRes.first})")
                    }
                } else {
                    callback.onError("E-posta veya şifre hatalı!")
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
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/register_prism_user",
                    payload.toString()
                )
                if (res.first == 200) {
                    val raw = res.second.trim()
                    if (raw.startsWith("{")) {
                        val obj = JSONObject(raw)
                        val uid = obj.optString("user_id", "")
                        val uname = obj.optString("username", username.trim()).ifBlank { username.trim() }
                        val err = obj.optString("error", "")
                        if (uid.isNotEmpty()) {
                            callback.onNeedsCode(uid, uname, "")
                        } else {
                            callback.onError(err.ifEmpty { "Kayıt oluşturulamadı." })
                        }
                    } else {
                        val out = raw.removeSurrounding("\"")
                        if (out.startsWith("OK:")) {
                            val uid = out.removePrefix("OK:").trim()
                            callback.onNeedsCode(uid, username.trim(), "")
                        } else {
                            callback.onError(out)
                        }
                    }
                } else {
                    val errMsg = try {
                        JSONObject(res.second).optString("message", "Kayıt oluşturulamadı (${res.first})")
                    } catch (_: Exception) {
                        "Kayıt oluşturulamadı (${res.first})"
                    }
                    callback.onError(errMsg)
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun verifyRegisterCode(
        userId: String,
        username: String,
        inputCode: String,
        callback: PrismBackend.CodeVerifyCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId.trim())
                    put("p_code", inputCode.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/verify_prism_code",
                    payload.toString()
                )
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onVerified(userId, username)
                } else {
                    callback.onError("Onay kodu hatalı veya henüz yönetici tarafından onaylanmadı!")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun resetPasswordWithEngineCode(
        email: String,
        engineCode: String,
        newPassword: String,
        callback: PrismBackend.SimpleActionCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_email", email.trim())
                    put("p_engine_code", engineCode.trim())
                    put("p_new_password", newPassword.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/reset_prism_password_with_code",
                    payload.toString()
                )
                if (res.first == 200) {
                    val msg = res.second.trim().removeSurrounding("\"")
                    if (msg == "OK") {
                        callback.onDone(true, "Şifren başarıyla güncellendi! Yeni şifrenle giriş yapabilirsin.")
                    } else {
                        callback.onDone(false, msg)
                    }
                } else {
                    callback.onDone(false, "Sunucu hatası (${res.first})")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Bağlantı hatası: ${e.message}")
            }
        }.start()
    }
}
