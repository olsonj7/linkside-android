package com.linkside.app.data.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentScoresTest {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test
    fun scrambleRowsCollapseToOnePerTeam() {
        val participants = listOf(
            TournamentParticipant(id = "2", name = "B", status = "registered", teamId = "t1", teamName = "Bogeys"),
            TournamentParticipant(id = "1", name = "A", status = "checked_in", teamId = "t1", teamName = "Bogeys"),
            TournamentParticipant(id = "3", name = "C", status = "registered", teamId = "t2", teamName = "Pars"),
            TournamentParticipant(id = "4", name = "Solo", status = "registered"),
            TournamentParticipant(id = "5", name = "Wait", status = "waitlist", teamId = "t3", teamName = "Skip"),
        )
        val rows = tournamentScoreEntryRows("scramble", participants)
        assertEquals(listOf("Bogeys", "Pars", "Solo"), rows.map { it.label })
        assertEquals(listOf("1", "3", "4"), rows.map { it.participant.id })
    }

    @Test
    fun bestBallAndStrokeKeepIndividualRows() {
        val participants = listOf(
            TournamentParticipant(id = "2", name = "B", status = "registered", teamId = "t1", teamName = "Bogeys"),
            TournamentParticipant(id = "1", name = "A", status = "checked_in", teamId = "t1", teamName = "Bogeys"),
        )
        assertEquals(
            listOf("A", "B"),
            tournamentScoreEntryRows("best_ball", participants).map { it.label },
        )
        assertEquals(
            listOf("A", "B"),
            tournamentScoreEntryRows("stroke_play", participants).map { it.label },
        )
    }

    @Test
    fun findScorecardMatchesTeamOrParticipant() {
        val teamCard = TournamentScorecard(teamId = "t1", holes = listOf(ScorecardHole(1, score = 4)), total = 4)
        val soloCard = TournamentScorecard(participantId = "9", holes = listOf(ScorecardHole(2, score = 5)), total = 5)
        val teammate = TournamentParticipant(id = "1", name = "A", status = "registered", teamId = "t1")
        val solo = TournamentParticipant(id = "9", name = "Solo", status = "registered")
        assertEquals(teamCard, findTournamentScorecard("scramble", teammate, listOf(teamCard, soloCard)))
        assertEquals(soloCard, findTournamentScorecard("best_ball", solo, listOf(teamCard, soloCard)))
        assertNull(findTournamentScorecard("scramble", solo, listOf(teamCard)))
    }

    @Test
    fun upsertReplacesMatchingTeamOrParticipantCard() {
        val existing = listOf(
            TournamentScorecard(teamId = "t1", total = 10, holes = listOf(ScorecardHole(1, score = 4))),
            TournamentScorecard(participantId = "9", total = 5, holes = listOf(ScorecardHole(1, score = 5))),
        )
        val savedTeam = TournamentScorecard(teamId = "t1", total = 8, holes = listOf(ScorecardHole(1, score = 3), ScorecardHole(2, score = 5)))
        val afterTeam = upsertTournamentScorecard(existing, savedTeam)
        assertEquals(2, afterTeam.size)
        assertEquals(8, afterTeam.first { it.teamId == "t1" }.total)

        val savedSolo = TournamentScorecard(participantId = "9", total = 6, holes = listOf(ScorecardHole(1, score = 6)))
        val afterSolo = upsertTournamentScorecard(afterTeam, savedSolo)
        assertEquals(6, afterSolo.first { it.participantId == "9" }.total)
    }

    @Test
    fun scorecardDecodesStableParticipantIdentity() {
        val json = """{"participantId":"12","holes":[{"hole":9,"score":4}],"front9":4,"back9":null,"total":4}"""
        val card = moshi.adapter(TournamentScorecard::class.java).fromJson(json)!!
        assertEquals("12", card.participantId)
        assertEquals(9, card.holes.first().hole)
        assertEquals(4, card.total)
        assertNull(card.back9)
    }

    @Test
    fun leaderboardDecodesParticipantScoresAndHoles() {
        val json = """
        {
          "ok": true,
          "tournament": {
            "id": "1", "name": "Open", "date": 1760000000000,
            "courseName": "Course", "format": "stroke_play", "handicapFormat": "none",
            "creatorId": "host", "status": "open", "createdAt": 1760000000000
          },
          "entries": [
            {"participantId": 10, "name": "Alex", "groupName": null, "teamName": null,
             "score": 8, "holesPlayed": 2, "holes": [
                {"hole": 1, "score": 3, "par": null}, {"hole": 2, "score": 5, "par": null}
             ]}
          ]
        }
        """.trimIndent()
        val leaderboard = moshi.adapter(TournamentLeaderboardResponse::class.java).fromJson(json)!!
        assertTrue(leaderboard.ok)
        assertEquals(10L, leaderboard.entries.first().participantId)
        assertEquals(8, leaderboard.entries.first().score)
        assertEquals(listOf(3, 5), leaderboard.entries.first().holes.map { it.score })
    }
}
