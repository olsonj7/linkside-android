package com.linkside.app.data.swing

import android.content.Context
import com.linkside.app.data.api.ApiClient
import com.linkside.app.data.model.SavedSwingAnalysis
import com.squareup.moshi.Types

class SwingHistoryStore(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val adapter = ApiClient.moshi.adapter<List<SavedSwingAnalysis>>(LIST_TYPE)

    fun load(userId: String?): List<SavedSwingAnalysis> {
        val json = prefs.getString(key(userId), null) ?: return emptyList()
        return runCatching { adapter.fromJson(json).orEmpty() }
            .getOrDefault(emptyList())
            .sortedByDescending { it.date }
    }

    fun save(entry: SavedSwingAnalysis, userId: String?) {
        val next = (listOf(entry) + load(userId).filterNot { it.id == entry.id }).take(MAX_ENTRIES)
        persist(next, userId)
    }

    fun delete(id: String, userId: String?) {
        persist(load(userId).filterNot { it.id == id }, userId)
    }

    private fun persist(entries: List<SavedSwingAnalysis>, userId: String?) {
        prefs.edit().putString(key(userId), adapter.toJson(entries)).apply()
    }

    companion object {
        private const val PREFS = "swing_history"
        private const val MAX_ENTRIES = 50
        private val LIST_TYPE = Types.newParameterizedType(List::class.java, SavedSwingAnalysis::class.java)

        fun key(userId: String?): String = "savedSwings_${userId ?: "unknown"}"
    }
}
