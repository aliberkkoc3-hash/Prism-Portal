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
                val res = SupabaseClient.getRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/announcements?select=*&order=id.desc")
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    val items = mutableListOf<AnnouncementItem>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val seenArr = obj.optJSONArray("seen_by")
                        val seenList = mutableListOf<String>()
                        if (seenArr != null) {
                            for (j in 0 until seenArr.length()) seenList.add(seenArr.optString(j))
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
            for (id in ids) {
                try {
                    val payload = JSONObject().apply {
                        put("p_announcement_id", id)
                        put("p_username", username.trim())
                    }
                    SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/mark_announcement_seen", payload.toString())
                } catch (_: Exception) {}
            }
        }.start()
    }

    fun checkLatestRelease(callback: PrismBackend.ReleaseCheckCallback) {
        Thread {
            try {
                val res = SupabaseClient.getRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/app_releases?id=eq.1&select=*")
                if (res.first == 200) {
                    val arr = JSONArray(res.second)
                    if (arr.length() > 0) {
                        val obj = arr.getJSONObject(0)
                        callback.onResult(
                            AppReleaseInfo(
                                versionName = obj.optString("version_name", "2.0.1"),
                                apkUrl = obj.optString("apk_url", ""),
                                releaseNotes = obj.optString("release_notes", "")
                            )
                        )
                    } else callback.onResult(null)
                } else callback.onResult(null)
            } catch (_: Exception) { callback.onResult(null) }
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
                val res = SupabaseClient.postRequest("${SupabaseClient.SUPABASE_URL}/rest/v1/rpc/submit_crash_report", payload.toString())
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
}
