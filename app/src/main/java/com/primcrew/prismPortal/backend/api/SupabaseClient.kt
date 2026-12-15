package com.prismcrew.prismPortal.backend.api

import java.net.HttpURLConnection
import java.net.URL

object SupabaseClient {
    const val SUPABASE_URL = "https://rphdvzroscxlmmdzureh.supabase.co"
    const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InJwaGR2enJvc2N4bG1tZHp1cmVoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTcyODI2MDUsImV4cCI6MjExMjg1ODYwNX0.Y9sEIbA32qvBIxKypWFl9jUJOfQmnQ0oGRW4USRG_Ic"
    const val ADMIN_UID = "8528f9c2-53fa-4c0a-aac9-a04a5289a14b"

    fun getRequest(endpoint: String, bearerToken: String? = null): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("apikey", SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${bearerToken ?: SUPABASE_ANON_KEY}")
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        return Pair(code, body)
    }

    fun postRequest(endpoint: String, jsonBody: String, bearerToken: String? = null): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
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
