package com.linkside.app.data.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WolfLogicTest {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test
    fun holeSpanDefaultsAndLabels() {
        assertEquals(WolfHoleSpan.FRONT_9, WolfHoleSpan.defaultForRoundHoles(9))
        assertEquals(WolfHoleSpan.ALL_18, WolfHoleSpan.defaultForRoundHoles(18))
        assertEquals(10, WolfHoleSpan.BACK_9.startHole)
        assertEquals(9, WolfHoleSpan.BACK_9.holeCount)
        assertEquals("Holes 10–18", WolfHoleSpan.BACK_9.holesText)
    }

    @Test
    fun spanTitleFromGame() {
        val front = WolfGame(id = "g", teeTimeId = "1", holeCount = 9, startHole = 1, revision = 1)
        val back = WolfGame(id = "g", teeTimeId = "1", holeCount = 9, startHole = 10, revision = 1)
        val all = WolfGame(id = "g", teeTimeId = "1", holeCount = 18, startHole = 1, revision = 1)
        assertEquals("Front 9", WolfHoleSpan.fromGame(front))
        assertEquals("Back 9", WolfHoleSpan.fromGame(back))
        assertEquals("All 18", WolfHoleSpan.fromGame(all))
    }

    @Test
    fun choiceAndResultLabelsMatchIosCopy() {
        val players = listOf(
            WolfPlayer(id = "a", name = "Ada"),
            WolfPlayer(id = "b", name = "Bo"),
            WolfPlayer(id = "c", name = "Cy"),
            WolfPlayer(id = "d", name = "Di"),
        )
        val game = WolfGame(
            id = "g",
            teeTimeId = "1",
            holeCount = 9,
            revision = 2,
            players = players,
            totals = mapOf("a" to 1),
        )
        assertEquals("1. Ada", wolfPlayerDisplayName("a", game))
        assertEquals(
            "Solo Wolf",
            wolfChoiceLabel(WolfHole(number = 1, wolfId = "a", mode = "solo"), game),
        )
        assertEquals(
            "Partner: 2. Bo",
            wolfChoiceLabel(WolfHole(number = 1, wolfId = "a", mode = "partner", partnerId = "b"), game),
        )
        assertEquals(
            "Choose partner or solo",
            wolfChoiceLabel(WolfHole(number = 1, wolfId = "a"), game),
        )
        assertEquals("Tie · No points", wolfResultLabel(WolfHole(number = 1, wolfId = "a", result = "tie"), game))
        assertEquals("Wolf side wins", wolfResultLabel(WolfHole(number = 1, wolfId = "a", result = "wolf"), game))
        assertEquals("Opponents win", wolfResultLabel(WolfHole(number = 1, wolfId = "a", result = "opponents"), game))
        assertEquals(
            "Waiting for scores: Bo, Cy",
            wolfResultLabel(
                WolfHole(number = 1, wolfId = "a", result = "pending", missingScores = listOf("b", "c")),
                game,
            ),
        )
        assertEquals(
            "Waiting for the Wolf's choice",
            wolfResultLabel(WolfHole(number = 1, wolfId = "a", result = "pending"), game),
        )
    }

    @Test
    fun decodesGameWithScoreMaps() {
        val json = """
        {
          "ok": true,
          "canManage": true,
          "candidates": [],
          "game": {
            "id": "wg1",
            "teeTimeId": "42",
            "holeCount": 9,
            "startHole": 10,
            "revision": 3,
            "players": [
              {"id":"p1","name":"Ada","scorecardName":"Ada","linkedManually":false},
              {"id":"p2","name":"Bo","scorecardName":null,"linkedManually":true}
            ],
            "scorecardNames": ["Ada", "Bo"],
            "holes": [{
              "number": 10,
              "wolfId": "p1",
              "mode": "solo",
              "partnerId": null,
              "scores": {"p1": 4, "p2": 5},
              "missingScores": [],
              "result": "wolf",
              "points": {"p1": 3, "p2": 0}
            }],
            "totals": {"p1": 3, "p2": 0},
            "completedHoles": 1
          }
        }
        """.trimIndent()
        val response = moshi.adapter(WolfGameResponse::class.java).fromJson(json)!!
        assertTrue(response.canManage == true)
        val game = response.game!!
        assertEquals(10, game.startHole)
        assertEquals(3, game.totals["p1"])
        assertEquals(4, game.holes.first().scores["p1"])
        assertEquals(3, game.holes.first().points["p1"])
        assertNull(game.players[1].scorecardName)
        assertEquals(true, game.players[1].linkedManually)
        assertEquals("Back 9", WolfHoleSpan.fromGame(game))
    }

    @Test
    fun decodesLinkedByKey() {
        val json = """
        {
          "ok": true,
          "game": {
            "id": "wg1",
            "teeTimeId": "42",
            "holeCount": 9,
            "startHole": 10,
            "revision": 1,
            "players": [
              {"id":"p1","name":"Mike Smith","scorecardName":"Mikey","linkedManually":false,"linkedByKey":true}
            ],
            "holes": [],
            "totals": {},
            "completedHoles": 0
          }
        }
        """.trimIndent()
        val response = moshi.adapter(WolfGameResponse::class.java).fromJson(json)!!
        assertEquals(true, response.game!!.players[0].linkedByKey)
        assertEquals("Mikey", response.game!!.players[0].scorecardName)
    }
}
