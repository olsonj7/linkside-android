package com.linkside.app.data.prefs

import android.content.Context

/**
 * Tracks the timestamp (ms since epoch) of the newest chat message the user has seen
 * per tee time or trip, so unread badges can be computed without a server round-trip.
 * Mirrors iOS `ChatReadStore`.
 */
object ChatReadStore {
    private const val PREFS = "chat_read"
    private const val TEE_TIME_PREFIX = "teeTime."
    private const val TRIP_PREFIX = "trip."

    fun lastReadTeeTime(context: Context, teeTimeId: String): Double =
        lastRead(context, TEE_TIME_PREFIX + teeTimeId)

    fun markTeeTimeRead(context: Context, teeTimeId: String, timestamp: Double) {
        markRead(context, TEE_TIME_PREFIX + teeTimeId, timestamp)
    }

    fun lastReadTrip(context: Context, tripId: String): Double =
        lastRead(context, TRIP_PREFIX + tripId)

    fun markTripRead(context: Context, tripId: String, timestamp: Double) {
        markRead(context, TRIP_PREFIX + tripId, timestamp)
    }

    fun unreadCount(
        lastRead: Double,
        messageTimes: List<Pair<Double, String>>,
        myId: String,
    ): Int = messageTimes.count { (createdAt, senderId) ->
        createdAt > lastRead && senderId != myId
    }

    private fun lastRead(context: Context, key: String): Double {
        val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(key, 0L)
        return stored.toDouble()
    }

    private fun markRead(context: Context, key: String, timestamp: Double) {
        val millis = timestamp.toLong()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getLong(key, 0L)
        if (millis <= existing) return
        prefs.edit().putLong(key, millis).apply()
    }
}
