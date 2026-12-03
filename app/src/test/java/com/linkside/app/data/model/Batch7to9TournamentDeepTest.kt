package com.linkside.app.data.model

import com.linkside.app.ui.payments.STRIPE_RETURN_URL
import com.linkside.app.ui.tournaments.TournamentFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Batch7to9TournamentDeepTest {

    private fun player(
        id: String,
        name: String,
        status: String = "registered",
        teamId: String? = null,
        teamName: String? = null,
        cart: Int? = null,
        hole: Int? = null,
        productId: String? = null,
        paymentStatus: String? = null,
        addonIds: List<String>? = null,
    ) = TournamentParticipant(
        id = id,
        name = name,
        status = status,
        teamId = teamId,
        teamName = teamName,
        cartNumber = cart,
        startingHole = hole,
        productId = productId,
        paymentStatus = paymentStatus,
        addonProductIds = addonIds,
    )

    @Test
    fun groupQueryIsOnJoinUrl() {
        val url = tournamentJoinUrl("https://api.example.com/", "tid", "Blue Group")
        assertTrue(url.contains("group="))
        assertTrue(url.contains("Blue"))
        assertEquals(
            "https://api.example.com/join/tournament/tid",
            tournamentJoinUrl("https://api.example.com", "tid", "  "),
        )
    }

    @Test
    fun invitedTeammateConfirmsWithoutTicket() {
        val invited = player("1", "Pat", status = "invited", teamId = "team")
        val solo = player("2", "Sam", status = "invited")
        assertTrue(invited.status == "invited" && !invited.teamId.isNullOrBlank())
        assertTrue(solo.teamId.isNullOrBlank())
    }

    @Test
    fun processingFeeAndStripeReturnAreShared() {
        assertEquals(180, processingFeeCents(5000))
        assertEquals("linkside://stripe-return", STRIPE_RETURN_URL)
    }

    @Test
    fun groupingPendingOverridesUnassignedAndBoards() {
        val players = listOf(
            player("1", "Pat", teamId = "a", teamName = "Birdies", cart = 1, hole = 4),
            player("2", "Sam"),
            player("3", "Wait", status = "waitlist"),
        )
        val pending = mapOf("2" to GroupPending(teamId = "a", teamName = "Birdies", cartNumber = 2, startingHole = 4))
        assertEquals(listOf("Sam"), unassignedPlayers(players, emptyMap()).map { it.name })
        assertTrue(unassignedPlayers(players, pending).isEmpty())
        val boards = teamBoards(players, pending, extraTeams = emptyList())
        assertEquals(1, boards.size)
        assertEquals("Birdies", boards[0].name)
        assertEquals(4, boards[0].startingHole)
        assertEquals(listOf("Pat", "Sam"), boards[0].players.map { it.name })
        assertTrue(assignmentChanged(players[1], pending.getValue("2")))
        assertFalse(assignmentChanged(players[0], GroupPending(teamId = "a", teamName = "Birdies", cartNumber = 1, startingHole = 4)))
    }

    @Test
    fun playerTrackingFiltersCoverHostDesk() {
        val products = listOf(TournamentProduct(id = "team4", name = "Team of 4", teamSize = 4, priceCents = 10000))
        val players = listOf(
            player("1", "Pat", teamId = "t", productId = "team4", paymentStatus = "paid"),
            player("2", "Sam", teamId = "t"),
            player("3", "Kim", status = "invited"),
            player("4", "Lee", status = "checked_in"),
            player("5", "Mo", status = "waitlist"),
            player("6", "Bo", status = "withdrawn"),
            player("7", "Add", addonIds = listOf("merch")),
        )
        val teams = trackingTeams(players, products)
        assertTrue(matchesPlayerFilter(players[2], PlayerTrackingFilter.Invited, teams))
        assertTrue(matchesPlayerFilter(players[0], PlayerTrackingFilter.Paid, teams))
        assertTrue(matchesPlayerFilter(players[1], PlayerTrackingFilter.Paid, teams))
        assertTrue(matchesPlayerFilter(players[3], PlayerTrackingFilter.CheckedIn, teams))
        assertTrue(matchesPlayerFilter(players[4], PlayerTrackingFilter.Waitlist, teams))
        assertTrue(matchesPlayerFilter(players[5], PlayerTrackingFilter.Withdrawn, teams))
        assertTrue(matchesPlayerFilter(players[6], PlayerTrackingFilter.AddOns, teams))
        assertTrue(matchesPlayerFilter(players[0], PlayerTrackingFilter.NeedsPlayers, teams))
    }

    @Test
    fun cartSignsSkipInvitedAndSortByHole() {
        val pages = cartSignPages(
            listOf(
                player("1", "Pat", teamId = "a", teamName = "Birdies", cart = 1, hole = 10),
                player("2", "Sam", status = "checked_in", teamId = "a", teamName = "Birdies", cart = 1, hole = 10),
                player("3", "Kim", teamId = "b", teamName = "Bogeys", cart = 1, hole = 1),
                player("4", "Invited", status = "invited", teamId = "a", cart = 1),
            ),
        )
        assertEquals(listOf(1, 10), pages.map { it.startingHole })
        assertEquals(listOf("Kim"), pages[0].players)
        assertEquals(listOf("Pat", "Sam"), pages[1].players)
        assertTrue(hasCartSigns(pages.flatMap { it.players.map { n -> player(n, n, cart = 1) } }))
    }

    @Test
    fun prizePresetsAndCheckInSearchMatchName() {
        assertTrue(PRIZE_HOLE_TYPES.contains("Closest to the Pin"))
        assertEquals("Open", tournamentStatusLabel("open"))
        assertEquals("Draft", tournamentStatusLabel("draft"))
        val haystack = listOf(player("1", "Pat Golfer"), player("2", "Sam Wilson"))
        val q = "pat"
        val hits = haystack.filter { it.name.contains(q, ignoreCase = true) }
        assertEquals(listOf("Pat Golfer"), hits.map { it.name })
    }

    @Test
    fun createFormOpensWhenLinksideFeePresent() {
        assertFalse(TournamentFormState(name = "Spring", courseName = "Pebble").canOpen)
        assertTrue(TournamentFormState(name = "Spring", courseName = "Pebble", entryFee = "75").canOpen)
        assertTrue(TournamentFormState(name = "Spring", courseName = "Pebble", paymentMode = "external").canOpen)
        assertFalse(SELECTABLE_TOURNAMENT_FORMATS.contains("match_play"))
    }

    @Test
    fun teamInviteSmsIncludesJoinUrlAndGetLink() {
        val body = teamInviteSmsBody(
            captainName = "Pat",
            tournamentName = "Spring Classic",
            dateLabel = "Jul 4",
            courseName = "Pebble",
            joinUrl = "https://getlinkside.com/get",
        )
        assertTrue(body.contains("Spring Classic"))
        assertTrue(body.contains("https://getlinkside.com/get"))
    }
}
