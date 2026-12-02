package com.linkside.app.ui.components

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Chat bubble timestamps: time-only today, otherwise include the year (matches iOS). */
object ChatTimestamps {
    private val todayFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val pastFmt = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a", Locale.getDefault())

    fun format(createdAtMs: Double, now: Instant = Instant.now()): String {
        val zoned = Instant.ofEpochMilli(createdAtMs.toLong()).atZone(ZoneId.systemDefault())
        val today = LocalDate.ofInstant(now, ZoneId.systemDefault())
        return if (zoned.toLocalDate() == today) todayFmt.format(zoned) else pastFmt.format(zoned)
    }
}
