package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.DirectMessageItem
import com.prismcrew.prismPortal.states.PrismMemberItem
import org.json.JSONArray
import org.json.JSONObject

object SocialApi {

    fun fetchMembers(viewerId: String, callback: PrismBackend.MembersCallback) {
        Thread {
            try {
                val payload = JSONObject().apply { put("p_viewer_id", viewerId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_prism_members",
                    payload.toString()
                )
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<PrismMemberItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            PrismMemberItem(
                                userId = obj.optString("user_id"),
                                username = obj.optString("username"),
                                bio = obj.optString("bio", "Prism Crew ekosistemi üyesi."),
                                avatarBase64 = obj.optString("avatar_base64", ""),
                                isFollowing = obj.optBoolean("is_following", false),
                                followsYou = obj.optBoolean("follows_you", false),
                                followersCount = obj.optInt("followers_count", 0),
                                statusType = obj.optString("status_type", "offline"),
                                statusLabel = obj.optString("status_label", "Son görülme Bilinmiyor"),
                                isOutdated = obj.optBoolean("is_outdated", false),
                                unreadCount = obj.optInt("unread_count", 0),
                                lastMessage = obj.optString("last_message", ""),
                                lastMessageId = obj.optLong("last_message_id", 0L)
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else {
                    callback.onError("Üyeler alınamadı (${res.first})")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun toggleFollow(followerId: String, followingId: String, callback: (Boolean) -> Unit) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_follower_id", followerId.trim())
                    put("p_following_id", followingId.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/toggle_prism_follow",
                    payload.toString()
                )
                if (res.first == 200) {
                    callback(res.second.trim() == "true")
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun fetchConversation(userId: String, partnerId: String, callback: PrismBackend.MessagesCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId.trim())
                    put("p_partner_id", partnerId.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_prism_conversation",
                    payload.toString()
                )
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<DirectMessageItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            DirectMessageItem(
                                id = obj.optLong("id"),
                                senderId = obj.optString("sender_id"),
                                receiverId = obj.optString("receiver_id"),
                                content = obj.optString("content"),
                                isRead = obj.optBoolean("is_read", false),
                                timeLabel = obj.optString("time_label", ""),
                                isDeleted = obj.optBoolean("is_deleted", false)
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else {
                    callback.onError("Mesajlar alınamadı (${res.first})")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }
    fun sendMessage(senderId: String, receiverId: String, content: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_sender_id", senderId.trim())
                    put("p_receiver_id", receiverId.trim())
                    put("p_content", content.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/send_prism_dm",
                    payload.toString()
                )
                if (res.first == 200 && res.second.trim() == "true") {
                    callback.onDone(true, "Gönderildi")
                } else {
                    callback.onDone(false, "Mesaj gönderilemedi.")
                }
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }

    fun deleteMessage(msgId: Long, userId: String, mode: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_msg_id", msgId)
                    put("p_user_id", userId.trim())
                    put("p_mode", mode)
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/delete_prism_dm",
                    payload.toString()
                )
                callback.onDone(res.first == 200 && res.second.trim() == "true", "Mesaj silindi.")
            } catch (e: Exception) {
                callback.onDone(false, "Hata: ${e.message}")
            }
        }.start()
    }

    fun fetchFollowCounts(username: String, callback: (Int, Int) -> Unit) {
        if (username.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_username", username.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_follow_counts",
                    payload.toString()
                )
                if (res.first == 200) {
                    val obj = JSONObject(res.second)
                    callback(obj.optInt("followers", 0), obj.optInt("following", 0))
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun updatePresence(userId: String, state: String, version: String = "2.0.1") {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId.trim())
                    put("p_state", state)
                    put("p_version", version)
                }
                SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/update_prism_presence",
                    payload.toString()
                )
            } catch (_: Exception) {}
        }.start()
    }

    fun fetchLatestUnreadDm(userId: String, callback: (Long, String, String) -> Unit) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply { put("p_user_id", userId.trim()) }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/get_latest_unread_dm",
                    payload.toString()
                )
                if (res.first == 200 && res.second.trim() != "null" && res.second.isNotBlank()) {
                    val obj = JSONObject(res.second)
                    val id = obj.optLong("id", 0L)
                    val sender = obj.optString("sender_username", "")
                    val content = obj.optString("content", "")
                    if (id > 0L && sender.isNotEmpty()) {
                        callback(id, sender, content)
                    }
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun setTyping(userId: String, partnerId: String) {
        if (userId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_user_id", userId.trim())
                    put("p_partner_id", partnerId.trim())
                }
                SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/set_prism_typing",
                    payload.toString()
                )
            } catch (_: Exception) {}
        }.start()
    }

    fun checkPartnerTyping(partnerId: String, viewerId: String, callback: (Boolean) -> Unit) {
        if (partnerId.isBlank() || viewerId.isBlank()) return
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_partner_id", partnerId.trim())
                    put("p_viewer_id", viewerId.trim())
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/check_prism_typing",
                    payload.toString()
                )
                if (res.first == 200) {
                    callback(res.second.trim() == "true")
                }
            } catch (_: Exception) {}
        }.start()
    }
}
