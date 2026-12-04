package com.linkside.app.data.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ParseTournamentDetailTest {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test
    fun parsesRealDevTournament6Payload() {
        val json = """
        {
            "ok": true,
            "tournament": {
                "id": "6",
                "name": "E2E Full Flow Tourney",
                "date": 1798230420801,
                "startTime": null,
                "courseName": "Pebble Beach Golf Links",
                "courseId": null,
                "format": "stroke_play",
                "handicapFormat": "none",
                "maxPlayers": 16,
                "startingHoles": 18,
                "entryFee": null,
                "paymentMode": "linkside",
                "creatorId": "334baa8a-7d5a-4959-b3de-32788e13a2bd",
                "notes": null,
                "silentAuctionUrl": null,
                "status": "open",
                "hostPlan": "free",
                "setupPaid": false,
                "setupFeeCents": null,
                "createdAt": 1796416021236,
                "filledSpots": 1
            },
            "participants": [
                {
                    "id": "341",
                    "tournamentId": "6",
                    "userId": "a3f923b1-2d84-4303-8e9a-d7745a3fa6f4",
                    "phone": "+15551231234",
                    "email": null,
                    "name": "Test User",
                    "status": "registered",
                    "handicap": null,
                    "tee": null,
                    "registeredAt": 1796416033363,
                    "productId": null,
                    "addonProductIds": [],
                    "paymentStatus": "pending",
                    "paidOnline": false,
                    "teamId": null,
                    "teamName": null,
                    "groupName": null,
                    "cartNumber": null,
                    "startingHole": null
                }
            ]
        }
        """.trimIndent()
        val adapter = moshi.adapter(TournamentDetailResponse::class.java)
        val parsed = adapter.fromJson(json)
        assertNotNull(parsed)
        assertEquals(true, parsed!!.ok)
        assertEquals("6", parsed.tournament!!.id)
        assertEquals(1, parsed.participants.size)
        assertEquals("Test User", parsed.participants[0].name)
        assertEquals("registered", parsed.participants[0].status)
    }
}
