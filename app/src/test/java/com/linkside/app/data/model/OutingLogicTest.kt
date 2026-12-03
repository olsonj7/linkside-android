package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class OutingLogicTest {
    private fun outing(
        lastSlot: Instant,
        name: String? = "Member-Guest",
        creatorId: String = "host",
        roster: List<OutingRosterEntry> = emptyList(),
    ): Outing {
        val iso = DateTimeFormatter.ISO_INSTANT
        return Outing(
            id = "o1",
            creatorId = creatorId,
            courseName = "Pebble Beach",
            date = iso.format(lastSlot),
            name = name,
            teeTimeCount = 1,
            golfersNeeded = 4,
            slots = listOf(
                OutingSlot(
                    id = "slot1",
                    slotIndex = 0,
                    date = iso.format(lastSlot),
                    golfers = emptyList(),
                ),
            ),
            roster = roster,
        )
    }

    @Test
    fun displayTitleFallsBackToCourse() {
        val named = outing(Instant.now(), name = "Member-Guest")
        assertEquals("Member-Guest", named.displayTitle)
        val unnamed = outing(Instant.now(), name = "  ")
        assertEquals("Pebble Beach", unnamed.displayTitle)
    }

    @Test
    fun isPast_fiveHoursAfterLastSlot() {
        val now = Instant.parse("2026-07-04T18:00:00Z")
        val stillLive = outing(now.minusSeconds(4 * 3600))
        val finished = outing(now.minusSeconds(6 * 3600))
        assertFalse(stillLive.isPast(now))
        assertTrue(finished.isPast(now))
    }

    @Test
    fun golfTripHasEnded_usesStartOfDay() {
        val zone = ZoneId.systemDefault()
        val todayStart = java.time.LocalDate.of(2026, 7, 4).atStartOfDay(zone).toInstant()
        val yesterday = todayStart.minusSeconds(12 * 3600)
        val ended = GolfTrip(
            id = "t1",
            name = "Pebble",
            location = "CA",
            startDate = yesterday.minusSeconds(2 * 86400).toEpochMilli().toDouble(),
            endDate = yesterday.toEpochMilli().toDouble(),
            golfersNeeded = 8,
            creatorId = "host",
        )
        assertTrue(ended.hasEnded(todayStart.plusSeconds(3600)))
        val ongoing = ended.copy(
            endDate = todayStart.plusSeconds(10 * 3600).toEpochMilli().toDouble(),
        )
        assertFalse(ongoing.hasEnded(todayStart.plusSeconds(3600)))
    }

    @Test
    fun golfTripMatchesListFilter() {
        val zone = ZoneId.systemDefault()
        val today = java.time.LocalDate.of(2026, 7, 4).atStartOfDay(zone).toInstant()
        val user = User(id = "u1", phone = "+15555550100", firstName = "Pat", lastName = "Golfer")
        val upcoming = GolfTrip(
            id = "t1",
            name = "Pebble",
            location = "CA",
            startDate = today.plusSeconds(86400).toEpochMilli().toDouble(),
            endDate = today.plusSeconds(3 * 86400).toEpochMilli().toDouble(),
            golfersNeeded = 8,
            creatorId = "host",
            invites = listOf(
                Invite(phone = "+15555550100", name = "Pat", status = "yes", userId = "u1"),
            ),
        )
        val past = upcoming.copy(
            id = "t2",
            startDate = today.minusSeconds(5 * 86400).toEpochMilli().toDouble(),
            endDate = today.minusSeconds(2 * 86400).toEpochMilli().toDouble(),
        )
        val declined = upcoming.copy(
            id = "t3",
            invites = listOf(
                Invite(phone = "+15555550100", name = "Pat", status = "no", userId = "u1"),
            ),
        )
        assertTrue(upcoming.matchesListFilter(TripListFilter.Upcoming, user, today))
        assertFalse(upcoming.matchesListFilter(TripListFilter.Past, user, today))
        assertFalse(upcoming.matchesListFilter(TripListFilter.Declined, user, today))
        assertTrue(past.matchesListFilter(TripListFilter.Past, user, today))
        assertFalse(past.matchesListFilter(TripListFilter.Upcoming, user, today))
        assertTrue(declined.matchesListFilter(TripListFilter.Declined, user, today))
        assertFalse(declined.matchesListFilter(TripListFilter.Upcoming, user, today))
    }
}
