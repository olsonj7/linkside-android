package com.linkside.app.push

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class PushDataRoutesTest {

    @Test
    fun parseData_coversTeeTimeTripOutingTournamentAndIdea() {
        assertEquals("tt1", (PushIntentParser.parseData(mapOf("teeTimeId" to "tt1")) as PushRoute.TeeTime).id)
        assertTrue(PushIntentParser.parseData(mapOf("teeTimeId" to "tt1", "roundRecap" to "true")) is PushRoute.RoundSummary)
        assertTrue(PushIntentParser.parseData(mapOf("teeTimeId" to "tt1", "playerOfTheDay" to "1")) is PushRoute.RoundSummary)
        assertEquals("trip9", (PushIntentParser.parseData(mapOf("tripId" to "trip9")) as PushRoute.Trip).id)
        assertEquals("out1", (PushIntentParser.parseData(mapOf("outingId" to "out1")) as PushRoute.Outing).id)
        assertEquals("idea", (PushIntentParser.parseData(mapOf("ideaThreadId" to "idea")) as PushRoute.IdeaThread).id)
        val tournament = PushIntentParser.parseData(
            mapOf("tournamentId" to "tid", "tournamentInvite" to "true", "group" to "Blue"),
        ) as PushRoute.Tournament
        assertEquals("tid", tournament.id)
        assertTrue(tournament.invite)
        assertEquals("Blue", tournament.groupName)
    }

    @Test
    fun parseData_blankIdsAreIgnored() {
        assertNull(PushIntentParser.parseData(emptyMap()))
        assertNull(PushIntentParser.parseData(mapOf("teeTimeId" to " ")))
        assertNull(PushIntentParser.parseData(mapOf("tripId" to "")))
    }

    @Test
    fun pendingRouteIsConsumedOnce() {
        PushRouter.consumePending()
        val route = PushRoute.Trip("trip-pending")
        PushRouter.publish(route)
        assertEquals(route, PushRouter.consumePending())
        assertNull(PushRouter.consumePending())
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class DeepLinkUriTest {

    private fun view(uri: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(uri))

    @Test
    fun tournamentGroupPrefill() {
        val route = PushIntentParser.parse(view("linkside://tournament/abc?group=Blue%20Group")) as PushRoute.Tournament
        assertEquals("abc", route.id)
        assertTrue(route.invite)
        assertEquals("Blue Group", route.groupName)
    }

    @Test
    fun tripOutingExpoAndStripeHosts() {
        assertEquals("t1", (PushIntentParser.parse(view("linkside://trip/t1")) as PushRoute.Trip).id)
        assertEquals("o9", (PushIntentParser.parse(view("linkside://outing/o9")) as PushRoute.Outing).id)
        assertEquals("booth", (PushIntentParser.parse(view("linkside://expo?event=booth")) as PushRoute.Expo).eventId)
        assertNull(PushIntentParser.parse(view("linkside://expo")))
        assertNull(PushIntentParser.parse(view("linkside://stripe-return")))
    }

    @Test
    fun extrasRoundTripThroughApplyToIntent() {
        val intent = Intent()
        PushIntentParser.applyToIntent(intent, PushRoute.Tournament("tid", invite = true, groupName = "Blue"))
        val parsed = PushIntentParser.parse(intent) as PushRoute.Tournament
        assertEquals("tid", parsed.id)
        assertEquals("Blue", parsed.groupName)
        assertTrue(parsed.invite)

        PushIntentParser.applyToIntent(intent, PushRoute.Expo("fair"))
        assertEquals("fair", (PushIntentParser.parse(intent) as PushRoute.Expo).eventId)
    }
}
