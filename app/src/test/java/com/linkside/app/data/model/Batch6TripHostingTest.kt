package com.linkside.app.data.model

import com.linkside.app.TestFixtures
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.components.Tier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class Batch6TripHostingTest {

    @Test
    fun upcomingPastDeclinedFilters() {
        val now = Instant.parse("2026-07-04T12:00:00Z")
        val user = TestFixtures.user
        val upcoming = TestFixtures.trip(
            id = "u",
            start = now.plusSeconds(86400),
            end = now.plusSeconds(3 * 86400),
            status = "yes",
        )
        val past = TestFixtures.trip(
            id = "p",
            start = now.minusSeconds(5 * 86400),
            end = now.minusSeconds(2 * 86400),
            status = "yes",
        )
        val declined = TestFixtures.trip(
            id = "d",
            start = now.plusSeconds(86400),
            end = now.plusSeconds(3 * 86400),
            status = "no",
        )
        assertTrue(upcoming.matchesListFilter(TripListFilter.Upcoming, user, now))
        assertTrue(past.matchesListFilter(TripListFilter.Past, user, now))
        assertTrue(declined.matchesListFilter(TripListFilter.Declined, user, now))
        assertFalse(declined.matchesListFilter(TripListFilter.Upcoming, user, now))
        assertFalse(upcoming.matchesListFilter(TripListFilter.Past, user, now))
    }

    @Test
    fun hostVsInviteeAndFullRoster() {
        val host = TestFixtures.trip(creatorId = TestFixtures.user.id)
        assertTrue(host.isHost(TestFixtures.user))
        assertFalse(TestFixtures.trip(creatorId = "other").isHost(TestFixtures.user))
        val almostFull = TestFixtures.trip().copy(
            golfersNeeded = 1,
            invites = listOf(
                Invite(name = "Pat", status = "yes", userId = TestFixtures.user.id, phone = TestFixtures.user.phone),
            ),
        )
        assertTrue(almostFull.isFull)
    }

    @Test
    fun silverGatePassesWhileSubscriptionsAreOff() {
        val bronze = TestFixtures.user.copy(tier = "bronze")
        assertTrue(bronze.hasTier(Tier.Silver))
        assertTrue(bronze.hasTier(Tier.Gold))
        assertTrue(bronze.isSilver)
        assertTrue(bronze.isGold)
    }

    @Test
    fun venmoHandleIsOptionalOnTrip() {
        val withVenmo = TestFixtures.trip().copy(venmoHandle = "pat-golf")
        assertEquals("pat-golf", withVenmo.venmoHandle)
        assertEquals(null, TestFixtures.trip().venmoHandle)
    }

    @Test
    fun paymentIntentRequestCarriesKind() {
        val deposit = TripPaymentIntentRequest(kind = "deposit")
        val balance = TripPaymentIntentRequest(kind = "balance")
        assertEquals("deposit", deposit.kind)
        assertEquals("balance", balance.kind)
    }
}
