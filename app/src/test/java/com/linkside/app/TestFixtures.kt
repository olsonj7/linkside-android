package com.linkside.app

import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.Invite
import com.linkside.app.data.model.Outing
import com.linkside.app.data.model.OutingRosterEntry
import com.linkside.app.data.model.OutingSlot
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.User
import java.time.Instant
import java.time.format.DateTimeFormatter

object TestFixtures {
    val user = User(
        id = "u1",
        phone = "+15551234567",
        firstName = "Pat",
        lastName = "Golfer",
        email = "pat@example.com",
    )

    fun teeTime(
        id: String = "tt1",
        instant: Instant = Instant.now().plusSeconds(2 * 86400),
        status: String = "yes",
        tripId: String? = null,
        creatorId: String = "host",
        golfersNeeded: Int = 4,
        autopilotEnabled: Boolean = false,
    ): TeeTime = TeeTime(
        id = id,
        courseName = "Pebble Beach",
        date = DateTimeFormatter.ISO_INSTANT.format(instant),
        golfersNeeded = golfersNeeded,
        creatorId = creatorId,
        tripId = tripId,
        autopilotEnabled = autopilotEnabled,
        invites = listOf(
            Invite(
                phone = user.phone,
                name = "Pat Golfer",
                status = status,
                userId = user.id,
            ),
        ),
    )

    fun trip(
        id: String = "trip1",
        start: Instant = Instant.now().plusSeconds(86400),
        end: Instant = Instant.now().plusSeconds(3 * 86400),
        status: String = "yes",
        creatorId: String = "host",
        cost: Double? = 400.0,
        deposit: Double? = 100.0,
        canInvite: Boolean? = null,
    ): GolfTrip = GolfTrip(
        id = id,
        name = "Pebble Weekend",
        location = "Pebble Beach",
        startDate = start.toEpochMilli().toDouble(),
        endDate = end.toEpochMilli().toDouble(),
        golfersNeeded = 8,
        creatorId = creatorId,
        costPerPerson = cost,
        deposit = deposit,
        invites = listOf(
            Invite(
                phone = user.phone,
                name = "Pat Golfer",
                status = status,
                userId = user.id,
                canInvite = canInvite,
            ),
        ),
    )

    fun outing(
        lastSlot: Instant,
        roster: List<OutingRosterEntry> = emptyList(),
        name: String? = "Member-Guest",
    ): Outing = Outing(
        id = "o1",
        creatorId = "host",
        courseName = "Pebble Beach",
        date = DateTimeFormatter.ISO_INSTANT.format(lastSlot),
        name = name,
        teeTimeCount = 2,
        golfersNeeded = 8,
        slots = listOf(
            OutingSlot(
                id = "slot1",
                slotIndex = 0,
                date = DateTimeFormatter.ISO_INSTANT.format(lastSlot),
                golfers = emptyList(),
            ),
        ),
        roster = roster,
    )

    fun booking(
        id: String = "b1",
        status: String = "deposit_paid",
        signedAt: Double? = null,
    ): SimulatorBooking = SimulatorBooking(
        id = id,
        firstName = "Pat",
        lastName = "Golfer",
        status = status,
        packageSlug = "tour",
        eventDate = "2026-07-04",
        deliverySignedAt = signedAt,
        deliverySignedName = if (signedAt != null) "Pat Golfer" else null,
    )
}
