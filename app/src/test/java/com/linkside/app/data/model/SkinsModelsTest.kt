package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinsModelsTest {
    @Test
    fun centsFromDollarsParsesValidAmounts() {
        assertEquals(0, skinsCentsFromDollars(""))
        assertEquals(2000, skinsCentsFromDollars("20"))
        assertEquals(2050, skinsCentsFromDollars("20.5"))
        assertEquals(2000, skinsCentsFromDollars("$20.00"))
        assertNull(skinsCentsFromDollars("-1"))
        assertNull(skinsCentsFromDollars("1000.01"))
        assertNull(skinsCentsFromDollars("abc"))
    }

    @Test
    fun dollarsAndMoneyFormatting() {
        assertEquals("20", skinsDollarsText(2000))
        assertEquals("20.50", skinsDollarsText(2050))
        assertEquals("$20.00", skinsMoney(2000))
    }

    @Test
    fun entrantStatusLabels() {
        val unpaid = SkinsEntrant(
            entrantId = "participant:1",
            name = "Pat",
            competing = false,
            paid = false,
            entries = listOf(SkinsEntry(id = "e1", paid = false)),
        )
        assertEquals("Joined · buy-in unpaid" to true, skinsEntrantStatusLabel(unpaid, 2000))

        val playing = unpaid.copy(competing = true, paid = true, entries = listOf(SkinsEntry(id = "e1", paid = true)))
        assertEquals("Paid · playing" to false, skinsEntrantStatusLabel(playing, 2000))

        val free = SkinsEntrant(
            entrantId = "participant:2",
            name = "Sam",
            competing = true,
            paid = false,
            entries = listOf(SkinsEntry(id = "e2")),
        )
        assertEquals("Playing" to false, skinsEntrantStatusLabel(free, 0))

        val notJoined = SkinsEntrant(entrantId = "participant:3", name = "Kim")
        assertEquals("Not joined" to false, skinsEntrantStatusLabel(notJoined, 0))

        val claimed = unpaid.copy(
            entries = listOf(SkinsEntry(id = "e1", paid = false, claimedPaid = true, claimedMethod = "cash")),
        )
        assertEquals("Says paid (cash) · confirm" to true, skinsEntrantStatusLabel(claimed, 2000))
        assertEquals("Venmo", skinsMethodWord("venmo"))
        assertEquals("another way", skinsMethodWord("other"))
        assertTrue(skinsEntrantClaimed(claimed))
        assertEquals(SkinsPaymentFilter.CLAIMED, skinsEntrantPaymentState(claimed))
        assertEquals(SkinsPaymentFilter.UNPAID, skinsEntrantPaymentState(unpaid))
        assertEquals(SkinsPaymentFilter.PAID, skinsEntrantPaymentState(playing))
        assertNull(skinsEntrantPaymentState(notJoined))
        val field = listOf(unpaid, claimed, playing, notJoined)
        assertEquals(listOf(unpaid), skinsFilteredEntrants(field, 2000, SkinsPaymentFilter.UNPAID))
        assertEquals(listOf(claimed), skinsFilteredEntrants(field, 2000, SkinsPaymentFilter.CLAIMED))
        assertEquals(listOf(playing), skinsFilteredEntrants(field, 2000, SkinsPaymentFilter.PAID))
        assertEquals(field, skinsFilteredEntrants(field, 2000, SkinsPaymentFilter.ALL))
        assertEquals(field, skinsFilteredEntrants(field, 0, SkinsPaymentFilter.UNPAID))
        assertEquals(
            "Reminded 1 golfer. 2 already reminded in the last 12 hours. No Linkside account, so text them yourself: Aces.",
            skinsReminderNotice(1, 2, listOf("Aces")),
        )
        assertEquals("Reminded 0 golfers.", skinsReminderNotice(0, 0, emptyList()))
    }

    @Test
    fun venmoPayUrlEncodesNote() {
        val url = skinsVenmoPayUrl("@host-golf", 2000, "Spring Open skins – Aces")
        assertTrue(url.startsWith("https://venmo.com/host-golf?"))
        assertTrue(url.contains("txn=pay"))
        assertTrue(url.contains("amount=20.00"))
        assertTrue(url.contains("note="))
        assertFalse(url.contains("@host"))
    }
}
