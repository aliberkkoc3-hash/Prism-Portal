package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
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
}
