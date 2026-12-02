package com.linkside.app.data.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Batch10AutopilotJsonTest {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @Test
    fun nestedCreateBodyOmitsAutopilotWhenNotArmed() {
        val adapter = moshi.adapter(CreateTeeTimeRequest::class.java)
        val draft = CreateTeeTimeRequest(
            courseName = "Pebble",
            date = "2026-07-04T18:00:00Z",
            golfersNeeded = 4,
            invites = emptyList(),
            sendInvites = false,
            autopilot = null,
        )
        val json = adapter.toJson(draft)
        assertFalse(json.contains("\"autopilot\""))
        assertTrue(json.contains("\"sendInvites\":false"))
    }

    @Test
    fun nestedCreateBodySerializesEnabledIntervalAndGroupIds() {
        val adapter = moshi.adapter(CreateTeeTimeRequest::class.java)
        val body = CreateTeeTimeRequest(
            courseName = "Pebble",
            date = "2026-07-04T18:00:00Z",
            golfersNeeded = 4,
            invites = emptyList(),
            sendInvites = true,
            autopilot = AutopilotConfig(
                enabled = true,
                intervalHours = 12,
                groupIds = listOf("g2", "g1"),
            ),
        )
        val json = adapter.toJson(body)
        assertTrue(json.contains("\"autopilot\""))
        assertTrue(json.contains("\"intervalHours\":12"))
        assertTrue(json.contains("\"groupIds\""))
        val parsed = adapter.fromJson(json)!!
        assertEquals(listOf("g2", "g1"), parsed.autopilot?.groupIds)
        assertEquals(12, parsed.autopilot?.intervalHours)
        assertTrue(parsed.autopilot?.enabled == true)
    }

    @Test
    fun saveWithoutInvitingCannotArm() {
        assertFalse(canArmAutopilot(sendInvites = false, autopilotEnabled = true, isSilver = true, groupCount = 3))
        assertTrue(canArmAutopilot(sendInvites = true, autopilotEnabled = true, isSilver = true, groupCount = 1))
    }

    @Test
    fun outingCreateNeverIncludesAutopilotFieldOnRequest() {
        val outing = CreateOutingRequest(
            courseName = "Pebble",
            date = "2026-07-04T18:00:00Z",
            slotTimes = listOf("2026-07-04T18:00:00Z"),
            timeZone = "America/Chicago",
        )
        val json = moshi.adapter(CreateOutingRequest::class.java).toJson(outing)
        assertFalse(json.contains("autopilot"))
        assertNull(outing.name)
    }

    @Test
    fun intervalMenuIsTwelveHoursThroughSevenDays() {
        assertEquals(listOf(0.5, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0), AUTOPILOT_INTERVAL_DAYS)
        assertEquals(listOf(12, 24, 48, 72, 96, 120, 144, 168), AUTOPILOT_INTERVAL_DAYS.map { autopilotIntervalHours(it) })
    }

    @Test
    fun reorderPutsTopGroupFirst() {
        assertEquals(listOf("top", "a", "b"), moveOrderedIds(listOf("a", "top", "b"), 1, 0))
    }
}
