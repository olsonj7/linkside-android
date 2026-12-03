package com.linkside.app.crash

import android.app.Application
import android.os.Build
import android.util.Log
import com.linkside.app.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object CrashReporter {
    private const val TAG = "CrashReporter"

    fun install(app: Application) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { post(error) }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun post(error: Throwable) {
        val base = BuildConfig.API_BASE_URL.trimEnd('/')
        val body = JSONObject()
            .put("buildVersion", BuildConfig.VERSION_NAME)
            .put("osVersion", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            .put("platform", "android")
            .put("callStack", Log.getStackTraceString(error))
            .toString()
        val client = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url("$base/internal/crash-report")
            .post(body.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "crash-report HTTP ${response.code}")
            }
        }
    }
}
