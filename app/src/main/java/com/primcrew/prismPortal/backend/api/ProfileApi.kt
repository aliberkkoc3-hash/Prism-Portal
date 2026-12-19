package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.UserAccessInfo
import org.json.JSONObject

object ProfileApi {

    fun fetchUsernameById(userId: String, callback: PrismBackend.UsernameSyncCallback) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_username_by_id",
                    payload.toString()
                )
                if (res.first == 200) {
                    val clean = res.second.trim().removeSurrounding("\"")
                    if (clean.isNotEmpty()) callback.onSynced(clean)
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun fetchIdentityById(userId: String, callback: (String, String) -> Unit) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_prism_identity_by_id",
                    payload.toString()
                )
                if (res.first == 200) {
                    val obj = JSONObject(res.second)
                    val uname = obj.optString("username", "")
                    val bio = obj.optString("bio", "Prism Crew ekosistemi üyesi.")
                    if (uname.isNotEmpty()) callback(uname, bio)
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun fetchUserProfile(username: String, callback: PrismBackend.ProfileDataCallback) {
        Thread {
            try {
                val payload = JSONObject().apply { put("p_username", username.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_prism_profile",
                    payload.toString()
                )
                if (res.first == 200) {
                    val obj = JSONObject(res.second)
                    val bio = obj.optString("bio", "Prism Crew ekosistemi üyesi.")
                    val avatar = obj.optString("avatar_base64", "")
                    val engineCode = obj.optString("engine_code", "")
                    callback.onLoaded(bio, avatar, engineCode)
                }
            } catch (_: Exception) {}
        }.start()
    }
        fun fetchUserAccess(userId: String, callback: (UserAccessInfo) -> Unit) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_prism_user_access",
                    payload.toString()
                )
                if (res.first == 200) {
                    val obj = JSONObject(res.second)
                    callback(
                        UserAccessInfo(
                            hasCrewAccess = obj.optBoolean("has_crew_access", false),
                            hasEngineAccess = obj.optBoolean("has_engine_access", false),
                            hasNetAccess = obj.optBoolean("has_net_access", false)
                        )
                    )
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun updateUserProfile(
        oldUsername: String,
        newUsername: String,
        bio: String,
        avatarBase64: String,
        callback: PrismBackend.SimpleActionCallback
    ) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_old_username", oldUsername.trim())
                    put("p_new_username", newUsername.trim())
                    put("p_bio", bio.trim())
                    put("p_avatar_base64", avatarBase64)
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/update_prism_profile",
                    payload.toString()
                )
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

    fun checkLawsAccepted(userId: String, callback: (Boolean) -> Unit) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/check_prism_laws",
                    payload.toString()
                )
                if (res.first == 200) {
                    callback(res.second.trim() == "true")
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun acceptPrismLaws(userId: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/accept_prism_laws",
                    payload.toString()
                )
                callback.onDone(res.first == 200 && res.second.trim() == "true", "Kurallar onaylandı.")
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }
}
