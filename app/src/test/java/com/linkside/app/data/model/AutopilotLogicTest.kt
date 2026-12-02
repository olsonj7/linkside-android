package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutopilotLogicTest {

    @Test
    fun intervalHours_halfDayIsTwelve() {
        assertEquals(12, autopilotIntervalHours(0.5))
    }

    @Test
    fun intervalHours_mapsDaysToHours() {
        assertEquals(24, autopilotIntervalHours(1.0))
        assertEquals(168, autopilotIntervalHours(7.0))
    }

    @Test
    fun intervalLabel_halfDayAndPlural() {
        assertEquals("12 hours", autopilotIntervalLabel(0.5))
        assertEquals("1 day", autopilotIntervalLabel(1.0))
        assertEquals("3 days", autopilotIntervalLabel(3.0))
    }

    @Test
    fun canArm_requiresInviteSilverAndGroups() {
        assertTrue(canArmAutopilot(sendInvites = true, autopilotEnabled = true, isSilver = true, groupCount = 2))
        assertFalse(canArmAutopilot(sendInvites = false, autopilotEnabled = true, isSilver = true, groupCount = 2))
        assertFalse(canArmAutopilot(sendInvites = true, autopilotEnabled = false, isSilver = true, groupCount = 2))
        assertFalse(canArmAutopilot(sendInvites = true, autopilotEnabled = true, isSilver = false, groupCount = 2))
        assertFalse(canArmAutopilot(sendInvites = true, autopilotEnabled = true, isSilver = true, groupCount = 0))
    }

    @Test
    fun moveOrderedIds_swapsWithinBounds() {
        val ids = listOf("a", "b", "c")
        assertEquals(listOf("b", "a", "c"), moveOrderedIds(ids, 1, 0))
        assertEquals(listOf("a", "c", "b"), moveOrderedIds(ids, 1, 2))
        assertEquals(ids, moveOrderedIds(ids, -1, 0))
        assertEquals(ids, moveOrderedIds(ids, 0, 9))
    }
}
