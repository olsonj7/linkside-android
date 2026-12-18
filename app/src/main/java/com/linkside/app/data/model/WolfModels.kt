package com.linkside.app.data.model

/** Wolf side-game models — mirror iOS WolfGameService; never compute points on device. */

data class WolfPlayer(
    val id: String,
    val name: String,
    /** Setup candidates only: false → show "Not confirmed". */
    val confirmed: Boolean? = null,
    /** Linked round scorecard name; null = unmatched. */
    val scorecardName: String? = null,
    val linkedManually: Boolean? = null,
    /** True when the server matched via golfer_key (not shown to the user). */
    val linkedByKey: Boolean? = null,
)

data class WolfHole(
    val number: Int,
    val wolfId: String,
    val mode: String? = null,
    val partnerId: String? = null,
    val scores: Map<String, Int> = emptyMap(),
    val missingScores: List<String>? = null,
    val result: String = "pending",
    val points: Map<String, Int> = emptyMap(),
)

data class WolfGame(
    val id: String,
    val teeTimeId: String,
    val holeCount: Int,
    /** 1 front/all, 10 back 9. Older servers omit (= 1). */
    val startHole: Int? = 1,
    val revision: Int,
    val players: List<WolfPlayer> = emptyList(),
    val scorecardNames: List<String>? = null,
    val holes: List<WolfHole> = emptyList(),
    val totals: Map<String, Int> = emptyMap(),
    val completedHoles: Int = 0,
)

data class WolfGameResponse(
    val ok: Boolean = true,
    val game: WolfGame? = null,
    val canManage: Boolean? = null,
    val candidates: List<WolfPlayer>? = null,
    val error: String? = null,
)

data class CreateWolfGameRequest(
    val playerIds: List<String>,
    val holeCount: Int,
    val startHole: Int? = null,
)

data class SaveWolfHoleRequest(
    val revision: Int,
    val mode: String?,
    val partnerId: String?,
)

data class LinkWolfPlayerRequest(
    val revision: Int,
    val scorecardName: String?,
)

enum class WolfHoleSpan {
    FRONT_9,
    BACK_9,
    ALL_18,
    ;

    val title: String
        get() = when (this) {
            FRONT_9 -> "Front 9"
            BACK_9 -> "Back 9"
            ALL_18 -> "All 18"
        }

    val holeCount: Int get() = if (this == ALL_18) 18 else 9
    val startHole: Int get() = if (this == BACK_9) 10 else 1
    val holesText: String
        get() = when (this) {
            FRONT_9 -> "Holes 1–9"
            BACK_9 -> "Holes 10–18"
            ALL_18 -> "Holes 1–18"
        }

    companion object {
        fun defaultForRoundHoles(holesCount: Int?): WolfHoleSpan =
            if (holesCount == 9) FRONT_9 else ALL_18

        fun fromGame(game: WolfGame): String {
            if (game.holeCount == 18) return ALL_18.title
            return if (game.startHole == 10) BACK_9.title else FRONT_9.title
        }
    }
}

fun wolfPlayerDisplayName(playerId: String, game: WolfGame): String {
    val index = game.players.indexOfFirst { it.id == playerId }
    if (index < 0) return "Golfer"
    return "${index + 1}. ${game.players[index].name}"
}

fun wolfChoiceLabel(hole: WolfHole, game: WolfGame): String = when {
    hole.mode == "solo" -> "Solo Wolf"
    hole.partnerId != null -> "Partner: ${wolfPlayerDisplayName(hole.partnerId, game)}"
    else -> "Choose partner or solo"
}

fun wolfResultLabel(hole: WolfHole, game: WolfGame): String = when (hole.result) {
    "tie" -> "Tie · No points"
    "wolf" -> "Wolf side wins"
    "opponents" -> "Opponents win"
    else -> {
        val missing = hole.missingScores.orEmpty()
        if (missing.isNotEmpty()) {
            val names = game.players.filter { it.id in missing }.map { it.name }
            "Waiting for scores: ${names.joinToString(", ")}"
        } else {
            "Waiting for the Wolf's choice"
        }
    }
}
