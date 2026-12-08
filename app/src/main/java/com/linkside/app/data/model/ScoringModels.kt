package com.linkside.app.data.model

data class ManualScorecardRequest(
    val playerName: String,
    val holes: List<ScorecardHole>,
    val front9: Int,
    val back9: Int,
    val total: Int,
    val courseRating: Double? = null,
    val courseSlope: Double? = null,
)

data class ScorecardResponse(
    val ok: Boolean,
    val scorecard: TeeTimeScorecard? = null,
    val error: String? = null,
)

data class ScorecardBatchRequest(
    val players: List<ScorecardPlayerDraft>,
)

data class ScorecardBatchResponse(
    val ok: Boolean,
    val scorecards: List<TeeTimeScorecard> = emptyList(),
    val error: String? = null,
)

data class ScorecardScanRequest(
    val imageBase64: String,
    val mediaType: String = "image/jpeg",
)

data class ScorecardScanResponse(
    val ok: Boolean,
    val players: List<ScorecardPlayerDraft> = emptyList(),
    val error: String? = null,
)

data class ScorecardPlayerDraft(
    val playerName: String = "",
    val holes: List<ScorecardHole> = emptyList(),
    val front9: Int? = null,
    val back9: Int? = null,
    val total: Int? = null,
    val illegibleHoles: List<Int> = emptyList(),
)

data class ScorecardSpecsResponse(
    val ok: Boolean,
    val specs: ScorecardSpecs? = null,
    val error: String? = null,
)

data class ScorecardSpecs(
    val holes: List<ScorecardHole> = emptyList(),
    val courseRating: Double? = null,
    val courseSlope: Double? = null,
    val coursePar: Int? = null,
)

data class CourseSpecCandidate(
    val id: String,
    val label: String,
    val holeCount: Int? = null,
)

data class CourseSpecsCheck(
    val ok: Boolean = false,
    val available: Boolean = false,
    val specs: ScorecardSpecs? = null,
    val guidance: String? = null,
    val courseCandidates: List<CourseSpecCandidate>? = null,
    val teeCandidates: List<CourseSpecCandidate>? = null,
)

data class CourseTeeCandidatesResponse(
    val ok: Boolean,
    val teeCandidates: List<CourseSpecCandidate> = emptyList(),
    val error: String? = null,
)

data class SelectCourseSpecsRequest(
    val courseId: String? = null,
    val courseName: String,
    val externalId: String,
)

data class RecapResponse(
    val ok: Boolean,
    val recap: String? = null,
    val error: String? = null,
)

data class GolfStats(
    val ok: Boolean = true,
    val handicapIndex: Double? = null,
    val handicapRoundsUsed: Int = 0,
    val roundsPlayed: Int = 0,
    val roundsThisYear: Int = 0,
    val holesPlayed: Int = 0,
    val holesThisYear: Int = 0,
    val eagles: Int = 0,
    val birdies: Int = 0,
    val pars: Int = 0,
    val bogeys: Int = 0,
    val doubles: Int = 0,
    val triplePlus: Int = 0,
    val avgScore: Int? = null,
    val bestScore: Int? = null,
    val avgToPar: Int? = null,
    val totalYards: Int = 0,
    val yardsThisYear: Int = 0,
    val par3Avg: Double? = null,
    val par4Avg: Double? = null,
    val par5Avg: Double? = null,
    val front9Avg: Int? = null,
    val back9Avg: Int? = null,
    val bestNine: Int? = null,
    val longestParStreak: Int = 0,
    val mostBirdiesInRound: Int = 0,
    val mostPlayedCourse: MostPlayedCourse? = null,
    val roundsByMonth: List<MonthCount> = emptyList(),
) {
    val hasRounds: Boolean get() = roundsPlayed > 0

    companion object {
        fun toParLabel(v: Int): String = when {
            v == 0 -> "E"
            v > 0 -> "+$v"
            else -> "$v"
        }
    }

    val handicapProgressText: String?
        get() {
            if (handicapIndex != null) return null
            val need = (3 - handicapRoundsUsed).coerceAtLeast(0)
            return if (need > 0) {
                "$need more 18-hole round${if (need == 1) "" else "s"} to unlock your handicap"
            } else {
                null
            }
        }
}

data class MostPlayedCourse(
    val name: String,
    val rounds: Int,
)

data class MonthCount(
    val label: String,
    val count: Int,
)

data class HandicapsResponse(
    val ok: Boolean,
    val handicaps: Map<String, Double> = emptyMap(),
    val error: String? = null,
)

/** Host-entered tournament scorecard (GET/PUT /tournaments/:id/scorecards). API uses camelCase. */
data class TournamentScorecard(
    val participantId: String? = null,
    val teamId: String? = null,
    val holes: List<ScorecardHole> = emptyList(),
    val front9: Int? = null,
    val back9: Int? = null,
    val total: Int = 0,
)

data class TournamentScorecardsResponse(
    val ok: Boolean = true,
    val scorecards: List<TournamentScorecard> = emptyList(),
    val error: String? = null,
)

data class TournamentScorecardResponse(
    val ok: Boolean = true,
    val scorecard: TournamentScorecard? = null,
    val error: String? = null,
)

data class SaveTournamentScorecardRequest(
    val holes: List<ScorecardHole>,
)

data class TournamentLeaderboardEntry(
    val participantId: Long? = null,
    val name: String = "",
    val groupName: String? = null,
    val teamId: String? = null,
    val teamName: String? = null,
    val score: Int? = null,
    val holesPlayed: Int = 0,
    val holes: List<ScorecardHole> = emptyList(),
)

data class TournamentLeaderboardResponse(
    val ok: Boolean = true,
    val tournament: Tournament? = null,
    val entries: List<TournamentLeaderboardEntry> = emptyList(),
    val error: String? = null,
)
