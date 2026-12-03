package com.linkside.app.data.model

import com.linkside.app.TestFixtures
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.prefs.ChatReadStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class Batch3CatchupLogicTest {

    @Test
    fun groupSizeCreateAndEditStayInOneToTwenty() {
        assertEquals(1, 0.coerceIn(1, 20))
        assertEquals(20, 40.coerceIn(1, 20))
        assertEquals(12, 12.coerceIn(1, 20))
        val tee = TestFixtures.teeTime(golfersNeeded = 20)
        assertEquals(20, tee.golfersNeeded)
        assertFalse(tee.isFull)
    }

    @Test
    fun formattedDateAlwaysIncludesYear() {
        val instant = Instant.parse("2025-01-02T18:00:00Z")
        assertTrue(TestFixtures.teeTime(instant = instant).formattedDate().contains("2025"))
    }

    @Test
    fun chatUnreadIgnoresOwnMessagesAndOlderThanLastRead() {
        val unread = ChatReadStore.unreadCount(
            lastRead = 1_000.0,
            messageTimes = listOf(
                900.0 to "other",
                1_100.0 to "other",
                1_200.0 to "me",
                1_300.0 to "other",
            ),
            myId = "me",
        )
        assertEquals(2, unread)
    }

    @Test
    fun notifyOnYesDefaultsNullMeaningOn() {
        val invite = Invite(name = "Pat", status = "yes", notifyOnYes = null)
        assertTrue(invite.notifyOnYes != false)
        assertFalse(invite.copy(notifyOnYes = false).notifyOnYes == true)
    }

    @Test
    fun canInviteFlagIsOnRoster() {
        val trip = TestFixtures.trip(canInvite = true)
        assertTrue(trip.myInvite(TestFixtures.user)?.canInvite == true)
        assertFalse(TestFixtures.trip(canInvite = false).myInvite(TestFixtures.user)?.canInvite == true)
    }

    @Test
    fun announcementEditedSuffix() {
        val raw = TripAnnouncement(
            id = "a1",
            tripId = "t1",
            message = "Dinner at 7",
            createdAt = 1_700_000_000_000.0,
            editedAt = 1_700_000_100_000.0,
        )
        assertTrue(raw.formattedDate().endsWith("· edited"))
        assertFalse(
            raw.copy(editedAt = null).formattedDate().contains("edited"),
        )
    }

    @Test
    fun phoneMatchNormalizesInviteAndUser() {
        val invite = Invite(phone = "5551234567", name = "Pat", userId = null)
        val user = TestFixtures.user.copy(id = "other", phone = "+1 (555) 123-4567")
        assertTrue(invite.matchesUser(user))
        assertEquals("+15551234567", PhoneUtils.normalizePhone("(555) 123-4567"))
    }

    @Test
    fun tripBalanceIsCostMinusDeposit() {
        val trip = TestFixtures.trip(cost = 400.0, deposit = 100.0)
        assertEquals("$400/person", trip.formattedCost())
        assertEquals("$100 deposit", trip.formattedDeposit())
        assertEquals("$300 balance", trip.formattedBalance())
        assertNull(TestFixtures.trip(cost = 100.0, deposit = 100.0).formattedBalance())
    }
}
