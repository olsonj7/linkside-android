package com.linkside.app.data.model

import com.squareup.moshi.Json
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Tournament(
    val id: String,
    val name: String,
    val date: Long? = null,
    val startTime: String? = null,
    val courseName: String,
    val courseId: String? = null,
    val format: String? = null,
    val handicapFormat: String? = null,
    val maxPlayers: Int? = null,
    val entryFee: Double? = null,
    val paymentMode: String? = null,
    val creatorId: String? = null,
    val notes: String? = null,
    val silentAuctionUrl: String? = null,
    val startingHoles: Int? = null,
    val status: String = "draft",
    val createdAt: Long? = null,
    val filledSpots: Int? = null,
    val myParticipantStatus: String? = null,
    val skinsEnabled: Boolean? = null,
    val skinsHoles: Int? = null,
    val skinsBuyInCents: Int? = null,
    val skinsVenmoHandle: String? = null,
) {
    fun isCreator(userId: String): Boolean = creatorId == userId
    val isOpen: Boolean get() = status == "open"
    val isRegistered: Boolean
        get() = myParticipantStatus in setOf("registered", "checked_in", "waitlist")
    val isWithdrawn: Boolean get() = myParticipantStatus == "withdrawn"

    /** Standalone Skins format, or side game on Stroke Play / Scramble. */
    val hasSkins: Boolean
        get() = format == "skins" || (format in SKINS_SIDE_GAME_FORMATS && skinsEnabled == true)

    /** Human-readable registration status, matching iOS ParticipantStatus.displayName. */
    val myParticipantStatusLabel: String?
        get() = participantStatusLabel(myParticipantStatus)

    /** Human-readable play format (e.g. "Scramble"), matching iOS TournamentFormat.displayName. */
    val formatLabel: String?
        get() = when (format) {
            "stroke_play" -> "Stroke Play"
            "scramble" -> "Scramble"
            "best_ball" -> "Best Ball"
            "match_play" -> "Match Play"
            "skins" -> "Skins"
            else -> format?.takeIf { it.isNotBlank() }
                ?.replace('_', ' ')
                ?.replaceFirstChar { it.uppercase() }
        }

    /** Human-readable handicap format, matching iOS HandicapFormat.displayName. */
    val handicapLabel: String?
        get() = when (handicapFormat) {
            "none" -> "No Handicap"
            "full" -> "Full Handicap"
            "partial" -> "Partial Handicap"
            else -> null
        }

    fun parsedInstant(): Instant? = date?.let { Instant.ofEpochMilli(it) }

    fun formattedDate(): String {
        val instant = parsedInstant() ?: return "Date TBA"
        val zoned = instant.atZone(ZoneId.systemDefault())
        val day = DateTimeFormatter.ofPattern("EEE • MMM d", Locale.getDefault()).format(zoned)
        return if (!startTime.isNullOrBlank()) "$day • $startTime" else day
    }
}

/** Human-readable participant status, matching iOS ParticipantStatus.displayName. */
fun participantStatusLabel(status: String?): String? = when (status) {
    null, "" -> null
    "invited" -> "Invited"
    "registered" -> "Registered"
    "checked_in" -> "Checked In"
    "waitlist" -> "Waitlist"
    "withdrawn" -> "Withdrawn"
    "declined" -> "Declined"
    else -> status.replace('_', ' ').split(' ')
        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
}

data class TournamentParticipant(
    val id: String,
    val tournamentId: String = "",
    val userId: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val name: String,
    val status: String = "invited",
    val handicap: Double? = null,
    val tee: String? = null,
    val teamId: String? = null,
    val teamName: String? = null,
    val groupName: String? = null,
    val cartNumber: Int? = null,
    val startingHole: Int? = null,
    val paymentStatus: String? = null,
    val paidOnline: Boolean? = null,
    val productId: String? = null,
    val addonProductIds: List<String>? = null,
) {
    val isPaid: Boolean get() = paymentStatus?.lowercase() == "paid"
    val isRefunded: Boolean get() = paymentStatus?.lowercase() == "refunded"
    val canRefund: Boolean get() = paidOnline == true && !isRefunded
    val hasAssignment: Boolean
        get() = !teamName.isNullOrBlank() ||
            !groupName.isNullOrBlank() ||
            !tee.isNullOrBlank() ||
            cartNumber != null ||
            startingHole != null
}

data class TournamentProduct(
    val id: String,
    val tournamentId: String? = null,
    val name: String,
    val description: String? = null,
    val price: Double? = null,
    val priceCents: Int? = null,
    @Json(name = "is_addon") val isAddonSnake: Boolean? = null,
    val isAddon: Boolean? = null,
    @Json(name = "team_size") val teamSizeSnake: Int? = null,
    val teamSize: Int? = null,
) {
    val resolvedIsAddon: Boolean get() = isAddon == true || isAddonSnake == true
    val resolvedTeamSize: Int? get() = teamSize ?: teamSizeSnake
    val resolvedPriceCents: Int
        get() = priceCents ?: ((price ?: 0.0) * 100).toInt()
    val isFree: Boolean get() = resolvedPriceCents <= 0
    val isTeamProduct: Boolean get() = resolvedTeamSize != null
    val priceDisplay: String
        get() = if (isFree) "Free" else String.format("$%.2f", resolvedPriceCents / 100.0)
}

data class TournamentsListResponse(
    val ok: Boolean,
    val tournaments: List<Tournament> = emptyList(),
    val error: String? = null,
)

data class TournamentDetailResponse(
    val ok: Boolean,
    val tournament: Tournament? = null,
    val participants: List<TournamentParticipant> = emptyList(),
    val error: String? = null,
)

data class TournamentProductsResponse(
    val ok: Boolean,
    val products: List<TournamentProduct> = emptyList(),
    val error: String? = null,
)

data class TeamInvitePayload(
    val name: String,
    val phone: String? = null,
    val userId: String? = null,
)

data class TournamentRegisterRequest(
    val productIds: List<String> = emptyList(),
    val teammates: List<TeamInvitePayload> = emptyList(),
    val groupName: String? = null,
    val teamName: String? = null,
    val paymentIntentId: String? = null,
    val joinSkins: Boolean? = null,
)

data class TournamentRegisterResponse(
    val ok: Boolean,
    val participant: TournamentParticipant? = null,
    val teamId: String? = null,
    val waitlisted: Boolean = false,
    val skinsMessage: String? = null,
    val error: String? = null,
)

/** Body for self RSVP updates (e.g. withdrawing) on a tournament participant. */
data class TournamentParticipantStatusRequest(
    val status: String,
)

data class TournamentParticipantResponse(
    val ok: Boolean,
    val participant: TournamentParticipant? = null,
    val error: String? = null,
)

object TournamentGrouping {
    const val PLAYERS_PER_CART = 2
    const val CARTS_PER_TEAM = 2
    const val PLAYERS_PER_TEAM = PLAYERS_PER_CART * CARTS_PER_TEAM
    const val PLAYERS_PER_GROUP = 8
    const val DEFAULT_STARTING_HOLES = 18
    const val MAX_STARTING_HOLES = 27

    fun resolvedStartingHoles(value: Int?): Int =
        (value ?: DEFAULT_STARTING_HOLES).coerceIn(1, MAX_STARTING_HOLES)

    fun nextCartNumber(teamCarts: List<Int?>): Int? {
        if (teamCarts.size >= PLAYERS_PER_TEAM) return null
        val cart1 = teamCarts.count { it == null || it == 1 }
        return if (cart1 < PLAYERS_PER_CART) 1 else 2
    }
}

val SELECTABLE_TOURNAMENT_FORMATS = listOf("stroke_play", "scramble", "best_ball", "skins")

/** Formats that can run Skins as a side game (Scramble scores per team card). */
val SKINS_SIDE_GAME_FORMATS = listOf("stroke_play", "scramble")

fun tournamentFormatLabel(format: String): String = when (format) {
    "stroke_play" -> "Stroke Play"
    "scramble" -> "Scramble"
    "best_ball" -> "Best Ball"
    "match_play" -> "Match Play (Coming Soon)"
    "skins" -> "Skins"
    else -> format.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

fun tournamentStatusLabel(status: String): String = when (status) {
    "draft" -> "Draft"
    "open" -> "Open"
    "in_progress" -> "In Progress"
    "complete" -> "Complete"
    else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

data class CreateTournamentRequest(
    val name: String,
    val date: Long,
    val courseName: String,
    val courseId: String? = null,
    val format: String,
    val handicapFormat: String,
    val maxPlayers: Int? = null,
    val startingHoles: Int? = null,
    val entryFee: Double? = null,
    val notes: String? = null,
    val silentAuctionUrl: String? = null,
    val invites: List<Map<String, String>> = emptyList(),
    val status: String = "draft",
    val startTime: String? = null,
    val paymentMode: String? = null,
    val skinsEnabled: Boolean? = null,
    val skinsHoles: Int? = null,
    val skinsBuyInCents: Int? = null,
    val skinsVenmoHandle: String? = null,
)

data class UpdateTournamentRequest(
    val name: String? = null,
    val date: Long? = null,
    val courseName: String? = null,
    val courseId: String? = null,
    val format: String? = null,
    val handicapFormat: String? = null,
    val maxPlayers: Int? = null,
    val startingHoles: Int? = null,
    val entryFee: Double? = null,
    val notes: String? = null,
    val silentAuctionUrl: String? = null,
    val status: String? = null,
    val startTime: String? = null,
    val paymentMode: String? = null,
    val skinsEnabled: Boolean? = null,
    val skinsHoles: Int? = null,
    val skinsBuyInCents: Int? = null,
    val skinsVenmoHandle: String? = null,
)

data class TournamentMutationResponse(
    val ok: Boolean,
    val tournament: Tournament? = null,
    val error: String? = null,
)

data class CreateTournamentProductRequest(
    val name: String,
    val priceCents: Int,
    val description: String? = null,
    val isAddon: Boolean = false,
)

data class TournamentProductMutationResponse(
    val ok: Boolean,
    val product: TournamentProduct? = null,
    val error: String? = null,
)

data class TournamentInvitePayload(
    val phone: String,
    val name: String,
    val email: String? = null,
)

data class AddTournamentParticipantsRequest(
    val invites: List<TournamentInvitePayload>,
)

data class TournamentParticipantsMutationResponse(
    val ok: Boolean,
    val participants: List<TournamentParticipant> = emptyList(),
    val error: String? = null,
)

data class SendTournamentInvitesRequest(
    val phones: List<String>,
)

data class SendTournamentInvitesResponse(
    val ok: Boolean,
    val sent: Int = 0,
    val emailed: Int = 0,
    val skipped: List<String> = emptyList(),
    val message: String? = null,
    val error: String? = null,
)

data class SetParticipantPaymentRequest(
    val paymentStatus: String,
)

data class TournamentSponsor(
    val id: String,
    val tournamentId: String? = null,
    val companyName: String,
    val contactName: String? = null,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val companyAddress: String? = null,
    val logoUrl: String? = null,
    val amountSponsored: Double? = null,
    val paymentLink: String? = null,
    val paymentStatus: String? = null,
) {
    val isPaid: Boolean get() = paymentStatus?.lowercase() == "paid"
    val formattedAmount: String?
        get() = amountSponsored?.takeIf { it > 0 }?.let { String.format("$%.2f", it) }
}

data class TournamentSponsorsResponse(
    val ok: Boolean,
    val sponsors: List<TournamentSponsor> = emptyList(),
)

data class TournamentPrizeHole(
    val id: String,
    val tournamentId: String? = null,
    val holeNumber: Int,
    val prizeType: String,
    val prizeDescription: String? = null,
    val prizeLink: String? = null,
    val winnerName: String? = null,
)

data class TournamentPrizeHolesResponse(
    val ok: Boolean,
    val prizeHoles: List<TournamentPrizeHole> = emptyList(),
)

data class TournamentAnnouncement(
    val id: String,
    val tournamentId: String? = null,
    val message: String,
    val createdAt: Double? = null,
) {
    fun formattedDate(): String {
        val millis = createdAt?.toLong() ?: return ""
        val instant = Instant.ofEpochMilli(millis)
        return DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a", Locale.getDefault())
            .format(instant.atZone(ZoneId.systemDefault()))
    }
}

data class TournamentAnnouncementsResponse(
    val ok: Boolean,
    val announcements: List<TournamentAnnouncement> = emptyList(),
)

data class TournamentGroupsResponse(
    val ok: Boolean,
    val participants: List<TournamentParticipant> = emptyList(),
)

data class TournamentPaymentIntentRequest(
    val productIds: List<String>,
)

data class TournamentPaymentIntentResponse(
    val ok: Boolean,
    val clientSecret: String? = null,
    val publishableKey: String? = null,
    val teamId: String? = null,
    val processingFeeCents: Int = 0,
    val error: String? = null,
)

data class PendingTournamentPayment(
    val tournamentId: String,
    val clientSecret: String,
    val publishableKey: String,
    val productIds: List<String>,
    val groupName: String?,
    val teamName: String?,
    val teammates: List<TeamInvitePayload>,
    val joinSkins: Boolean = false,
)

data class MyTeamResponse(
    val ok: Boolean,
    val teamId: String? = null,
    val members: List<TournamentParticipant> = emptyList(),
)

data class TeamInviteRequest(
    val teamId: String,
    val teammates: List<TeamInvitePayload>,
)

data class TeamInviteResponse(
    val ok: Boolean,
    val invited: List<TournamentParticipant> = emptyList(),
    val error: String? = null,
)

data class UpdateTeamNameRequest(
    val teamName: String,
)

const val NEW_CHOOSER = "__new__"

fun processingFeeCents(priceCents: Int): Int {
    if (priceCents <= 0) return 0
    return kotlin.math.ceil(priceCents * 0.03 + 30).toInt()
}

fun paymentIntentIdFromClientSecret(secret: String): String =
    secret.substringBefore("_secret_")

fun resolvedChooserName(selected: String, custom: String, allowNew: Boolean): String? {
    if (selected == NEW_CHOOSER) {
        if (!allowNew) return null
        return custom.trim().takeIf { it.isNotEmpty() }
    }
    return selected.takeIf { it.isNotEmpty() }
}

fun chooserNameCollides(selected: String, custom: String, allNames: Set<String>): Boolean {
    if (selected != NEW_CHOOSER) return false
    val trimmed = custom.trim()
    if (trimmed.isEmpty()) return false
    return allNames.contains(trimmed.lowercase())
}

fun tournamentJoinUrl(apiBase: String, tournamentId: String, groupName: String?): String {
    val base = apiBase.trimEnd('/') + "/join/tournament/$tournamentId"
    val group = groupName?.trim()?.takeIf { it.isNotEmpty() } ?: return base
    return "$base?group=${java.net.URLEncoder.encode(group, Charsets.UTF_8.name())}"
}

fun teamInviteSmsBody(
    captainName: String,
    tournamentName: String,
    dateLabel: String,
    courseName: String,
    joinUrl: String,
): String =
    "🏆 $captainName has invited you to join their team at $tournamentName on $dateLabel at $courseName.\n\nRegister here: $joinUrl"

fun filledTournamentSpots(
    participants: List<TournamentParticipant>,
    products: List<TournamentProduct>,
): Int {
    val teamSizeByProduct = products.mapNotNull { p ->
        p.resolvedTeamSize?.let { p.id to it }
    }.toMap()
    var solo = 0
    val teamReserve = mutableMapOf<String, Int>()
    participants.filter { it.status == "registered" || it.status == "checked_in" }.forEach { p ->
        val teamId = p.teamId
        if (!teamId.isNullOrBlank()) {
            val size = p.productId?.let { teamSizeByProduct[it] } ?: 1
            teamReserve[teamId] = maxOf(teamReserve[teamId] ?: 1, size)
        } else {
            solo += 1
        }
    }
    return solo + teamReserve.values.sum()
}

data class TournamentAssignResponse(
    val ok: Boolean,
    val updated: List<TournamentParticipant> = emptyList(),
    val error: String? = null,
)

data class PostTournamentAnnouncementRequest(
    val message: String,
)

data class TournamentAnnouncementMutationResponse(
    val ok: Boolean,
    val announcement: TournamentAnnouncement? = null,
    val error: String? = null,
)

data class UpsertTournamentSponsorRequest(
    val companyName: String? = null,
    val contactName: String? = null,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val companyAddress: String? = null,
    val amountSponsored: Double? = null,
    val logoBase64: String? = null,
)

data class TournamentSponsorMutationResponse(
    val ok: Boolean,
    val sponsor: TournamentSponsor? = null,
    val error: String? = null,
)

data class TournamentSponsorPaymentLinkResponse(
    val ok: Boolean,
    val paymentLink: String? = null,
    val error: String? = null,
)

data class UpsertTournamentPrizeHoleRequest(
    val holeNumber: Int? = null,
    val prizeType: String? = null,
    val prizeDescription: String? = null,
    val prizeLink: String? = null,
    val winnerName: String? = null,
)

data class TournamentPrizeHoleMutationResponse(
    val ok: Boolean,
    val prizeHole: TournamentPrizeHole? = null,
    val error: String? = null,
)

val PRIZE_HOLE_TYPES = listOf(
    "Longest Drive",
    "Closest to the Pin",
    "Longest Putt",
    "Straightest Drive",
    "Hole in One",
)
