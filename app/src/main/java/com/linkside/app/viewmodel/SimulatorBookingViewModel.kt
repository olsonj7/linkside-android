package com.linkside.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.linkside.app.data.model.SimulatorCatalog
import com.linkside.app.data.model.SimulatorCreateBookingRequest
import com.linkside.app.data.model.SimulatorMoney
import com.linkside.app.data.model.SimulatorPackage
import com.linkside.app.data.model.SimulatorPriceEstimate
import com.linkside.app.data.model.SimulatorSelectedAddon
import com.linkside.app.data.model.SimulatorSlot
import com.linkside.app.data.model.SimulatorWeather
import com.linkside.app.data.model.User
import com.linkside.app.data.model.defaultSimulatorSlots
import com.linkside.app.data.model.fullDayStartOptions
import com.linkside.app.data.model.isSimulatorSlotTaken
import com.linkside.app.data.repository.LinksideRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class StripeDepositRequest(
    val clientSecret: String,
    val publishableKey: String,
)

data class SimulatorBookingUiState(
    val catalog: SimulatorCatalog? = null,
    val packageSlug: String = "",
    val eventDate: String = LocalDate.now().plusDays(14).format(DATE_FMT),
    val slot: String = "morning",
    val extraHours: Int = 0,
    val fullDayStart: String = "09:00",
    val selectedAddons: Map<String, Int> = emptyMap(),
    val takenByDate: Map<String, List<String>> = emptyMap(),
    val minLeadDays: Int? = null,
    val earliestBookableDate: String? = null,
    val weather: SimulatorWeather? = null,
    val loadingWeather: Boolean = false,
    val eventName: String = "",
    val eventType: String = "",
    val guestCount: String = "",
    val notes: String = "",
    val locationType: String = "",
    val spaceWidth: String = "",
    val spaceDepth: String = "",
    val spaceHeight: String = "",
    val dimensionsUnknown: Boolean = false,
    val experiences: Set<String> = emptySet(),
    val homeAddress: String = "",
    val homeCity: String = "",
    val homeState: String = "",
    val homeZip: String = "",
    val sameAsHome: Boolean = false,
    val venueName: String = "",
    val address: String = "",
    val city: String = "",
    val stateField: String = "",
    val zip: String = "",
    val checkingArea: Boolean = false,
    val areaChecked: Boolean = false,
    val serviceable: Boolean = false,
    val travelCents: Int = 0,
    val taxRatePercent: Double = 0.0,
    val areaMessage: String? = null,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val discountInput: String = "",
    val applyingDiscount: Boolean = false,
    val appliedDiscountCode: String? = null,
    val discountCents: Int = 0,
    val discountMessage: String? = null,
    val signatureName: String = "",
    val damageAuthorized: Boolean = false,
    val submitting: Boolean = false,
    val errorMessage: String? = null,
    val bookedId: String? = null,
    val goToConfirmation: Boolean = false,
    val pendingPayment: StripeDepositRequest? = null,
) {
    val selectedPackage: SimulatorPackage?
        get() = catalog?.packages?.firstOrNull { it.slug == packageSlug }

    val isFullDay: Boolean get() = slot == "full_day"

    val addonList: List<SimulatorSelectedAddon>
        get() = selectedAddons.map { SimulatorSelectedAddon(it.key, it.value) }

    val estimate: SimulatorPriceEstimate?
        get() {
            val cat = catalog ?: return null
            return cat.estimate(
                packageSlug = packageSlug,
                slot = slot,
                extraHours = extraHours,
                addons = addonList,
                travelCents = travelCents,
                taxRatePercent = taxRatePercent,
                discountCents = discountCents,
            )
        }

    val homeAddressFilled: Boolean
        get() = homeAddress.trim().isNotEmpty() &&
            homeCity.trim().isNotEmpty() &&
            homeState.trim().isNotEmpty() &&
            homeZip.trim().filter { it.isDigit() }.length >= 5

    val takenSlotsForDate: List<String>
        get() = takenByDate[eventDate].orEmpty()

    val isSelectedSlotTaken: Boolean
        get() = isSimulatorSlotTaken(slot, takenSlotsForDate)

    val slotDefs: List<SimulatorSlot>
        get() = catalog?.slots?.takeIf { it.isNotEmpty() } ?: defaultSimulatorSlots()

    val canSubmit: Boolean
        get() = firstName.isNotBlank() && lastName.isNotBlank() &&
            email.isNotBlank() && phone.isNotBlank() &&
            homeAddressFilled &&
            address.isNotBlank() && city.isNotBlank() &&
            stateField.isNotBlank() && zip.filter { it.isDigit() }.length >= 5 &&
            areaChecked && serviceable &&
            signatureName.isNotBlank() && damageAuthorized &&
            !isSelectedSlotTaken &&
            selectedPackage?.isComingSoon != true &&
            catalog?.rentalAgreementVersion != null

    val reserveTitle: String
        get() {
            val deposit = estimate?.depositCents ?: return "Reserve with deposit"
            return "Reserve — pay ${SimulatorMoney.usd(deposit)} deposit"
        }

    val fullDayOptions: List<String>
        get() {
            val start = catalog?.fullDayStart?.earliest ?: "09:00"
            val end = catalog?.fullDayStart?.latest ?: "14:00"
            return fullDayStartOptions(start, end)
        }

    companion object {
        val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}

class SimulatorBookingViewModel(
    private val repository: LinksideRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SimulatorBookingUiState())
    val uiState: StateFlow<SimulatorBookingUiState> = _uiState.asStateFlow()

    private var areaCheckJob: Job? = null
    private var didSetup = false

    fun setup(preselectedPackage: String, user: User?, catalog: SimulatorCatalog?) {
        if (didSetup) return
        didSetup = true
        _uiState.update { state ->
            var slug = preselectedPackage
            val cat = catalog ?: state.catalog
            if (cat?.packages?.firstOrNull { it.slug == slug }?.isComingSoon == true) {
                slug = cat.sortedPackages.firstOrNull { !it.isComingSoon }?.slug ?: slug
            }
            state.copy(
                catalog = cat,
                packageSlug = if (state.packageSlug.isBlank()) slug else state.packageSlug,
                firstName = state.firstName.ifBlank { user?.firstName.orEmpty() },
                lastName = state.lastName.ifBlank { user?.lastName.orEmpty() },
                email = state.email.ifBlank { user?.email.orEmpty() },
                phone = state.phone.ifBlank { user?.phone.orEmpty() },
                homeAddress = state.homeAddress.ifBlank { user?.address.orEmpty() },
                homeCity = state.homeCity.ifBlank { user?.city.orEmpty() },
                homeState = state.homeState.ifBlank { user?.state.orEmpty() },
                homeZip = state.homeZip.ifBlank { user?.zipCode.orEmpty() },
                fullDayStart = cat?.fullDayStart?.earliest ?: state.fullDayStart,
            )
        }
        if (catalog == null) {
            viewModelScope.launch {
                try {
                    val loaded = repository.fetchSimulatorCatalog()
                    _uiState.update { state ->
                        var slug = state.packageSlug.ifBlank { preselectedPackage }
                        if (loaded.packages.firstOrNull { it.slug == slug }?.isComingSoon == true) {
                            slug = loaded.sortedPackages.firstOrNull { !it.isComingSoon }?.slug ?: slug
                        }
                        state.copy(
                            catalog = loaded,
                            packageSlug = slug,
                            fullDayStart = loaded.fullDayStart?.earliest ?: state.fullDayStart,
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
            }
        }
        loadAvailability()
        loadWeather()
    }

    fun setPackageSlug(slug: String) {
        _uiState.update {
            it.copy(packageSlug = slug, appliedDiscountCode = null, discountCents = 0, discountMessage = null)
        }
    }

    fun setEventDate(date: String) {
        _uiState.update { it.copy(eventDate = date, extraHours = 0) }
        loadWeather()
    }

    fun setSlot(slot: String) {
        _uiState.update { it.copy(slot = slot, extraHours = 0) }
    }

    fun setExtraHours(hours: Int) {
        val max = _uiState.value.catalog?.maxExtraHours ?: 2
        _uiState.update { it.copy(extraHours = hours.coerceIn(0, max)) }
    }

    fun setFullDayStart(time: String) {
        _uiState.update { it.copy(fullDayStart = time) }
    }

    fun setAddonQuantity(key: String, quantity: Int) {
        _uiState.update { state ->
            val next = state.selectedAddons.toMutableMap()
            if (quantity <= 0) next.remove(key) else next[key] = quantity
            state.copy(selectedAddons = next)
        }
    }

    fun toggleAddon(key: String) {
        val current = _uiState.value.selectedAddons[key] ?: 0
        setAddonQuantity(key, if (current > 0) 0 else 1)
    }

    fun updateField(transform: (SimulatorBookingUiState) -> SimulatorBookingUiState) {
        _uiState.update(transform)
    }

    fun setSameAsHome(on: Boolean) {
        _uiState.update { it.copy(sameAsHome = on) }
        if (on) syncEventFromHome()
        scheduleAreaCheck()
    }

    fun onHomeChanged(transform: (SimulatorBookingUiState) -> SimulatorBookingUiState) {
        _uiState.update(transform)
        if (_uiState.value.sameAsHome) syncEventFromHome()
    }

    fun onEventLocationChanged(transform: (SimulatorBookingUiState) -> SimulatorBookingUiState) {
        _uiState.update(transform)
        scheduleAreaCheck()
        if (_uiState.value.zip.filter { it.isDigit() }.length >= 5) loadWeather()
    }

    fun toggleExperience(key: String) {
        _uiState.update { state ->
            val next = state.experiences.toMutableSet()
            if (!next.add(key)) next.remove(key)
            state.copy(experiences = next)
        }
    }

    fun applyDiscount() {
        val state = _uiState.value
        val code = state.discountInput.trim()
        if (code.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(applyingDiscount = true, discountMessage = null) }
            try {
                val (applied, cents) = repository.validateSimulatorDiscount(
                    code = code,
                    packageSlug = state.packageSlug,
                    addons = state.addonList,
                    slot = state.slot,
                    extraHours = if (state.isFullDay) 0 else state.extraHours,
                )
                _uiState.update {
                    it.copy(
                        applyingDiscount = false,
                        appliedDiscountCode = applied,
                        discountCents = cents,
                        discountMessage = "Code $applied applied — ${SimulatorMoney.usd(cents)} off.",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        applyingDiscount = false,
                        appliedDiscountCode = null,
                        discountCents = 0,
                        discountMessage = e.message,
                    )
                }
            }
        }
    }

    fun reserve() {
        val state = _uiState.value
        val agreementVersion = state.catalog?.rentalAgreementVersion
        if (agreementVersion == null) {
            _uiState.update { it.copy(errorMessage = "The rental agreement is unavailable right now. Please try again.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(submitting = true, errorMessage = null) }
            val draft = SimulatorCreateBookingRequest(
                packageSlug = state.packageSlug,
                firstName = state.firstName.trim(),
                lastName = state.lastName.trim(),
                email = state.email.trim(),
                phone = state.phone,
                eventDate = state.eventDate,
                slot = state.slot,
                extraHours = if (state.isFullDay) 0 else state.extraHours,
                address = state.address,
                city = state.city,
                state = state.stateField,
                zip = state.zip,
                addons = state.addonList,
                agreementSignatureName = state.signatureName,
                agreementVersion = agreementVersion,
                damageAuthorization = state.damageAuthorized,
                eventName = state.eventName.trim().ifBlank { null },
                eventType = state.eventType.ifBlank { null },
                startTime = if (state.isFullDay) state.fullDayStart else null,
                guestCount = state.guestCount.trim().toIntOrNull(),
                venueName = state.venueName.trim().ifBlank { null },
                notes = state.notes.trim().ifBlank { null },
                discountCode = state.appliedDiscountCode,
                homeAddress = state.homeAddress.trim().ifBlank { null },
                homeCity = state.homeCity.trim().ifBlank { null },
                homeState = state.homeState.trim().ifBlank { null },
                homeZip = state.homeZip.trim().ifBlank { null },
                locationType = state.locationType.ifBlank { null },
                spaceWidth = if (state.dimensionsUnknown) null else state.spaceWidth.toDoubleOrNull(),
                spaceDepth = if (state.dimensionsUnknown) null else state.spaceDepth.toDoubleOrNull(),
                spaceHeight = if (state.dimensionsUnknown) null else state.spaceHeight.toDoubleOrNull(),
                dimensionsUnknown = if (state.dimensionsUnknown) true else null,
                experiences = state.experiences.takeIf { it.isNotEmpty() }?.toList(),
            )
            try {
                val (bookingId, bypassed) = repository.createSimulatorBooking(draft)
                _uiState.update { it.copy(bookedId = bookingId) }
                if (bypassed) {
                    _uiState.update { it.copy(submitting = false, goToConfirmation = true) }
                    return@launch
                }
                startPayment(bookingId)
            } catch (e: Exception) {
                _uiState.update { it.copy(submitting = false, errorMessage = e.message) }
            }
        }
    }

    fun onPaymentCompleted() {
        _uiState.update { it.copy(submitting = false, pendingPayment = null, goToConfirmation = true) }
    }

    fun onPaymentCanceled() {
        _uiState.update { it.copy(submitting = false, pendingPayment = null) }
    }

    fun onPaymentFailed(message: String) {
        _uiState.update { it.copy(submitting = false, pendingPayment = null, errorMessage = message) }
    }

    fun consumeConfirmation() {
        _uiState.update { it.copy(goToConfirmation = false) }
    }

    private suspend fun startPayment(bookingId: String) {
        try {
            val (secret, key, _) = repository.simulatorBookingPaymentSheet(bookingId)
            _uiState.update { it.copy(pendingPayment = StripeDepositRequest(secret, key)) }
        } catch (e: Exception) {
            _uiState.update { it.copy(submitting = false, errorMessage = e.message) }
        }
    }

    private fun loadAvailability() {
        viewModelScope.launch {
            val from = LocalDate.now().format(SimulatorBookingUiState.DATE_FMT)
            val to = LocalDate.now().plusDays(180).format(SimulatorBookingUiState.DATE_FMT)
            try {
                val result = repository.fetchSimulatorAvailability(from, to)
                _uiState.update { state ->
                    var date = state.eventDate
                    val earliest = result.earliestBookableDate
                    if (earliest != null && date < earliest) date = earliest
                    state.copy(
                        takenByDate = result.taken,
                        minLeadDays = result.minLeadDays,
                        earliestBookableDate = earliest,
                        eventDate = date,
                    )
                }
            } catch (_: Exception) {
                // Calendar still works without decorations.
            }
        }
    }

    private fun loadWeather() {
        val state = _uiState.value
        val zip = state.zip.filter { it.isDigit() }
        if (zip.length < 5) {
            _uiState.update { it.copy(weather = null, loadingWeather = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loadingWeather = true) }
            val weather = repository.fetchSimulatorWeather(zip, _uiState.value.eventDate)
            _uiState.update { it.copy(weather = weather, loadingWeather = false) }
        }
    }

    private fun syncEventFromHome() {
        val s = _uiState.value
        if (!s.sameAsHome) return
        _uiState.update {
            it.copy(
                address = s.homeAddress,
                city = s.homeCity,
                stateField = s.homeState,
                zip = s.homeZip,
            )
        }
        scheduleAreaCheck()
        loadWeather()
    }

    private fun scheduleAreaCheck() {
        areaCheckJob?.cancel()
        _uiState.update {
            it.copy(
                areaChecked = false,
                serviceable = false,
                travelCents = 0,
                taxRatePercent = 0.0,
                areaMessage = null,
            )
        }
        val zipDigits = _uiState.value.zip.filter { it.isDigit() }
        if (zipDigits.length < 5) return
        areaCheckJob = viewModelScope.launch {
            delay(600)
            checkServiceArea()
        }
    }

    private suspend fun checkServiceArea() {
        val state = _uiState.value
        _uiState.update { it.copy(checkingArea = true, areaMessage = null) }
        try {
            val quote = repository.simulatorTravelQuote(
                zip = state.zip,
                address = state.address,
                city = state.city,
                state = state.stateField,
            )
            val milesText = quote.miles?.let { " (~${it.toInt()} mi from base)" }.orEmpty()
            val message = when {
                !quote.serviceable ->
                    "Sorry — ZIP ${state.zip} is outside our service area$milesText. We currently serve the ${quote.regionLabel}."
                quote.travelCents > 0 ->
                    "Travel fee: ${SimulatorMoney.usd(quote.travelCents)}$milesText. Added to your total below."
                quote.unknown -> null
                else -> "Within our free travel radius$milesText — no travel fee."
            }
            _uiState.update {
                it.copy(
                    checkingArea = false,
                    areaChecked = true,
                    serviceable = quote.serviceable,
                    travelCents = if (quote.serviceable) quote.travelCents else 0,
                    taxRatePercent = quote.taxRatePercent ?: 0.0,
                    areaMessage = message,
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(checkingArea = false, areaChecked = false, areaMessage = e.message)
            }
        }
    }

    class Factory(
        private val repository: LinksideRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SimulatorBookingViewModel(repository) as T
    }
}
