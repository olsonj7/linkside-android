package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpoLogicTest {

    @Test
    fun friendsStillNeeded_clampsAtZero() {
        assertEquals(3, expoFriendsStillNeeded(0))
        assertEquals(1, expoFriendsStillNeeded(2))
        assertEquals(0, expoFriendsStillNeeded(3))
        assertEquals(0, expoFriendsStillNeeded(8))
    }

    @Test
    fun joinResponse_defaultsJoinedWhenOmitted() {
        val status = ExpoJoinResponse(ok = true, joined = null, inviteCount = 1).toStatus()
        assertTrue(status.joined)
        assertEquals(1, status.inviteCount)
    }

    @Test
    fun statusResponse_mapsFields() {
        val status = ExpoStatusResponse(
            joined = true,
            qualified = true,
            inviteCount = 3,
            spinToken = "SPIN1",
            spinUsed = false,
        ).toStatus()
        assertTrue(status.qualified)
        assertEquals("SPIN1", status.spinToken)
    }
}
