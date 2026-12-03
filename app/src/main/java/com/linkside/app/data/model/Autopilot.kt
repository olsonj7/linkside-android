package com.linkside.app.data.model

import kotlin.math.roundToInt

val AUTOPILOT_INTERVAL_DAYS = listOf(0.5, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0)

fun autopilotIntervalLabel(days: Double): String {
    if (days < 1.0) return "12 hours"
    val n = days.roundToInt()
    return "$n day${if (n == 1) "" else "s"}"
}

fun autopilotIntervalHours(days: Double): Int = (days * 24).roundToInt()

fun canArmAutopilot(
    sendInvites: Boolean,
    autopilotEnabled: Boolean,
    isSilver: Boolean,
    groupCount: Int,
): Boolean = sendInvites && autopilotEnabled && isSilver && groupCount > 0

fun moveOrderedIds(ids: List<String>, fromIndex: Int, toIndex: Int): List<String> {
    if (fromIndex !in ids.indices || toIndex !in ids.indices) return ids
    val next = ids.toMutableList()
    val item = next.removeAt(fromIndex)
    next.add(toIndex, item)
    return next
}
