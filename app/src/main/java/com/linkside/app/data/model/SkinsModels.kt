package com.linkside.app.data.model

import java.util.Locale
import kotlin.math.roundToInt

data class TournamentSkinsPlayer(
    val entrantId: String,
    val name: String,
    val skinsWon: Int = 0,
    val payoutCents: Int? = null,
)

data class TournamentSkinsHole(
    val hole: Int,
    val status: String,
    val skinValue: Int? = null,
    val winnerEntrantId: String? = null,
    val winnerName: String? = null,
    val score: Int? = null,
)

data class TournamentSkins(
    val holesCount: Int = 18,
    val completedHoles: Int = 0,
    val carryover: Int = 0,
    val complete: Boolean = false,
    val buyInCents: Int? = null,
    val potCents: Int? = null,
    val skinsAwarded: Int? = null,
    val skinValueCents: Int? = null,
    val entrantCount: Int? = null,
    val players: List<TournamentSkinsPlayer> = emptyList(),
    val holes: List<TournamentSkinsHole> = emptyList(),
)

data class SkinsEntry(
    val id: String,
    val paid: Boolean = false,
    val paymentMethod: String? = null,
    val amountCents: Int? = null,
    val paidAt: String? = null,
    val paymentPending: Boolean? = null,
)

data class SkinsEntrant(
    val entrantId: String,
    val name: String,
    val memberNames: List<String> = emptyList(),
    val isTeam: Boolean = false,
    val competing: Boolean = false,
    val paid: Boolean = false,
    val entries: List<SkinsEntry> = emptyList(),
)

data class SkinsGameSettings(
    val enabled: Boolean = false,
    val holes: Int = 18,
    val format: String = "stroke_play",
    val buyInCents: Int = 0,
    val venmoHandle: String? = null,
    val payInApp: Boolean = false,
)

data class SkinsGame(
    val isHost: Boolean = false,
    val joinOpen: Boolean = false,
    val settings: SkinsGameSettings = SkinsGameSettings(),
    val myEntrant: SkinsEntrant? = null,
    val entrants: List<SkinsEntrant> = emptyList(),
    val orphanEntries: List<SkinsEntry> = emptyList(),
    val skins: TournamentSkins = TournamentSkins(),
    val ok: Boolean = true,
    val error: String? = null,
)

data class JoinSkinsRequest(
    val entrantId: String? = null,
)

data class MarkSkinsPaidRequest(
    val paid: Boolean,
    val paymentMethod: String = "venmo",
)

data class ConfirmSkinsPaymentRequest(
    val paymentIntentId: String,
)

data class SkinsPaymentIntentResponse(
    val ok: Boolean = true,
    val clientSecret: String? = null,
    val paymentIntentId: String? = null,
    val publishableKey: String? = null,
    val subtotalCents: Int? = null,
    val processingFeeCents: Int? = null,
    val error: String? = null,
)

data class SkinsRemoveResponse(
    val ok: Boolean = true,
    val refunded: Boolean? = null,
    val error: String? = null,
)

data class SkinsJoinResponse(
    val ok: Boolean = true,
    val alreadyJoined: Boolean? = null,
    val error: String? = null,
)

/** Parses "20", "20.5", "$20.00" into cents; null if invalid. Empty → 0. */
fun skinsCentsFromDollars(text: String): Int? {
    val trimmed = text.trim().replace("$", "")
    if (trimmed.isEmpty()) return 0
    val value = trimmed.toDoubleOrNull() ?: return null
    if (value < 0 || value > 1000) return null
    return (value * 100).roundToInt()
}

fun skinsDollarsText(cents: Int): String =
    if (cents % 100 == 0) "${cents / 100}" else String.format(Locale.US, "%.2f", cents / 100.0)

fun skinsMoney(cents: Int): String = String.format(Locale.US, "$%.2f", cents / 100.0)

fun skinsEntrantStatusLabel(entrant: SkinsEntrant, buyInCents: Int): Pair<String, Boolean> {
    // second = warning (terracotta) vs success/neutral handled by caller
    return when {
        entrant.entries.isEmpty() -> "Not joined" to false
        entrant.competing -> {
            if (entrant.paid && buyInCents > 0) "Paid · playing" to false
            else "Playing" to false
        }
        else -> "Joined · buy-in unpaid" to true
    }
}

fun skinsVenmoPayUrl(handle: String, amountCents: Int, note: String): String {
    val clean = handle.trim().removePrefix("@")
    val amount = String.format(Locale.US, "%.2f", amountCents / 100.0)
    val encodedNote = java.net.URLEncoder.encode(note, Charsets.UTF_8.name())
    return "https://venmo.com/$clean?txn=pay&amount=$amount&note=$encodedNote"
}
