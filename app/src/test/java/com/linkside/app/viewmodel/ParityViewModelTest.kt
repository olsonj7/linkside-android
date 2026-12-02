package com.linkside.app.viewmodel

import com.linkside.app.TestFixtures
import com.linkside.app.data.model.ExpoStatus
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.repository.LinksideRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalCoroutinesApi::class)
class ParityViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setMain() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun teeTimeHomeFiltersCurrentRoundNextUpAndPrevious() {
        val now = Instant.now()
        val current = TestFixtures.teeTime(id = "cur", instant = now.minus(2, ChronoUnit.HOURS), status = "yes")
        val next = TestFixtures.teeTime(id = "next", instant = now.plus(10, ChronoUnit.HOURS), status = "yes")
        val previous = TestFixtures.teeTime(id = "prev", instant = now.minus(8, ChronoUnit.HOURS), status = "yes")
        val declined = TestFixtures.teeTime(id = "no", instant = now.plus(10, ChronoUnit.HOURS), status = "no")
        val repo = mockk<LinksideRepository>()
        coEvery { repo.fetchTeeTimes() } returns listOf(current, next, previous, declined)
        coEvery { repo.fetchRoundScores() } returns emptyMap()
        val vm = TeeTimeViewModel(repo)
        vm.currentUser = TestFixtures.user
        vm.loadTeeTimes()

        val user = TestFixtures.user
        assertEquals(listOf("cur"), vm.currentRoundTeeTimes(user).map { it.id })
        assertEquals("next", vm.nextUpTeeTime(user)?.id)
        assertEquals(listOf("prev"), vm.previousTeeTimes(user).map { it.id })
        assertTrue(vm.uiState.value.teeTimes.any { it.id == "no" && it.isActiveDeclined(user) })
        assertFalse(vm.nextUpTeeTime(user)?.isDeclinedBy(user) == true)
    }

    @Test
    fun expoJoinAndSpinTokenUpdateState() {
        val repo = mockk<LinksideRepository>()
        coEvery { repo.joinExpo("booth") } returns ExpoStatus(joined = true, inviteCount = 2, qualified = false)
        coEvery { repo.claimExpoSpinToken("booth") } returns "SPIN-9"
        val vm = ExpoViewModel(repo)
        vm.join(" booth ")
        assertEquals(2, vm.uiState.value.status?.inviteCount)
        assertFalse(vm.uiState.value.isLoading)
        vm.claimSpinToken()
        assertEquals("SPIN-9", vm.uiState.value.status?.spinToken)
        assertTrue(vm.uiState.value.status?.qualified == true)
        coVerify { repo.joinExpo("booth") }
        coVerify { repo.claimExpoSpinToken("booth") }
    }

    @Test
    fun expoJoinBlankEventIdIsNoOp() {
        val repo = mockk<LinksideRepository>(relaxed = true)
        val vm = ExpoViewModel(repo)
        vm.join("  ")
        coVerify(exactly = 0) { repo.joinExpo(any()) }
        assertNull(vm.uiState.value.status)
    }

    @Test
    fun expoJoinFailureSurfacesMessage() {
        val repo = mockk<LinksideRepository>()
        coEvery { repo.joinExpo("booth") } throws IllegalStateException("offline")
        val vm = ExpoViewModel(repo)
        vm.join("booth")
        assertEquals("offline", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun adminLoadsBookingsAndSavesSignature() {
        val initial = TestFixtures.booking(id = "b1", status = "deposit_paid")
        val signed = initial.copy(
            deliverySignedAt = 1_700_000_000_000.0,
            deliverySignedName = "Pat Golfer",
            deliverySignatureUrl = "data:image/png;base64,abc",
        )
        val repo = mockk<LinksideRepository>()
        coEvery { repo.adminFetchSimulatorBookings() } returns listOf(initial)
        coEvery { repo.adminFetchSimulatorBooking("b1") } returns initial
        coEvery {
            repo.adminSubmitDeliverySignature("b1", "data:image/png;base64,abc", "Pat Golfer")
        } returns signed
        val vm = AdminViewModel(repo)
        vm.loadBookings()
        assertEquals(1, vm.uiState.value.bookings.size)
        vm.loadBooking("b1", initial)
        var captured: SimulatorBooking? = null
        vm.submitDeliverySignature("b1", "data:image/png;base64,abc", "Pat Golfer") { captured = it }
        assertEquals("Pat Golfer", captured?.deliverySignedName)
        assertEquals("Pat Golfer", vm.uiState.value.selectedBooking?.deliverySignedName)
        assertFalse(vm.uiState.value.isSubmitting)
    }

    @Test
    fun disableAutopilotFlagLivesOnTeeTime() {
        val armed = TestFixtures.teeTime(autopilotEnabled = true)
        assertTrue(armed.autopilotEnabled)
        assertFalse(armed.copy(autopilotEnabled = false).autopilotEnabled)
        assertEquals(InviteStatus.YES, armed.myInviteStatus(TestFixtures.user))
    }
}
