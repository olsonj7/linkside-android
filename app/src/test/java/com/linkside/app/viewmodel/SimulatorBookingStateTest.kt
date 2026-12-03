package com.linkside.app.viewmodel

import com.linkside.app.data.model.SimulatorAddon
import com.linkside.app.data.model.SimulatorCatalog
import com.linkside.app.data.model.SimulatorPackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulatorBookingStateTest {

    private fun catalog(comingSoon: Boolean = false) = SimulatorCatalog(
        packages = listOf(
            SimulatorPackage(
                slug = "tour",
                name = "Tour",
                basePriceCents = 100_000,
                comingSoon = comingSoon,
            ),
        ),
        addons = listOf(SimulatorAddon(key = "heaters", label = "Heater", priceCents = 5_000, perUnit = true)),
        depositPercent = 50,
        extraHourCents = 12_500,
        rentalAgreementVersion = 1,
        slots = emptyList(),
    )

    private fun ready(comingSoon: Boolean = false) = SimulatorBookingUiState(
        catalog = catalog(comingSoon),
        packageSlug = "tour",
        firstName = "Pat",
        lastName = "Golfer",
        email = "pat@example.com",
        phone = "5551234567",
        homeAddress = "1 Fairway",
        homeCity = "Minneapolis",
        homeState = "MN",
        homeZip = "55401",
        address = "1 Fairway",
        city = "Minneapolis",
        stateField = "MN",
        zip = "55401",
        areaChecked = true,
        serviceable = true,
        signatureName = "Pat Golfer",
        damageAuthorized = true,
    )

    @Test
    fun canSubmitRequiresAgreementServiceAreaSignatureAndContact() {
        assertTrue(ready().canSubmit)
        assertFalse(ready().copy(damageAuthorized = false).canSubmit)
        assertFalse(ready().copy(signatureName = " ").canSubmit)
        assertFalse(ready().copy(serviceable = false).canSubmit)
        assertFalse(ready().copy(areaChecked = false).canSubmit)
        assertFalse(ready().copy(firstName = "").canSubmit)
        assertFalse(ready().copy(zip = "123").canSubmit)
        assertFalse(ready().copy(catalog = catalog().copy(rentalAgreementVersion = null)).canSubmit)
        assertFalse(ready(comingSoon = true).canSubmit)
    }

    @Test
    fun comingSoonPackageAndTakenSlotBlockReserve() {
        val taken = ready().copy(eventDate = "2026-07-04", takenByDate = mapOf("2026-07-04" to listOf("morning")))
        assertTrue(taken.isSelectedSlotTaken)
        assertFalse(taken.canSubmit)
        val evening = taken.copy(slot = "evening")
        assertFalse(evening.isSelectedSlotTaken)
        assertTrue(evening.canSubmit)
    }

    @Test
    fun reserveTitleUsesHalfDeposit() {
        assertEquals("Reserve — pay $500 deposit", ready().reserveTitle)
        assertEquals("Reserve with deposit", SimulatorBookingUiState().reserveTitle)
    }

    @Test
    fun fullDayOptionsComeFromCatalogWindow() {
        val state = ready().copy(
            catalog = catalog().copy(
                fullDayStart = com.linkside.app.data.model.SimulatorFullDayStart(earliest = "10:00", latest = "12:00"),
            ),
        )
        assertEquals(listOf("10:00", "11:00", "12:00"), state.fullDayOptions)
    }
}
