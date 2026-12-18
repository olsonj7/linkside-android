package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GolferKeyTest {
    @Test
    fun inviteGolferKeyPrefersUserId() {
        val invite = Invite(
            name = "Mike Smith",
            phone = "+15551208001",
            userId = "abc-123",
        )
        assertEquals("user:abc-123", invite.golferKey)
    }

    @Test
    fun inviteGolferKeyFallsBackToNormalizedPhone() {
        val invite = Invite(name = "Mike", phone = "5551208001")
        assertEquals("phone:+15551208001", invite.golferKey)
    }

    @Test
    fun inviteGolferKeyNullWithoutIdentity() {
        assertNull(Invite(name = "Guest").golferKey)
    }

    @Test
    fun toScorecardGolfersDedupesByKey() {
        val invites = listOf(
            Invite(name = "Ada", phone = "+15551111111", userId = "u1"),
            Invite(name = "Ada Dup", phone = "+15552222222", userId = "u1"),
            Invite(name = "Bo", phone = "5553333333"),
        )
        val golfers = invites.toScorecardGolfers()
        assertEquals(2, golfers.size)
        assertEquals("user:u1", golfers[0].key)
        assertEquals("Ada", golfers[0].name)
        assertEquals("phone:+15553333333", golfers[1].key)
    }

    @Test
    fun prefillExactNameMatch() {
        val golfers = listOf(
            ScorecardGolfer("phone:+1a", "Mike Smith"),
            ScorecardGolfer("phone:+1b", "Sam One"),
        )
        val drafts = listOf(ScorecardPlayerDraft(playerName = "Mike Smith", total = 72))
        val result = prefillScanDraftGolferKeys(drafts, golfers)
        assertEquals("phone:+1a", result[0].golferKey)
    }

    @Test
    fun prefillFirstNameWhenUnique() {
        val golfers = listOf(
            ScorecardGolfer("phone:+1a", "Mike Smith"),
            ScorecardGolfer("phone:+1b", "Sam One"),
        )
        val drafts = listOf(ScorecardPlayerDraft(playerName = "Mikey", total = 70))
        // "Mikey" first name doesn't match "Mike" — leave unset
        assertNull(prefillScanDraftGolferKeys(drafts, golfers)[0].golferKey)

        val jeff = listOf(ScorecardGolfer("user:1", "Jeff Olson"))
        val card = listOf(ScorecardPlayerDraft(playerName = "Jeff", total = 71))
        assertEquals("user:1", prefillScanDraftGolferKeys(card, jeff)[0].golferKey)
    }

    @Test
    fun prefillAmbiguousFirstNameLeftUnset() {
        val golfers = listOf(
            ScorecardGolfer("phone:+1a", "Sam One"),
            ScorecardGolfer("phone:+1b", "Sam Two"),
        )
        val drafts = listOf(ScorecardPlayerDraft(playerName = "Sam", total = 70))
        assertNull(prefillScanDraftGolferKeys(drafts, golfers)[0].golferKey)
    }

    @Test
    fun prefillDoesNotAssignSameKeyTwice() {
        val golfers = listOf(ScorecardGolfer("phone:+1a", "Mike Smith"))
        val drafts = listOf(
            ScorecardPlayerDraft(playerName = "Mike Smith", total = 70),
            ScorecardPlayerDraft(playerName = "Mike Smith", total = 71),
        )
        val result = prefillScanDraftGolferKeys(drafts, golfers)
        assertTrue(result.all { it.golferKey == null })
    }
}
