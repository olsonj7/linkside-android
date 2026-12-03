package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SwingAdminLogicTest {

    @Test
    fun normalizePosePoint_flipsYAndDropsLowConfidence() {
        val mapped = normalizePosePoint(x = 50f, y = 25f, width = 100, height = 100, confidence = 0.9f)
        assertNotNull(mapped)
        assertEquals(0.5, mapped!!["x"]!!, 0.0001)
        assertEquals(0.75, mapped["y"]!!, 0.0001)
        assertNull(normalizePosePoint(10f, 10f, 100, 100, confidence = 0.2f))
    }

    @Test
    fun synthesizeNeck_averagesShoulders() {
        val left = mapOf("x" to 0.2, "y" to 0.8, "confidence" to 0.9)
        val right = mapOf("x" to 0.6, "y" to 0.4, "confidence" to 0.7)
        val neck = synthesizeNeck(left, right)
        assertNotNull(neck)
        assertEquals(0.4, neck!!["x"]!!, 0.0001)
        assertEquals(0.6, neck["y"]!!, 0.0001)
        assertEquals(0.7, neck["confidence"]!!, 0.0001)
        assertNull(synthesizeNeck(left, null))
    }

    @Test
    fun confidenceLabel() {
        assertEquals("High Confidence", swingConfidenceLabel("high"))
        assertEquals("Medium Confidence", swingConfidenceLabel("medium"))
        assertEquals("Low Confidence", swingConfidenceLabel("low"))
    }

    @Test
    fun deliveryHandoffRequiresConditionNameAndStrokes() {
        assertTrue(canSubmitDeliveryHandoff(true, "Pat Golfer", 1, false))
        assertFalse(canSubmitDeliveryHandoff(false, "Pat Golfer", 1, false))
        assertFalse(canSubmitDeliveryHandoff(true, "  ", 1, false))
        assertFalse(canSubmitDeliveryHandoff(true, "Pat Golfer", 0, false))
        assertFalse(canSubmitDeliveryHandoff(true, "Pat Golfer", 1, true))
    }

    @Test
    fun crashReportDefaultsToAndroidPlatform() {
        val body = CrashReportRequest(
            buildVersion = "0.1.9",
            osVersion = "Android 16",
            callStack = "boom",
        )
        assertEquals("android", body.platform)
    }
}
