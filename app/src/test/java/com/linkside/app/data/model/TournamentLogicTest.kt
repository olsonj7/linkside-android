package com.linkside.app.data.model

import com.linkside.app.ui.tournaments.TournamentFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentLogicTest {
    @Test
    fun processingFeeIsThreePercentPlusThirtyCents() {
        assertEquals(0, processingFeeCents(0))
        assertEquals(60, processingFeeCents(1000)) // 30 + 30
        assertEquals(180, processingFeeCents(5000)) // 150 + 30
    }

    @Test
    fun productPriceFallsBackFromDollarsToCents() {
        val fromDollars = TournamentProduct(id = "a", name = "Entry", price = 75.0)
        assertEquals(7500, fromDollars.resolvedPriceCents)
        assertEquals("$75.00", fromDollars.priceDisplay)
        val fromCents = TournamentProduct(id = "b", name = "Entry", priceCents = 1250)
        assertEquals(1250, fromCents.resolvedPriceCents)
        assertTrue(TournamentProduct(id = "c", name = "Free", priceCents = 0).isFree)
        assertTrue(TournamentProduct(id = "d", name = "Team", teamSize = 4).isTeamProduct)
        assertTrue(TournamentProduct(id = "e", name = "Addon", isAddon = true).resolvedIsAddon)
        assertTrue(TournamentProduct(id = "f", name = "Addon", isAddonSnake = true).resolvedIsAddon)
    }

    @Test
    fun filledSpotsReserveTeamProductSize() {
        val products = listOf(
            TournamentProduct(id = "team4", name = "Team of 4", teamSize = 4),
            TournamentProduct(id = "solo", name = "Solo"),
        )
        val participants = listOf(
            TournamentParticipant(id = "1", name = "Captain", status = "registered", teamId = "t1", productId = "team4"),
            TournamentParticipant(id = "2", name = "Mate", status = "registered", teamId = "t1", productId = "team4"),
            TournamentParticipant(id = "3", name = "Solo", status = "registered", productId = "solo"),
            TournamentParticipant(id = "4", name = "Wait", status = "waitlist", productId = "solo"),
        )
        assertEquals(5, filledTournamentSpots(participants, products))
    }

    @Test
    fun paymentIntentIdStripsSecretSuffix() {
        assertEquals("pi_abc", paymentIntentIdFromClientSecret("pi_abc_secret_xyz"))
        assertEquals("pi_only", paymentIntentIdFromClientSecret("pi_only"))
    }

    @Test
    fun chooserResolvesExistingNewAndCollision() {
        assertEquals("Toyota", resolvedChooserName("Toyota", "", allowNew = true))
        assertNull(resolvedChooserName("", "", allowNew = true))
        assertEquals("Bogey Bros", resolvedChooserName(NEW_CHOOSER, " Bogey Bros ", allowNew = true))
        assertNull(resolvedChooserName(NEW_CHOOSER, "Bogey Bros", allowNew = false))
        assertTrue(chooserNameCollides(NEW_CHOOSER, "Toyota", setOf("toyota")))
        assertFalse(chooserNameCollides("Toyota", "", setOf("toyota")))
    }

    @Test
    fun joinUrlIncludesGroupQuery() {
        val url = tournamentJoinUrl("https://api.example.com/", "tid", "Bogey Bros")
        assertTrue(url.startsWith("https://api.example.com/join/tournament/tid?group="))
        assertTrue(url.contains("Bogey"))
        assertEquals(
            "https://api.example.com/join/tournament/tid",
            tournamentJoinUrl("https://api.example.com", "tid", null),
        )
    }

    @Test
    fun startingHolesClampToOneThroughTwentySeven() {
        assertEquals(18, TournamentGrouping.resolvedStartingHoles(null))
        assertEquals(1, TournamentGrouping.resolvedStartingHoles(0))
        assertEquals(9, TournamentGrouping.resolvedStartingHoles(9))
        assertEquals(27, TournamentGrouping.resolvedStartingHoles(100))
    }

    @Test
    fun selectableFormatsIncludeSkinsHideMatchPlay() {
        assertFalse(SELECTABLE_TOURNAMENT_FORMATS.contains("match_play"))
        assertTrue(SELECTABLE_TOURNAMENT_FORMATS.contains("skins"))
        assertEquals("Skins", tournamentFormatLabel("skins"))
        assertEquals(listOf("stroke_play", "scramble"), SKINS_SIDE_GAME_FORMATS)
    }

    @Test
    fun hasSkinsForStandaloneAndSideGame() {
        val standalone = Tournament(id = "1", name = "S", courseName = "C", format = "skins")
        assertTrue(standalone.hasSkins)
        val sideOn = Tournament(id = "2", name = "S", courseName = "C", format = "stroke_play", skinsEnabled = true)
        assertTrue(sideOn.hasSkins)
        val scrambleOn = Tournament(id = "3", name = "S", courseName = "C", format = "scramble", skinsEnabled = true)
        assertTrue(scrambleOn.hasSkins)
        val sideOff = Tournament(id = "4", name = "S", courseName = "C", format = "stroke_play", skinsEnabled = false)
        assertFalse(sideOff.hasSkins)
        val bestBall = Tournament(id = "5", name = "S", courseName = "C", format = "best_ball", skinsEnabled = true)
        assertFalse(bestBall.hasSkins)
    }

    @Test
    fun openRegistrationRequiresNameCourseAndFeeWhenLinksidePay() {
        assertFalse(TournamentFormState().canOpen)
        assertFalse(TournamentFormState(name = "Spring", courseName = "Pebble").canOpen)
        val ready = TournamentFormState(name = "Spring", courseName = "Pebble", entryFee = "75")
        assertTrue(ready.canSubmit)
        assertTrue(ready.canOpen)
        val external = TournamentFormState(name = "Spring", courseName = "Pebble", paymentMode = "external")
        assertTrue(external.canOpen)
    }

    @Test
    fun hostRefundRequiresPaidOnline() {
        val paid = TournamentParticipant(id = "1", name = "Pat", paidOnline = true, paymentStatus = "paid")
        val cash = TournamentParticipant(id = "2", name = "Sam", paymentStatus = "paid")
        val refunded = TournamentParticipant(id = "3", name = "Kim", paidOnline = true, paymentStatus = "refunded")
        assertTrue(paid.canRefund)
        assertFalse(cash.canRefund)
        assertFalse(refunded.canRefund)
    }

    @Test
    fun nextCartFillsCartOneThenTwo() {
        assertEquals(1, TournamentGrouping.nextCartNumber(emptyList()))
        assertEquals(1, TournamentGrouping.nextCartNumber(listOf(1)))
        assertEquals(2, TournamentGrouping.nextCartNumber(listOf(1, 1)))
        assertEquals(2, TournamentGrouping.nextCartNumber(listOf(1, 1, 2)))
        assertNull(TournamentGrouping.nextCartNumber(listOf(1, 1, 2, 2)))
    }

    @Test
    fun cartSignsGroupByTeamAndCart() {
        val pages = cartSignPages(
            listOf(
                TournamentParticipant(id = "1", name = "Pat", status = "registered", teamId = "a", teamName = "Birdies", cartNumber = 1, startingHole = 1),
                TournamentParticipant(id = "2", name = "Sam", status = "checked_in", teamId = "a", teamName = "Birdies", cartNumber = 1, startingHole = 1),
                TournamentParticipant(id = "3", name = "Kim", status = "registered", teamId = "a", teamName = "Birdies", cartNumber = 2, startingHole = 1),
                TournamentParticipant(id = "4", name = "Invited", status = "invited", teamId = "a", cartNumber = 1),
            ),
        )
        assertEquals(2, pages.size)
        assertEquals(listOf("Pat", "Sam"), pages[0].players)
        assertEquals(1, pages[0].startingHole)
        assertEquals(listOf("Kim"), pages[1].players)
        assertTrue(hasCartSigns(pages.flatMap { page ->
            page.players.map { TournamentParticipant(id = it, name = it, status = "registered", cartNumber = 1) }
        }))
    }

    @Test
    fun trackingFilterInheritsPaidFromCaptain() {
        val captain = TournamentParticipant(id = "1", name = "Pat", status = "registered", teamId = "t", productId = "prod", paymentStatus = "paid")
        val mate = TournamentParticipant(id = "2", name = "Sam", status = "registered", teamId = "t")
        val unpaid = TournamentParticipant(id = "3", name = "Kim", status = "registered")
        val products = listOf(TournamentProduct(id = "prod", name = "Team of 4", teamSize = 4, priceCents = 10000))
        val teams = trackingTeams(listOf(captain, mate, unpaid), products)
        assertTrue(trackingIsPaid(mate, teams))
        assertFalse(trackingIsPaid(unpaid, teams))
        assertTrue(matchesPlayerFilter(mate, PlayerTrackingFilter.Paid, teams))
        assertTrue(matchesPlayerFilter(unpaid, PlayerTrackingFilter.Unpaid, teams))
        assertEquals(2, teams.getValue("t").openSlots)
        assertTrue(matchesPlayerFilter(captain, PlayerTrackingFilter.NeedsPlayers, teams))
    }

    @Test
    fun invitedTeammateIsInvitedWithTeamId() {
        val invited = TournamentParticipant(id = "1", name = "Pat", status = "invited", teamId = "team")
        val soloInvite = TournamentParticipant(id = "2", name = "Sam", status = "invited")
        assertTrue(invited.status == "invited" && !invited.teamId.isNullOrBlank())
        assertFalse(soloInvite.status == "invited" && !soloInvite.teamId.isNullOrBlank())
    }
}
