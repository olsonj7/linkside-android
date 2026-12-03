package com.linkside.app.data.model

import com.linkside.app.ui.profile.handicapLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Batch2ScoringStatsTest {

    private fun holes(scores: List<Int>, par: Int = 4) =
        scores.mapIndexed { i, s -> ScorecardHole(hole = i + 1, score = s, par = par) }

    private fun card(
        id: String,
        name: String,
        scores: List<Int>,
        total: Int? = scores.sum(),
        front9: Int? = null,
        back9: Int? = null,
        source: String? = "manual",
    ) = TeeTimeScorecard(
        id = id,
        teeTimeId = "tt",
        uploadedBy = "u",
        playerName = name,
        holes = holes(scores),
        front9 = front9,
        back9 = back9,
        total = total,
        source = source,
    )

    @Test
    fun shareEntryCountsBirdiesEaglesAndToPar() {
        val entry = ScorecardShareEntry.from(
            card("1", "Ann", listOf(3, 2, 4, 5), total = 14),
        )
        assertEquals("Ann", entry.name)
        assertEquals(14, entry.total)
        assertEquals(1, entry.birdies)
        assertEquals(1, entry.eaglesOrBetter)
        assertEquals(-2, entry.toPar)
        assertTrue(entry.isComplete)
    }

    @Test
    fun rankedSharePrefersCompleteCardsThenLowestTotal() {
        val ranked = ScorecardShareEntry.rankedFrom(
            listOf(
                card("1", "Slow", listOf(5, 5), total = 10),
                card("2", "Fast", listOf(4, 3), total = 7),
                card("3", "_specs_", listOf(4), total = 0),
                card("4", "Partial", listOf(4), total = null),
            ),
        )
        assertEquals(listOf("Fast", "Slow"), ranked.map { it.name })
    }

    @Test
    fun totalOverrideBeatsHoleSumOnLeaderboard() {
        val rows = ScoringEngine.leaderboard(
            scorecards = listOf(card("1", "Ann", listOf(4, 4, 4), total = 70)),
            playFormat = PlayFormat.STROKE_PLAY.raw,
            holes = 3,
        )
        assertEquals(70, rows.single().total)
    }

    @Test
    fun bestBallUsesTeamBestPerHole() {
        val rows = ScoringEngine.leaderboard(
            scorecards = listOf(
                card("1", "A", listOf(5, 3, 6)),
                card("2", "B", listOf(4, 5, 4)),
            ),
            playFormat = PlayFormat.BEST_BALL.raw,
            holes = 3,
            teamName = "Birdies",
        )
        assertEquals(1, rows.size)
        assertEquals("Birdies", rows[0].name)
        assertEquals(11, rows[0].total)
        assertEquals("-1", rows[0].toParLabel)
    }

    @Test
    fun toParLabelFormats() {
        assertEquals("E", ScoreboardRow("1", "A", 72, 18, toPar = 0).toParLabel)
        assertEquals("+3", ScoreboardRow("1", "A", 75, 18, toPar = 3).toParLabel)
        assertEquals("-2", ScoreboardRow("1", "A", 70, 18, toPar = -2).toParLabel)
        assertEquals("E", GolfStats.toParLabel(0))
        assertEquals("+4", GolfStats.toParLabel(4))
        assertEquals("-1", GolfStats.toParLabel(-1))
    }

    @Test
    fun handicapProgressNeedsThreeRounds() {
        assertEquals(
            "3 more 18-hole rounds to unlock your handicap",
            GolfStats(handicapRoundsUsed = 0).handicapProgressText,
        )
        assertEquals(
            "1 more 18-hole round to unlock your handicap",
            GolfStats(handicapRoundsUsed = 2).handicapProgressText,
        )
        assertNull(GolfStats(handicapIndex = 12.4, handicapRoundsUsed = 8).handicapProgressText)
        assertFalse(GolfStats().hasRounds)
        assertTrue(GolfStats(roundsPlayed = 1).hasRounds)
    }

    @Test
    fun handicapLabelFormatsScratchPlusAndTenths() {
        assertEquals("Scratch", handicapLabel(0.0))
        assertEquals("+2", handicapLabel(-2.0))
        assertEquals("8", handicapLabel(8.0))
        assertEquals("12.4", handicapLabel(12.4))
    }

    @Test
    fun scanDraftCarriesIllegibleHoles() {
        val draft = ScorecardPlayerDraft(
            playerName = "Pat",
            holes = holes(listOf(4, 5)),
            total = 9,
            illegibleHoles = listOf(3),
        )
        assertEquals(listOf(3), draft.illegibleHoles)
        assertEquals(9, draft.total)
    }
}
