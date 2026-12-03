package com.linkside.app.data.model

import com.squareup.moshi.Json
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class GolfTrip(
    val id: String,
    val name: String,
    val location: String,
    val startDate: Double,
    val endDate: Double,
    val costPerPerson: Double? = null,
    val golfersNeeded: Int,
    val creatorId: String,
    val invites: List<Invite> = emptyList(),
    val notes: String? = null,
    val venmoHandle: String? = null,
    val deposit: Double? = null,
    val createdAt: Double? = null,
    val resortPlaceId: String? = null,
    val resortLink: String? = null,
    val paymentLink: String? = null,
) {
    val yesCount: Int get() = invites.count { it.inviteStatus == InviteStatus.YES }
    val isFull: Boolean get() = yesCount >= golfersNeeded

    fun myInvite(user: User?): Invite? = invites.firstOrNull { it.matchesUser(user) }

    fun isHost(user: User?): Boolean = creatorId == user?.id

    fun isDeclinedBy(user: User?): Boolean = myInvite(user)?.inviteStatus == InviteStatus.NO

    /** Ended when the outing day's start is before today's start (matches iOS `hasEnded`). */
    fun hasEnded(now: Instant = Instant.now()): Boolean {
        val end = parsedEnd() ?: parsedStart() ?: return false
        val zone = ZoneId.systemDefault()
        return end.atZone(zone).toLocalDate().isBefore(now.atZone(zone).toLocalDate())
    }

    /** Keep declined trips visible for 24 hours after end date (matches iOS). */
    fun isActiveDeclined(user: User?, now: Instant = Instant.now()): Boolean {
        if (!isDeclinedBy(user)) return false
        val end = parsedEnd() ?: parsedStart() ?: return false
        return end.isAfter(now.minusSeconds(24 * 3600))
    }

    /** Local RSVP patch for optimistic UI before the server round-trip completes. */
    fun withInviteStatusFor(
        user: User?,
        status: InviteStatus,
    ): GolfTrip {
        return copy(
            invites = invites.map { invite ->
                if (invite.matchesUser(user)) invite.copy(status = status.raw) else invite
            },
        )
    }

    fun parsedStart(): Instant? = TripDates.parse(startDate)

    fun parsedEnd(): Instant? = TripDates.parse(endDate)

    fun formattedDateRange(): String {
        val start = parsedStart() ?: return ""
        val end = parsedEnd() ?: return ""
        val zone = ZoneId.systemDefault()
        val startZ = start.atZone(zone)
        val endZ = end.atZone(zone)
        val monthDay = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
        if (startZ.toLocalDate() == endZ.toLocalDate()) {
            val full = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
            return full.format(startZ)
        }
        return "${monthDay.format(startZ)} – ${monthDay.format(endZ)}"
    }

    fun formattedCost(): String? {
        val cost = costPerPerson ?: return null
        if (cost <= 0) return null
        return "$${cost.toInt()}/person"
    }

    fun formattedDeposit(): String? {
        val amount = deposit ?: return null
        if (amount <= 0) return null
        return "$${amount.toInt()} deposit"
    }

    fun formattedBalance(): String? {
        val cost = costPerPerson ?: return null
        val dep = deposit ?: 0.0
        val balance = cost - dep
        if (balance <= 0) return null
        return "$${balance.toInt()} balance"
    }

    fun matchesListFilter(filter: TripListFilter, user: User?, now: Instant = Instant.now()): Boolean {
        return when (filter) {
            TripListFilter.Upcoming -> !isDeclinedBy(user) && !hasEnded(now)
            TripListFilter.Past -> !isDeclinedBy(user) && hasEnded(now)
            TripListFilter.Declined -> isDeclinedBy(user)
        }
    }
}

enum class TripListFilter(val label: String) {
    Upcoming("Upcoming"),
    Past("Past"),
    Declined("Declined"),
}

object TripDates {
    fun parse(raw: Double?): Instant? {
        if (raw == null) return null
        return Instant.ofEpochMilli(raw.toLong())
    }
}

data class GolfTripsListResponse(
    val ok: Boolean,
    val trips: List<GolfTrip> = emptyList(),
)

data class GolfTripResponse(
    val ok: Boolean,
    val trip: GolfTrip? = null,
    val error: String? = null,
)

data class TripRsvpRequest(
    val status: String,
    /** Posted to the trip chat ("Steve says maybe. Asking his wife."). */
    val note: String? = null,
)

data class TripPaymentRequest(
    val paid: Boolean,
    val phone: String? = null,
    val userId: String? = null,
)

data class TripChatMessage(
    val id: String,
    @Json(name = "trip_id") val tripId: String? = null,
    @Json(name = "sender_id") val senderId: String,
    @Json(name = "sender_name") val senderName: String,
    val text: String,
    /** Emoji → list of user IDs who reacted. */
    val reactions: Map<String, List<String>> = emptyMap(),
    /** "text" or "poll". */
    val kind: String? = null,
    val poll: Poll? = null,
    @Json(name = "created_at") val createdAt: Double,
) {
    val isPoll: Boolean get() = kind == "poll" && poll != null

    fun formattedTime(): String = com.linkside.app.ui.components.ChatTimestamps.format(createdAt)
}

data class TripMessagesResponse(
    val ok: Boolean,
    val messages: List<TripChatMessage> = emptyList(),
)

data class TripMessageResponse(
    val ok: Boolean,
    val message: TripChatMessage? = null,
    val error: String? = null,
)

data class SendTripMessageRequest(
    val text: String,
    val mentions: List<String> = emptyList(),
)

/** A host-posted announcement on a golf trip. Mirrors iOS `TripAnnouncement`. */
data class TripAnnouncement(
    val id: String,
    val tripId: String,
    val message: String,
    val createdAt: Double,
    val editedAt: Double? = null,
) {
    fun formattedDate(): String {
        val instant = Instant.ofEpochMilli(createdAt.toLong())
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a", Locale.getDefault())
        val base = formatter.format(instant.atZone(ZoneId.systemDefault()))
        return if (editedAt != null) "$base · edited" else base
    }
}

data class TripAnnouncementsResponse(
    val ok: Boolean,
    val announcements: List<TripAnnouncement> = emptyList(),
)

data class PostAnnouncementRequest(
    val message: String,
)

data class TripNotifyOnYesRequest(
    val enabled: Boolean,
)

data class PostAnnouncementResponse(
    val ok: Boolean,
    val announcement: TripAnnouncement? = null,
    val error: String? = null,
)

data class Photo(
    val id: String,
    val url: String,
    val uploaderId: String,
    val createdAt: Double,
    val tripId: String? = null,
    val teeTimeId: String? = null,
)

data class PhotosResponse(
    val ok: Boolean,
    val photos: List<Photo> = emptyList(),
)

data class PhotoResponse(
    val ok: Boolean,
    val photo: Photo? = null,
    val error: String? = null,
)

data class CreateGolfTripRequest(
    val name: String,
    val location: String,
    val startDate: Long,
    val endDate: Long,
    val golfersNeeded: Int,
    val invites: List<InvitePayload> = emptyList(),
    val costPerPerson: Double? = null,
    val deposit: Double? = null,
    val notes: String? = null,
    val resortPlaceId: String? = null,
    val paymentLink: String? = null,
    val venmoHandle: String? = null,
)

data class UpdateGolfTripRequest(
    val name: String,
    val location: String,
    val startDate: Long,
    val endDate: Long,
    val golfersNeeded: Int,
    val costPerPerson: Double? = null,
    val deposit: Double? = null,
    val notes: String? = null,
    val resortPlaceId: String? = null,
    val paymentLink: String? = null,
    val venmoHandle: String? = null,
)

data class GolfTripCreateResponse(
    val ok: Boolean,
    val trip: GolfTrip? = null,
    val manualInvites: List<ManualInvite> = emptyList(),
    val error: String? = null,
)

data class CreateGolfTripResult(
    val trip: GolfTrip,
    val manualInvites: List<ManualInvite> = emptyList(),
)

data class PendingTripPayment(
    val tripId: String,
    val kind: String,
    val clientSecret: String,
    val publishableKey: String,
)

data class TripUpdateStatusRequest(
    val status: String,
    val phone: String? = null,
    val userId: String? = null,
)

data class PlaceSearchResponse(
    val ok: Boolean,
    val places: List<GolfCourse> = emptyList(),
)

data class TripPaymentInfoResponse(
    val ok: Boolean,
    val collectEnabled: Boolean = false,
    val error: String? = null,
)

data class TripPaymentIntentRequest(
    val kind: String,
)

data class TripPaymentIntentResponse(
    val ok: Boolean,
    val clientSecret: String? = null,
    val publishableKey: String? = null,
    val processingFeeCents: Int = 0,
    val error: String? = null,
)

data class StripeConnectStatusResponse(
    val ok: Boolean,
    val connected: Boolean = false,
    val error: String? = null,
)

data class StripeConnectOnboardResponse(
    val ok: Boolean,
    val url: String? = null,
    val error: String? = null,
)
