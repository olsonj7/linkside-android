package com.linkside.app.data.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class SimulatorPackage(
    val slug: String,
    val name: String,
    val subtitle: String = "",
    val tagline: String? = null,
    val recommendedFor: List<String>? = null,
    val minWidthFt: Double? = null,
    val minDepthFt: Double? = null,
    val minHeightFt: Double? = null,
    val indoorAllowed: Boolean? = null,
    val outdoorAllowed: Boolean? = null,
    val enclosure: String? = null,
    val basePriceCents: Int = 0,
    val includedAddons: List<String>? = null,
    val features: List<String> = emptyList(),
    val mostPopular: Boolean = false,
    val imageUrl: String? = null,
    val displayOrder: Int = 0,
    val comingSoon: Boolean? = null,
) {
    val isComingSoon: Boolean get() = comingSoon == true
}

data class SimulatorAddon(
    val key: String,
    val label: String,
    val description: String = "",
    val priceCents: Int = 0,
    val perUnit: Boolean = false,
    val unitLabel: String? = null,
    val imageUrl: String? = null,
)

data class SimulatorGame(
    val key: String,
    val name: String,
    val description: String = "",
)

data class SimulatorEventType(
    val key: String,
    val label: String,
)

data class SimulatorExperience(
    val key: String,
    val label: String,
)

data class SimulatorSlot(
    val key: String,
    val label: String,
    val baseStart: String? = null,
    val baseEnd: String? = null,
    val hours: Int? = null,
    val extend: String? = null,
    val maxExtraHours: Int? = null,
)

data class SimulatorCancellationPolicy(
    val version: Int = 1,
    val summary: String = "",
)

data class SimulatorTravelPolicy(
    val regionLabel: String = "",
    val baseZip: String = "",
    val freeRadiusMiles: Double = 0.0,
    val maxServiceRadiusMiles: Double = 0.0,
    val travelFeeCents: Int = 0,
)

data class SimulatorFullDayStart(
    val earliest: String = "09:00",
    val latest: String = "14:00",
)

data class SimulatorCatalog(
    val packages: List<SimulatorPackage> = emptyList(),
    val addons: List<SimulatorAddon> = emptyList(),
    val games: List<SimulatorGame> = emptyList(),
    val eventTypes: List<SimulatorEventType> = emptyList(),
    val experiences: List<SimulatorExperience> = emptyList(),
    val includedHours: Int = 4,
    val depositPercent: Int = 50,
    val cancellationPolicy: SimulatorCancellationPolicy = SimulatorCancellationPolicy(),
    val travelPolicy: SimulatorTravelPolicy? = null,
    val rentalAgreementVersion: Int? = null,
    val slots: List<SimulatorSlot>? = null,
    val extraHourCents: Int? = null,
    val maxExtraHours: Int? = null,
    val fullDayHours: Int? = null,
    val fullDayStart: SimulatorFullDayStart? = null,
    val fullDayMultiplier: Double? = null,
    val supportPhone: String? = null,
) {
    val sortedPackages: List<SimulatorPackage>
        get() = packages.sortedBy { it.displayOrder }

    fun estimate(
        packageSlug: String,
        slot: String,
        extraHours: Int,
        addons: List<SimulatorSelectedAddon>,
        travelCents: Int,
        taxRatePercent: Double,
        discountCents: Int,
    ): SimulatorPriceEstimate {
        val e = SimulatorPriceEstimate()
        val pkg = packages.firstOrNull { it.slug == packageSlug } ?: return e
        val isFullDay = slot == "full_day"
        val mult = fullDayMultiplier ?: 1.8
        e.baseCents = if (isFullDay) (pkg.basePriceCents * mult).roundToInt() else pkg.basePriceCents
        val clampedExtra = if (isFullDay) 0 else extraHours.coerceIn(0, maxExtraHours ?: 2)
        e.extraHoursCents = clampedExtra * (extraHourCents ?: 0)
        val included = pkg.includedAddons.orEmpty()
        for (sel in addons) {
            val def = this.addons.firstOrNull { it.key == sel.key } ?: continue
            val qty = if (def.perUnit) sel.quantity.coerceIn(1, 24) else 1
            val unit = if (def.key in included) 0 else def.priceCents
            e.addonsCents += unit * qty
        }
        e.travelCents = max(0, travelCents)
        val discountable = e.baseCents + e.extraHoursCents + e.addonsCents
        e.discountCents = max(0, min(discountCents, discountable))
        val subtotal = max(0, discountable - e.discountCents) + e.travelCents
        e.taxCents = (subtotal * max(0.0, taxRatePercent) / 100.0).roundToInt()
        e.totalCents = subtotal + e.taxCents
        e.depositCents = (e.totalCents * depositPercent / 100.0).roundToInt()
        e.balanceCents = e.totalCents - e.depositCents
        return e
    }
}

data class SimulatorTravelQuote(
    val ok: Boolean = false,
    val serviceable: Boolean = false,
    val unknown: Boolean = false,
    val travelCents: Int = 0,
    val miles: Double? = null,
    val minutes: Double? = null,
    val regionLabel: String = "",
    val maxServiceRadiusMiles: Double = 0.0,
    val taxRatePercent: Double? = null,
)

data class SimulatorWeather(
    val available: Boolean = false,
    val reason: String? = null,
    val highF: Double? = null,
    val lowF: Double? = null,
    val rain: Double? = null,
    val wind: Double? = null,
    val summary: String? = null,
)

data class SimulatorBookingAddon(
    val key: String,
    val label: String = "",
    val quantity: Int = 1,
    val unitPriceCents: Int = 0,
    val lineCents: Int = 0,
)

data class SimulatorBooking(
    val id: String,
    val userId: String? = null,
    val packageSlug: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String? = null,
    val company: String? = null,
    val eventName: String? = null,
    val eventType: String? = null,
    val eventDate: String = "",
    val slot: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val extraHours: Int? = null,
    val durationHours: Double? = null,
    val guestCount: Int? = null,
    val venueName: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val zip: String? = null,
    val notes: String? = null,
    val basePriceCents: Int = 0,
    val addonsTotalCents: Int = 0,
    val totalPriceCents: Int = 0,
    val depositCents: Int = 0,
    val balanceCents: Int = 0,
    val depositPercent: Int = 0,
    val status: String = "pending_deposit",
    val depositPaid: Boolean = false,
    val balancePaid: Boolean = false,
    val balancePrepaidCents: Int? = null,
    val travelCents: Int? = null,
    val taxCents: Int? = null,
    val taxRatePercent: Double? = null,
    val discountCents: Int? = null,
    val createdAt: Double? = null,
    val addons: List<SimulatorBookingAddon>? = null,
    val agreementSignatureName: String? = null,
    val damageAuthorization: Boolean? = null,
    val deliverySignatureUrl: String? = null,
    val deliverySignedName: String? = null,
    val deliverySignedAt: Double? = null,
) {
    val statusLabel: String
        get() = when (status) {
            "pending_deposit" -> "Awaiting deposit"
            "deposit_paid" -> "Deposit paid"
            "confirmed" -> "Confirmed"
            "balance_paid" -> "Paid in full"
            "completed" -> "Completed"
            "cancelled" -> "Cancelled"
            else -> status.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
}

data class SimulatorSelectedAddon(
    val key: String,
    val quantity: Int,
)

data class SimulatorPriceEstimate(
    var baseCents: Int = 0,
    var extraHoursCents: Int = 0,
    var addonsCents: Int = 0,
    var travelCents: Int = 0,
    var discountCents: Int = 0,
    var taxCents: Int = 0,
    var totalCents: Int = 0,
    var depositCents: Int = 0,
    var balanceCents: Int = 0,
)

data class SimulatorAvailabilityResponse(
    val taken: Map<String, List<String>> = emptyMap(),
    val unavailableDates: List<String> = emptyList(),
    val minLeadDays: Int? = null,
    val earliestBookableDate: String? = null,
)

data class SimulatorBookingsListResponse(
    val bookings: List<SimulatorBooking> = emptyList(),
)

data class SimulatorBookingResponse(
    val booking: SimulatorBooking? = null,
    val error: String? = null,
)

data class SimulatorCreateBookingResponse(
    val bookingId: String? = null,
    val bypassed: Boolean? = null,
    val error: String? = null,
)

data class DeliverySignatureRequest(
    val signatureDataUrl: String,
    val signedName: String,
)

data class CrashReportRequest(
    val buildVersion: String,
    val osVersion: String,
    val platform: String = "android",
    val callStack: String,
)

data class SimulatorDiscountRequest(
    val code: String,
    val packageSlug: String,
    val addons: List<SimulatorSelectedAddon>,
    val slot: String,
    val extraHours: Int,
)

data class SimulatorDiscountResponse(
    val ok: Boolean = false,
    val code: String = "",
    val discountType: String = "",
    val discountCents: Int = 0,
    val error: String? = null,
)

data class SimulatorPaymentSheetResponse(
    val ok: Boolean = false,
    val paymentIntentClientSecret: String? = null,
    val publishableKey: String? = null,
    val depositCents: Int = 0,
    val error: String? = null,
)

data class SimulatorCheckoutUrlResponse(
    val ok: Boolean = false,
    val url: String? = null,
    val error: String? = null,
)

data class SimulatorCreateBookingRequest(
    val packageSlug: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val eventDate: String,
    val slot: String,
    val extraHours: Int,
    val address: String,
    val city: String,
    val state: String,
    val zip: String,
    val addons: List<SimulatorSelectedAddon>,
    val agreementSignatureName: String,
    val agreementVersion: Int,
    val damageAuthorization: Boolean,
    val eventName: String? = null,
    val eventType: String? = null,
    val startTime: String? = null,
    val guestCount: Int? = null,
    val venueName: String? = null,
    val notes: String? = null,
    val discountCode: String? = null,
    val homeAddress: String? = null,
    val homeCity: String? = null,
    val homeState: String? = null,
    val homeZip: String? = null,
    val locationType: String? = null,
    val spaceWidth: Double? = null,
    val spaceDepth: Double? = null,
    val spaceHeight: Double? = null,
    val dimensionsUnknown: Boolean? = null,
    val experiences: List<String>? = null,
)

object SimulatorMoney {
    fun usd(cents: Int, showCents: Boolean = false): String {
        val fmt = NumberFormat.getCurrencyInstance(Locale.US)
        fmt.maximumFractionDigits = if (showCents) 2 else 0
        fmt.minimumFractionDigits = if (showCents) 2 else 0
        return fmt.format(cents / 100.0)
    }
}

fun defaultSimulatorSlots(): List<SimulatorSlot> = listOf(
    SimulatorSlot(key = "morning", label = "Morning", baseStart = "11:00", baseEnd = "15:00", hours = 4, extend = "before"),
    SimulatorSlot(key = "evening", label = "Evening", baseStart = "18:00", baseEnd = "22:00", hours = 4, extend = "after"),
    SimulatorSlot(key = "full_day", label = "Full day", hours = 8),
)

fun isSimulatorSlotTaken(slot: String, taken: List<String>): Boolean {
    if (taken.contains(slot)) return true
    if (slot == "full_day") return taken.isNotEmpty()
    return taken.contains("full_day")
}

fun simulatorDayStatus(taken: List<String>): String {
    if (taken.isEmpty()) return "available"
    if (taken.contains("full_day") || (taken.contains("morning") && taken.contains("evening"))) return "booked"
    return "partial"
}

fun formatSimulatorClock(time: String, upper: Boolean = false, compact: Boolean = false): String {
    val parts = time.split(":")
    if (parts.size < 2) return time
    val hour = parts[0].toIntOrNull() ?: return time
    val minute = parts[1].toIntOrNull() ?: return time
    val normalized = ((hour % 24) + 24) % 24
    val displayHour = if (normalized % 12 == 0) 12 else normalized % 12
    val minutes = if (minute == 0) "" else String.format(":%02d", minute)
    val suffix = if (normalized < 12) if (upper) "AM" else "am" else if (upper) "PM" else "pm"
    val spacer = if (compact) "" else " "
    return "$displayHour$minutes$spacer$suffix"
}

fun addSimulatorHours(hm: String, hours: Int): String {
    val parts = hm.split(":").map { it.toIntOrNull() ?: 0 }
    val h = (parts.firstOrNull() ?: 0) + hours
    val m = if (parts.size > 1) parts[1] else 0
    return String.format("%02d:%02d", h, m)
}

fun simulatorSlotWindowText(slot: SimulatorSlot, extra: Int): String {
    val start = slot.baseStart ?: return slot.label
    val end = slot.baseEnd ?: return slot.label
    return if (slot.extend == "before") {
        "${formatSimulatorClock(addSimulatorHours(start, -extra), compact = true)}–${formatSimulatorClock(end, compact = true)}"
    } else {
        "${formatSimulatorClock(start, compact = true)}–${formatSimulatorClock(addSimulatorHours(end, extra), compact = true)}"
    }
}

fun fullDayStartOptions(earliest: String, latest: String): List<String> {
    fun toMin(t: String): Int {
        val parts = t.split(":").map { it.toIntOrNull() ?: 0 }
        return (parts.firstOrNull() ?: 0) * 60 + if (parts.size > 1) parts[1] else 0
    }
    val opts = mutableListOf<String>()
    var m = toMin(earliest)
    val end = toMin(latest)
    while (m <= end) {
        opts.add(String.format("%02d:%02d", m / 60, m % 60))
        m += 60
    }
    return opts.ifEmpty { listOf(earliest) }
}

fun formatFeet(value: Double): String =
    if (value == value.toInt().toDouble()) value.toInt().toString() else String.format("%.1f", value)

fun simulatorSlotLabel(slot: String): String = when (slot) {
    "morning" -> "Morning"
    "evening" -> "Evening"
    "full_day" -> "Full day"
    else -> slot.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

fun simulatorBookingSlotText(booking: SimulatorBooking): String {
    val slot = booking.slot ?: return ""
    val label = simulatorSlotLabel(slot)
    val start = booking.startTime
    val end = booking.endTime
    return if (!start.isNullOrBlank() && !end.isNullOrBlank()) {
        "$label · ${formatSimulatorClock(start, upper = true)}–${formatSimulatorClock(end, upper = true)}"
    } else {
        label
    }
}
