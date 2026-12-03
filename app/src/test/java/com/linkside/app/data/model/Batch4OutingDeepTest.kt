package com.linkside.app.data.model

import com.linkside.app.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class Batch4OutingDeepTest {

    @Test
    fun rosterSplitsInMaybeOutWaitlistAndConfirmedCount() {
        val outing = TestFixtures.outing(
            lastSlot = Instant.now(),
            roster = listOf(
                OutingRosterEntry(name = "In1", status = "yes", userId = "a"),
                OutingRosterEntry(name = "In2", status = "yes", userId = "b"),
                OutingRosterEntry(name = "Maybe", status = "maybe", userId = "c"),
                OutingRosterEntry(name = "Out", status = "no", userId = "d"),
                OutingRosterEntry(name = "Wait", status = "yes", waitlisted = true, userId = "e"),
            ),
        )
        assertEquals(3, outing.confirmedCount)
        assertEquals(1, outing.waitlist.size)
        assertEquals(1, outing.maybeGolfers.size)
        assertEquals(1, outing.outGolfers.size)
        assertEquals("Member-Guest", outing.displayTitle)
    }

    @Test
    fun slotIsFullAtFourGolfers() {
        val open = OutingSlot(id = "s", date = Instant.now().toString(), golfers = emptyList())
        assertEquals(4, open.openSpots)
        assertFalse(open.isFull)
        val full = open.copy(
            golfers = List(4) { OutingGolfer(name = "G$it", userId = "$it") },
        )
        assertTrue(full.isFull)
        assertEquals(0, full.openSpots)
        assertEquals("Tee 1 · TBD", OutingSlot(id = "s", slotIndex = 0, date = "not-a-date").title())
    }

    @Test
    fun myRosterEntryMatchesPhoneOrUserId() {
        val roster = listOf(
            OutingRosterEntry(name = "Pat", phone = "+15551234567", userId = "u1", status = "yes"),
        )
        val outing = TestFixtures.outing(Instant.now(), roster)
        assertEquals("yes", outing.myRosterEntry(TestFixtures.user)?.status)
        assertTrue(outing.isHost(TestFixtures.user.copy(id = "host")))
        assertFalse(outing.isHost(TestFixtures.user))
        assertNull(outing.myRosterEntry(TestFixtures.user.copy(id = "x", phone = "+1999")))
    }

    @Test
    fun finishedOutingLeavesHomeAfterFiveHours() {
        val now = Instant.parse("2026-07-04T18:00:00Z")
        assertFalse(TestFixtures.outing(now.minusSeconds(4 * 3600)).isPast(now))
        assertTrue(TestFixtures.outing(now.minusSeconds(6 * 3600)).isPast(now))
    }

    @Test
    fun tabsDoNotIncludeGolfers() {
        val labels = com.linkside.app.ui.navigation.MainTab.entries.map { it.label }
        assertEquals(listOf("Home", "Simulators", "Trips", "Tourneys", "Profile"), labels)
        assertFalse(labels.contains("Golfers"))
    }
}
