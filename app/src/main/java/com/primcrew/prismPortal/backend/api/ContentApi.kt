package com.prismcrew.prismPortal.backend.api

import com.prismcrew.prismPortal.backend.PrismBackend
import com.prismcrew.prismPortal.states.AnnouncementItem
import com.prismcrew.prismPortal.states.AppReleaseInfo
import org.json.JSONArray
import org.json.JSONObject

object ContentApi {

    fun fetchAnnouncements(callback: PrismBackend.AnnouncementsCallback) {
        Thread {
            try {
                val res = SupabaseClient.getRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/announcements?select=id,tag,title,content,date_str,seen_by&order=id.desc"
                )
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val list = mutableListOf<AnnouncementItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val seenArr = obj.optJSONArray("seen_by") ?: JSONArray()
                        val seenUsers = mutableListOf<String>()
                        for (j in 0 until seenArr.length()) {
                            seenUsers.add(seenArr.getString(j))
                        }
                        list.add(
                            AnnouncementItem(
                                id = obj.optLong("id", 0L),
                                tag = obj.optString("tag", "DUYURU"),
                                title = obj.optString("title", ""),
                                content = obj.optString("content", ""),
                                date = obj.optString("date_str", ""),
                                seenBy = seenUsers
                            )
                        )
                    }
                    callback.onLoaded(list)
                } else {
                    callback.onError("Duyurular alınamadı (${res.first})")
                }
            } catch (e: Exception) {
                callback.onError("Bağlantı hatası: ${e.message}")
            }
        }.start()
    }

    fun markAnnouncementsSeen(ids: List<Long>, username: String) {
        if (ids.isEmpty() || username.isBlank()) return
        Thread {
            try {
                val idArray = JSONArray().apply { ids.forEach { put(it) } }
                val payload = JSONObject().apply {
                    put("p_ids", idArray)
                    put("p_username", username.trim())
                }
                SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/mark_announcements_seen",
                    payload.toString()
                )
            } catch (_: Exception) {}
        }.start()
    }
        fun checkLatestRelease(callback: PrismBackend.ReleaseCheckCallback) {
        Thread {
            try {
                val res = SupabaseClient.getRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/app_releases?id=eq.1&select=version_name,apk_url,release_notes,deadline_days"
                )
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    if (arr.length() > 0) {
                        val obj = arr.getJSONObject(0)
                        callback.onResult(
                            AppReleaseInfo(
                                versionName = obj.optString("version_name", ""),
                                apkUrl = obj.optString("apk_url", ""),
                                releaseNotes = obj.optString("release_notes", ""),
                                deadlineDays = obj.optInt("deadline_days", 3).coerceIn(1, 4)
                            )
                        )
                        return@Thread
                    }
                }
                callback.onResult(null)
            } catch (_: Exception) {
                callback.onResult(null)
            }
        }.start()
    }

    fun submitCrashReport(username: String, deviceInfo: String, report: String, callback: PrismBackend.SimpleActionCallback) {
        Thread {
            try {
                val payload = JSONObject().apply {
                    put("p_username", username)
                    put("p_device", deviceInfo)
                    put("p_report", report)
                }
                val res = SupabaseClient.postRequest(
                    "${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/submit_crash_report",
                    payload.toString()
                )
                callback.onDone(res.first == 200, "Rapor sunucuya iletildi!")
            } catch (e: Exception) {
                callback.onDone(false, "Gönderilemedi: ${e.message}")
            }
        }.start()
    }
}
