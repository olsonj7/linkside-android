package com.linkside.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulatorLogicTest {
    private fun catalog(
        base: Int = 100_000,
        extraHour: Int = 12_500,
        depositPercent: Int = 50,
        multiplier: Double = 1.8,
        included: List<String> = emptyList(),
        addons: List<SimulatorAddon> = listOf(
            SimulatorAddon(key = "heaters", label = "Heater", priceCents = 5_000, perUnit = true, unitLabel = "unit"),
            SimulatorAddon(key = "putting", label = "Putting", priceCents = 7_500),
        ),
    ) = SimulatorCatalog(
        packages = listOf(
            SimulatorPackage(
                slug = "tour",
                name = "Tour",
                basePriceCents = base,
                includedAddons = included,
            ),
        ),
        addons = addons,
        depositPercent = depositPercent,
        extraHourCents = extraHour,
        maxExtraHours = 2,
        fullDayMultiplier = multiplier,
    )

    @Test
    fun estimateHalfDayBaseAndDeposit() {
        val e = catalog().estimate(
            packageSlug = "tour",
            slot = "morning",
            extraHours = 0,
            addons = emptyList(),
            travelCents = 0,
            taxRatePercent = 0.0,
            discountCents = 0,
        )
        assertEquals(100_000, e.baseCents)
        assertEquals(0, e.extraHoursCents)
        assertEquals(50_000, e.depositCents)
        assertEquals(50_000, e.balanceCents)
        assertEquals(100_000, e.totalCents)
    }

    @Test
    fun estimateFullDayAppliesMultiplier() {
        val e = catalog().estimate(
            packageSlug = "tour",
            slot = "full_day",
            extraHours = 2,
            addons = emptyList(),
            travelCents = 0,
            taxRatePercent = 0.0,
            discountCents = 0,
        )
        assertEquals(180_000, e.baseCents)
        assertEquals(0, e.extraHoursCents)
        assertEquals(90_000, e.depositCents)
    }

    @Test
    fun estimateClampsExtraHoursAndSkipsIncludedAddons() {
        val e = catalog(included = listOf("putting")).estimate(
            packageSlug = "tour",
            slot = "evening",
            extraHours = 9,
            addons = listOf(
                SimulatorSelectedAddon("putting", 1),
                SimulatorSelectedAddon("heaters", 2),
            ),
            travelCents = 3_000,
            taxRatePercent = 8.0,
            discountCents = 5_000,
        )
        assertEquals(100_000, e.baseCents)
        assertEquals(25_000, e.extraHoursCents) // 2 * 12500
        assertEquals(10_000, e.addonsCents) // heaters 2 * 5000; putting included
        assertEquals(3_000, e.travelCents)
        assertEquals(5_000, e.discountCents)
        // discountable = 100000+25000+10000=135000; subtotal = 130000 + 3000 = 133000
        // tax = round(133000 * 0.08) = 10640
        assertEquals(10_640, e.taxCents)
        assertEquals(143_640, e.totalCents)
    }

    @Test
    fun moneyFormatsWholeDollarsAndCents() {
        assertEquals("$799", SimulatorMoney.usd(79_900))
        assertEquals("$1,199.00", SimulatorMoney.usd(119_900, showCents = true))
        assertEquals("$0.50", SimulatorMoney.usd(50, showCents = true))
    }

    @Test
    fun slotTakenRules() {
        assertFalse(isSimulatorSlotTaken("morning", emptyList()))
        assertTrue(isSimulatorSlotTaken("morning", listOf("morning")))
        assertTrue(isSimulatorSlotTaken("morning", listOf("full_day")))
        assertTrue(isSimulatorSlotTaken("full_day", listOf("evening")))
        assertFalse(isSimulatorSlotTaken("evening", listOf("morning")))
        assertEquals("available", simulatorDayStatus(emptyList()))
        assertEquals("partial", simulatorDayStatus(listOf("morning")))
        assertEquals("booked", simulatorDayStatus(listOf("full_day")))
        assertEquals("booked", simulatorDayStatus(listOf("morning", "evening")))
    }

    @Test
    fun clockAndFullDayOptions() {
        assertEquals("11am", formatSimulatorClock("11:00", compact = true))
        assertEquals("11 AM", formatSimulatorClock("11:00", upper = true))
        assertEquals("12:30 pm", formatSimulatorClock("12:30"))
        assertEquals("09:00", addSimulatorHours("08:00", 1))
        assertEquals(
            listOf("09:00", "10:00", "11:00", "12:00", "13:00", "14:00"),
            fullDayStartOptions("09:00", "14:00"),
        )
        assertEquals("Morning · 11 AM–3 PM", simulatorBookingSlotText(
            SimulatorBooking(id = "1", slot = "morning", startTime = "11:00", endTime = "15:00"),
        ))
    }

    @Test
    fun statusLabels() {
        assertEquals("Awaiting deposit", SimulatorBooking(id = "1", status = "pending_deposit").statusLabel)
        assertEquals("Paid in full", SimulatorBooking(id = "1", status = "balance_paid").statusLabel)
        assertEquals("Cancelled", SimulatorBooking(id = "1", status = "cancelled").statusLabel)
    }
}
