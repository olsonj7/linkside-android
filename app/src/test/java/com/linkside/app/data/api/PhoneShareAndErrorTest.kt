package com.linkside.app.data.api

import com.linkside.app.data.model.CrashReportRequest
import com.linkside.app.data.model.SWING_FRAME_LABELS
import com.linkside.app.data.model.User
import com.linkside.app.ui.navigation.Routes
import com.linkside.app.ui.navigation.decodeRoute
import com.linkside.app.ui.share.ShareLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneShareAndErrorTest {

    @Test
    fun normalizeAndValidatePhoneAndEmail() {
        assertEquals("+15551234567", PhoneUtils.normalizePhone("5551234567"))
        assertEquals("+15551234567", PhoneUtils.normalizePhone("1-555-123-4567"))
        assertEquals("+447911123456", PhoneUtils.normalizePhone("+44 7911 123456"))
        assertTrue(PhoneUtils.isValidPhone("5551234567"))
        assertFalse(PhoneUtils.isValidPhone("123"))
        assertTrue(PhoneUtils.isValidEmail("pat@example.com"))
        assertFalse(PhoneUtils.isValidEmail("not-an-email"))
    }

    @Test
    fun htmlApiErrorsAreNotSurfaced() {
        assertEquals("Server error", parseApiError(null))
        assertEquals("Something went wrong. Please try again.", parseApiError("<html>404</html>"))
        assertEquals("Booking not found", parseApiError("""{"error":"Booking not found"}"""))
        assertEquals("nope", parseApiError("""{"message":"nope"}"""))
        assertEquals("plain text", parseApiError("plain text"))
    }

    @Test
    fun installUrlAndShareCopy() {
        assertEquals("https://getlinkside.com/get", ShareLinks.INSTALL_URL)
    }

    @Test
    fun routeHelpersRoundTripIds() {
        assertEquals("swing_check", Routes.SwingCheck)
        assertEquals("id with space", Routes.savedSwing("id with space").substringAfter("saved_swing/").decodeRoute())
        assertEquals("b1", Routes.adminSimulatorBooking("b1").substringAfterLast("/").decodeRoute())
        assertEquals("tid", Routes.tournamentJoin("tid").substringAfterLast("/").decodeRoute())
    }

    @Test
    fun swingFramesAreTheEightIosLabels() {
        assertEquals(
            listOf(
                "Address",
                "Takeaway",
                "Backswing",
                "Top",
                "Transition",
                "Impact",
                "Follow-through",
                "Finish",
            ),
            SWING_FRAME_LABELS,
        )
        assertEquals("android", CrashReportRequest("0.1.9", "36", callStack = "x").platform)
    }

    @Test
    fun adminFlagIsServerGatedNotInferredFromTier() {
        assertFalse(User(id = "u", tier = "gold").isAdmin)
        assertTrue(User(id = "u", isAdmin = true).isAdmin)
    }
}
