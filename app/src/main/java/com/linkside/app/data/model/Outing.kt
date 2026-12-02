package com.linkside.app.data.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

data class Outing(
    val id: String,
    val creatorId: String,
    val courseName: String,
    val courseId: String? = null,
    val date: String,
    val name: String? = null,
    val status: String = "open",
    val createdAt: Double? = null,
    val teeTimeCount: Int = 0,
    val golfersNeeded: Int = 0,
    val slots: List<OutingSlot> = emptyList(),
    val roster: List<OutingRosterEntry> = emptyList(),
) {
    val displayTitle: String
        get() = name?.trim()?.takeIf { it.isNotEmpty() } ?: courseName

    val confirmedCount: Int
        get() = roster.count { it.status == "yes" }

    val waitlist: List<OutingRosterEntry>
        get() = roster.filter { it.waitlisted }

    val maybeGolfers: List<OutingRosterEntry>
        get() = roster.filter { it.status == "maybe" }

    val outGolfers: List<OutingRosterEntry>
        get() = roster.filter { it.status == "no" }

    fun startInstant(): Instant? =
        slots.mapNotNull { it.dateInstant() }.minOrNull() ?: parseDay(date)

    fun lastTeeTime(): Instant? =
        slots.mapNotNull { it.dateInstant() }.maxOrNull() ?: parseDay(date)

    /** Past once the last tee time is more than 5 hours ago — same cutoff as iOS Profile. */
    fun isPast(now: Instant = Instant.now()): Boolean {
        val last = lastTeeTime() ?: return false
        return last.plusSeconds(5 * 3600) <= now
    }

    fun formattedDate(): String {
        val instant = startInstant() ?: return "Date TBD"
        val zoned = instant.atZone(ZoneId.systemDefault())
        return DateTimeFormatter.ofPattern("EEE • MMM d, yyyy", Locale.getDefault()).format(zoned)
    }

    fun isHost(user: User?): Boolean = creatorId == user?.id

    fun myRosterEntry(user: User?): OutingRosterEntry? {
        if (user == null) return null
        return roster.firstOrNull { entry ->
            (!entry.userId.isNullOrBlank() && entry.userId == user.id) ||
                (!entry.phone.isNullOrBlank() && !user.phone.isNullOrBlank() &&
                    entry.phone == user.phone)
        }
    }

    companion object {
        fun parseDay(raw: String): Instant? {
            val iso = parseIso(raw)
            if (iso != null) return iso
            return try {
                val day = LocalDate.parse(raw.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                day.atTime(23, 0).atZone(ZoneId.systemDefault()).toInstant()
            } catch (_: DateTimeParseException) {
                null
            }
        }
    }
}

data class OutingSlot(
    val id: String,
    val slotIndex: Int = 0,
    val date: String,
    val golfers: List<OutingGolfer> = emptyList(),
) {
    fun dateInstant(): Instant? = parseIso(date)

    fun timeLabel(): String {
        val instant = dateInstant() ?: return "TBD"
        return DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
            .format(instant.atZone(ZoneId.systemDefault()))
    }

    fun title(): String = "Tee ${slotIndex + 1} · ${timeLabel()}"

    val isFull: Boolean get() = golfers.size >= 4

    val openSpots: Int get() = maxOf(0, 4 - golfers.size)
}

data class OutingGolfer(
    val name: String,
    val phone: String? = null,
    val userId: String? = null,
    val isHost: Boolean? = null,
) {
    val rowId: String get() = userId ?: phone ?: name
}

data class OutingRosterEntry(
    val name: String,
    val phone: String? = null,
    val userId: String? = null,
    val isHost: Boolean = false,
    val status: String = "waiting",
    val assignedSlotId: String? = null,
    val waitlisted: Boolean = false,
) {
    val rowId: String get() = userId ?: phone ?: name
}

data class CreateOutingRequest(
    val courseName: String,
    val courseId: String? = null,
    val date: String,
    val name: String? = null,
    val slotTimes: List<String>,
    val invites: List<InvitePayload> = emptyList(),
    val timeZone: String,
)

data class UpdateOutingRequest(
    val date: String,
    val name: String = "",
    val slotTimes: List<String>,
)

data class OutingAssignRequest(
    val slotId: String,
    val phone: String? = null,
    val userId: String? = null,
)

data class OutingRsvpRequest(
    val status: String,
    val phone: String? = null,
    val userId: String? = null,
)

data class OutingRemoveInviteRequest(
    val phone: String? = null,
    val userId: String? = null,
)

data class OutingResponse(
    val ok: Boolean,
    val outing: Outing? = null,
    val error: String? = null,
    val manualInvites: List<ManualInvite> = emptyList(),
)

data class OutingsListResponse(
    val ok: Boolean,
    val outings: List<Outing> = emptyList(),
    val error: String? = null,
)

data class CreateOutingResult(
    val outing: Outing,
    val manualInvites: List<ManualInvite> = emptyList(),
)

internal fun parseIso(raw: String): Instant? {
    return try {
        Instant.parse(raw)
    } catch (_: DateTimeParseException) {
        try {
            DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(raw, Instant::from)
        } catch (_: Exception) {
            null
        }
    }
}
