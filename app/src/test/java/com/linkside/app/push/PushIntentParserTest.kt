package com.linkside.app.push

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PushIntentParserTest {

    @Test
    fun parseData_expoEventId() {
        val route = PushIntentParser.parseData(mapOf("expoEventId" to "booth-1"))
        assertTrue(route is PushRoute.Expo)
        assertEquals("booth-1", (route as PushRoute.Expo).eventId)
    }

    @Test
    fun parseData_expoTypeAndEventId() {
        val route = PushIntentParser.parseData(mapOf("type" to "expo", "eventId" to "fair-22"))
        assertTrue(route is PushRoute.Expo)
        assertEquals("fair-22", (route as PushRoute.Expo).eventId)
    }

    @Test
    fun parseData_plainEventIdIsIgnored() {
        val route = PushIntentParser.parseData(mapOf("eventId" to "fair-22"))
        assertEquals(null, route)
    }
}
