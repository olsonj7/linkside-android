package com.linkside.app.data.model

data class GroupPending(
    val teamId: String? = null,
    val teamName: String? = null,
    val groupName: String? = null,
    val cartNumber: Int? = null,
    val startingHole: Int? = null,
)

data class LocalTeam(
    val id: String,
    val name: String,
)

data class TeamBoard(
    val id: String,
    val name: String,
    val groupName: String?,
    val startingHole: Int?,
    val players: List<TournamentParticipant>,
)

fun registeredTournamentPlayers(participants: List<TournamentParticipant>): List<TournamentParticipant> =
    participants.filter { it.status == "registered" || it.status == "checked_in" }

/** One Enter Scores row — scramble collapses to one row per team (iOS TournamentScoreEntryView). */
data class TournamentScoreEntryRow(
    val participant: TournamentParticipant,
    val label: String,
)

fun tournamentScoreEntryRows(
    format: String?,
    participants: List<TournamentParticipant>,
): List<TournamentScoreEntryRow> {
    val sorted = registeredTournamentPlayers(participants)
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.id })
    if (format != "scramble") {
        return sorted.map { TournamentScoreEntryRow(it, it.name) }
    }
    val seen = mutableSetOf<String>()
    return sorted.mapNotNull { participant ->
        val teamId = participant.teamId
        if (teamId.isNullOrBlank()) {
            TournamentScoreEntryRow(participant, participant.name)
        } else if (seen.add(teamId)) {
            TournamentScoreEntryRow(participant, participant.teamName?.takeIf { it.isNotBlank() } ?: "Unnamed team")
        } else {
            null
        }
    }
}

fun findTournamentScorecard(
    format: String?,
    participant: TournamentParticipant,
    cards: List<TournamentScorecard>,
): TournamentScorecard? {
    val teamId = participant.teamId
    if (format == "scramble" && !teamId.isNullOrBlank()) {
        return cards.firstOrNull { it.teamId == teamId }
    }
    return cards.firstOrNull { it.participantId == participant.id }
}

fun upsertTournamentScorecard(
    cards: List<TournamentScorecard>,
    saved: TournamentScorecard,
): List<TournamentScorecard> {
    val without = cards.filterNot { existing ->
        val teamId = saved.teamId
        if (!teamId.isNullOrBlank()) {
            existing.teamId == teamId
        } else {
            existing.participantId != null && existing.participantId == saved.participantId
        }
    }
    return without + saved
}

fun effectiveAssignment(
    participant: TournamentParticipant,
    pending: Map<String, GroupPending>,
): GroupPending {
    val override = pending[participant.id]
    return GroupPending(
        teamId = override?.teamId ?: participant.teamId,
        teamName = override?.teamName ?: participant.teamName,
        groupName = override?.groupName ?: participant.groupName,
        cartNumber = override?.cartNumber ?: participant.cartNumber,
        startingHole = override?.startingHole ?: participant.startingHole,
    )
}

fun unassignedPlayers(
    participants: List<TournamentParticipant>,
    pending: Map<String, GroupPending>,
): List<TournamentParticipant> =
    registeredTournamentPlayers(participants).filter {
        effectiveAssignment(it, pending).teamId.isNullOrBlank()
    }

fun orderedTeamIds(
    participants: List<TournamentParticipant>,
    pending: Map<String, GroupPending>,
    extraTeams: List<LocalTeam>,
): List<String> {
    val seen = linkedSetOf<String>()
    registeredTournamentPlayers(participants).forEach { p ->
        val id = effectiveAssignment(p, pending).teamId
        if (!id.isNullOrBlank()) seen.add(id)
    }
    extraTeams.forEach { if (it.id !in seen) seen.add(it.id) }
    return seen.toList()
}

fun playersOnTeam(
    teamId: String,
    participants: List<TournamentParticipant>,
    pending: Map<String, GroupPending>,
): List<TournamentParticipant> =
    registeredTournamentPlayers(participants)
        .filter { effectiveAssignment(it, pending).teamId == teamId }
        .sortedBy { effectiveAssignment(it, pending).cartNumber ?: 1 }

fun teamNameFor(
    teamId: String,
    participants: List<TournamentParticipant>,
    pending: Map<String, GroupPending>,
    extraTeams: List<LocalTeam>,
    orderedIds: List<String>,
): String {
    val fromPlayer = playersOnTeam(teamId, participants, pending)
        .firstNotNullOfOrNull { effectiveAssignment(it, pending).teamName?.takeIf { name -> name.isNotBlank() } }
    if (!fromPlayer.isNullOrBlank()) return fromPlayer
    extraTeams.firstOrNull { it.id == teamId }?.name?.takeIf { it.isNotBlank() }?.let { return it }
    val index = orderedIds.indexOf(teamId)
    return if (index >= 0) "Team ${index + 1}" else "Team"
}

fun teamBoards(
    participants: List<TournamentParticipant>,
    pending: Map<String, GroupPending>,
    extraTeams: List<LocalTeam>,
): List<TeamBoard> {
    val ids = orderedTeamIds(participants, pending, extraTeams)
    return ids.map { teamId ->
        val players = playersOnTeam(teamId, participants, pending)
        val first = players.firstOrNull()?.let { effectiveAssignment(it, pending) }
        TeamBoard(
            id = teamId,
            name = teamNameFor(teamId, participants, pending, extraTeams, ids),
            groupName = players.firstNotNullOfOrNull { effectiveAssignment(it, pending).groupName?.takeIf { g -> g.isNotBlank() } },
            startingHole = first?.startingHole ?: players.firstNotNullOfOrNull { effectiveAssignment(it, pending).startingHole },
            players = players,
        )
    }
}

fun teamsWithoutHole(boards: List<TeamBoard>): List<TeamBoard> =
    boards.filter { it.startingHole == null }

fun teamsOnHole(boards: List<TeamBoard>, hole: Int): List<TeamBoard> =
    boards.filter { it.startingHole == hole }

fun assignmentChanged(original: TournamentParticipant, pending: GroupPending): Boolean =
    original.teamId != pending.teamId ||
        original.teamName != pending.teamName ||
        original.groupName != pending.groupName ||
        original.cartNumber != pending.cartNumber ||
        original.startingHole != pending.startingHole

data class CartSignPage(
    val teamName: String?,
    val groupName: String?,
    val startingHole: Int?,
    val cartNumber: Int?,
    val players: List<String>,
)

fun cartSignPages(participants: List<TournamentParticipant>): List<CartSignPage> {
    val eligible = registeredTournamentPlayers(participants).filter { it.cartNumber != null }
    val groups = linkedMapOf<String, MutableList<TournamentParticipant>>()
    eligible.forEach { p ->
        val teamKey = p.teamId?.takeIf { it.isNotBlank() } ?: p.groupName ?: "team"
        val key = "$teamKey#${p.cartNumber ?: 0}"
        groups.getOrPut(key) { mutableListOf() }.add(p)
    }
    return groups.values.map { members ->
        val first = members.first()
        CartSignPage(
            teamName = first.teamName?.trim()?.takeIf { it.isNotEmpty() },
            groupName = first.groupName?.trim()?.takeIf { it.isNotEmpty() },
            startingHole = first.startingHole,
            cartNumber = first.cartNumber,
            players = members.map { it.name },
        )
    }.sortedWith(compareBy({ it.startingHole ?: Int.MAX_VALUE }, { it.cartNumber ?: 0 }))
}

fun hasCartSigns(participants: List<TournamentParticipant>): Boolean =
    registeredTournamentPlayers(participants).any { it.cartNumber != null }

enum class PlayerTrackingFilter {
    All, Invited, Paid, Unpaid, NeedsPlayers, SinglesUnpaid, AddOns, CheckedIn, Waitlist, Withdrawn
    ;

    val title: String
        get() = when (this) {
            All -> "All"
            Invited -> "Invited"
            Paid -> "Paid"
            Unpaid -> "Unpaid"
            NeedsPlayers -> "Needs Players"
            SinglesUnpaid -> "Singles Unpaid"
            AddOns -> "Add-Ons"
            CheckedIn -> "Checked In"
            Waitlist -> "Waitlist"
            Withdrawn -> "Withdrawn"
        }
}

data class TrackingTeam(
    val teamId: String,
    val targetSize: Int,
    val members: List<TournamentParticipant>,
    val captain: TournamentParticipant?,
) {
    val openSlots: Int get() = (targetSize - members.size).coerceAtLeast(0)
}

fun trackingTeams(
    participants: List<TournamentParticipant>,
    products: List<TournamentProduct>,
): Map<String, TrackingTeam> {
    val byTeam = participants.mapNotNull { p -> p.teamId?.takeIf { it.isNotBlank() }?.let { it to p } }
        .groupBy({ it.first }, { it.second })
    return byTeam.mapValues { (tid, members) ->
        val captain = members.firstOrNull { it.productId != null } ?: members.firstOrNull()
        val size = captain?.productId?.let { pid -> products.firstOrNull { it.id == pid }?.resolvedTeamSize }
            ?: members.size
        TrackingTeam(tid, maxOf(size, members.size), members, captain)
    }
}

fun trackingIsPaid(
    participant: TournamentParticipant,
    teams: Map<String, TrackingTeam>,
): Boolean {
    if (participant.paymentStatus?.lowercase() == "paid") return true
    val team = participant.teamId?.let { teams[it] } ?: return false
    return team.captain?.paymentStatus?.lowercase() == "paid"
}

fun matchesPlayerFilter(
    participant: TournamentParticipant,
    filter: PlayerTrackingFilter,
    teams: Map<String, TrackingTeam>,
): Boolean {
    val registered = participant.status == "registered" || participant.status == "checked_in"
    val paid = trackingIsPaid(participant, teams)
    return when (filter) {
        PlayerTrackingFilter.All -> true
        PlayerTrackingFilter.Invited -> participant.status == "invited" || participant.status == "not_invited"
        PlayerTrackingFilter.Paid -> registered && paid
        PlayerTrackingFilter.Unpaid -> registered && !paid
        PlayerTrackingFilter.NeedsPlayers ->
            participant.teamId?.let { teams[it]?.openSlots ?: 0 }?.let { it > 0 } == true
        PlayerTrackingFilter.SinglesUnpaid ->
            participant.teamId.isNullOrBlank() && participant.status != "withdrawn" && !paid
        PlayerTrackingFilter.AddOns -> !participant.addonProductIds.isNullOrEmpty()
        PlayerTrackingFilter.CheckedIn -> participant.status == "checked_in"
        PlayerTrackingFilter.Waitlist -> participant.status == "waitlist"
        PlayerTrackingFilter.Withdrawn -> participant.status == "withdrawn"
    }
}
