package com.prismcrew.prismPortal.core

import android.content.Context
import android.content.Intent
import android.os.Build
import com.prismcrew.prismPortal.CrashActivity
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

class CrashHandler(private val context: Context) : Thread.UncaughtExceptionHandler {
    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val report = buildString {
                appendLine("=== PRISM PORTAL CRASH RAPORU ===")
                appendLine("Sürüm: v1.7.0")
                appendLine("Cihaz: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})")
                appendLine("Thread: ${thread.name}")
                appendLine("--------------------------------")
                append(sw.toString())
            }

            val intent = Intent(context, CrashActivity::class.java).apply {
                putExtra("CRASH_REPORT", report)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            context.startActivity(intent)
            android.os.Process.killProcess(android.os.Process.myPid())
            exitProcess(10)
        } catch (_: Exception) {
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        fun install(context: Context) {
            Thread.setDefaultUncaughtExceptionHandler(CrashHandler(context.applicationContext))
        }
    }
}
