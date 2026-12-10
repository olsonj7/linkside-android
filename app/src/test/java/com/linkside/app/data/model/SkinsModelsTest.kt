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
