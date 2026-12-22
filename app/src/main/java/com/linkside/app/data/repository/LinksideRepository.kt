package com.linkside.app.data.repository

import com.linkside.app.data.api.LinksideApi
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.api.runApi
import com.linkside.app.data.model.AddInvitesRequest
import com.linkside.app.data.model.AddInvitesResponse
import com.linkside.app.data.model.ContactStatus
import com.linkside.app.data.model.ContactStatusRequest
import com.linkside.app.data.model.CreateFriendGroupRequest
import com.linkside.app.data.model.CreateOutingRequest
import com.linkside.app.data.model.CreateOutingResult
import com.linkside.app.data.model.CreateGolfTripRequest
import com.linkside.app.data.model.CreateGolfTripResult
import com.linkside.app.data.model.TripPaymentIntentRequest
import com.linkside.app.data.model.TripPaymentIntentResponse
import com.linkside.app.data.model.TripUpdateStatusRequest
import com.linkside.app.data.model.UpdateGolfTripRequest
import com.linkside.app.data.model.Outing
import com.linkside.app.data.model.OutingAssignRequest
import com.linkside.app.data.model.OutingRemoveInviteRequest
import com.linkside.app.data.model.OutingRsvpRequest
import com.linkside.app.data.model.UpdateOutingRequest
import com.linkside.app.data.model.ConvertIdeaThreadRequest
import com.linkside.app.data.model.CreateIdeaThreadRequest
import com.linkside.app.data.model.AutopilotConfig
import com.linkside.app.data.model.CreateTeeTimeRequest
import com.linkside.app.data.model.DeliverySignatureRequest
import com.linkside.app.data.model.SwingAnalyzeRequest
import com.linkside.app.data.model.SwingAnalysisResult
import com.linkside.app.data.model.SwingFrame
import com.linkside.app.data.model.ExpoJoinRequest
import com.linkside.app.data.model.ExpoStatus
import com.linkside.app.data.model.ReorderFriendGroupsRequest
import com.linkside.app.data.model.DeviceTokenRequest
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.FriendGroup
import com.linkside.app.data.model.FriendPayload
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.GolfTrip
import com.linkside.app.data.model.IdeaMessage
import com.linkside.app.data.model.Poll
import com.linkside.app.data.model.IdeaThread
import com.linkside.app.data.model.InvitePayload
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.AppNotification
import com.linkside.app.data.model.OptInMessageRequest
import com.linkside.app.data.model.Photo
import com.linkside.app.data.model.RemoveInviteRequest
import com.linkside.app.data.model.RoundSummary
import com.linkside.app.data.model.SaveGolfersRequest
import com.linkside.app.data.model.SaveRoundScoreRequest
import com.linkside.app.data.model.SendInvitesResponse
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.TeeTimeDates
import com.linkside.app.data.model.TeeTimeResponse
import com.linkside.app.data.model.TeeTimeChatMessage
import com.linkside.app.data.model.TeeTimeScorecard
import com.linkside.app.data.model.AddTournamentParticipantsRequest
import com.linkside.app.data.model.CreateTournamentProductRequest
import com.linkside.app.data.model.CreateTournamentRequest
import com.linkside.app.data.model.MyTeamResponse
import com.linkside.app.data.model.SendTournamentInvitesRequest
import com.linkside.app.data.model.SendTournamentInvitesResponse
import com.linkside.app.data.model.SetParticipantPaymentRequest
import com.linkside.app.data.model.TeamInvitePayload
import com.linkside.app.data.model.TeamInviteRequest
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentAnnouncement
import com.linkside.app.data.model.TournamentInvitePayload
import com.linkside.app.data.model.TournamentParticipant
import com.linkside.app.data.model.TournamentPaymentIntentRequest
import com.linkside.app.data.model.TournamentPaymentIntentResponse
import com.linkside.app.data.model.TournamentPrizeHole
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.data.model.TournamentRegisterRequest
import com.linkside.app.data.model.TournamentRegisterResponse
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.data.model.UpdateTeamNameRequest
import com.linkside.app.data.model.UpdateTournamentRequest
import com.linkside.app.data.model.TripChatMessage
import com.linkside.app.data.model.SendIdeaMessageRequest
import com.linkside.app.data.model.SendTripMessageRequest
import com.linkside.app.data.model.SendTeeTimeMessageRequest
import com.linkside.app.data.model.MarkNotificationsReadRequest
import com.linkside.app.data.model.TripPaymentRequest
import com.linkside.app.data.model.TeamNameRequest
import com.linkside.app.data.model.TripRsvpRequest
import com.linkside.app.data.model.UpdateFriendGroupRequest
import com.linkside.app.data.model.UpdateInviteStatusRequest
import com.linkside.app.data.model.UpdateTeeTimeRequest
import com.linkside.app.data.model.WeatherFunSummaryRequest
import com.linkside.app.data.model.CourseSpecCandidate
import com.linkside.app.data.model.CourseSpecsCheck
import com.linkside.app.data.model.GolfStats
import com.linkside.app.data.model.ManualScorecardRequest
import com.linkside.app.data.model.ScorecardBatchRequest
import com.linkside.app.data.model.CreateWolfGameRequest
import com.linkside.app.data.model.LinkWolfPlayerRequest
import com.linkside.app.data.model.SaveWolfHoleRequest
import com.linkside.app.data.model.ScorecardHole
import com.linkside.app.data.model.ScorecardPlayerDraft
import com.linkside.app.data.model.ScorecardScanRequest
import com.linkside.app.data.model.WolfGameResponse
import com.linkside.app.data.model.ScorecardSpecs
import com.linkside.app.data.model.SelectCourseSpecsRequest
import com.linkside.app.data.model.toPayload
import com.linkside.app.data.model.SimulatorAvailabilityResponse
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.SimulatorCatalog
import com.linkside.app.data.model.SimulatorCreateBookingRequest
import com.linkside.app.data.model.SimulatorDiscountRequest
import com.linkside.app.data.model.SimulatorSelectedAddon
import com.linkside.app.data.model.SimulatorTravelQuote
import com.linkside.app.data.model.SimulatorWeather
import com.linkside.app.data.api.ApiException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant

class LinksideRepository(
    private val api: LinksideApi,
) {
    suspend fun fetchSavedGolfers(): List<Friend> {
        val response = runApi { api.fetchSavedGolfers() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch golfers")
        return response.golfers.orEmpty()
    }

    suspend fun saveGolfers(golfers: List<Friend>) {
        runApi {
            api.saveGolfers(
                SaveGolfersRequest(golfers.map { it.toPayload().copy(phone = PhoneUtils.normalizePhone(it.phone)) }),
            )
        }
    }

    suspend fun fetchFriendGroups(): List<FriendGroup> {
        val response = runApi { api.fetchFriendGroups() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch groups")
        return response.groups.orEmpty()
    }

    suspend fun createFriendGroup(name: String, members: List<Friend>): FriendGroup {
        val response = runApi {
            api.createFriendGroup(
                CreateFriendGroupRequest(
                    name = name.trim(),
                    members = members.map { it.toPayload().copy(phone = PhoneUtils.normalizePhone(it.phone)) },
                ),
            )
        }
        if (!response.ok || response.group == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create group")
        }
        return response.group
    }

    suspend fun updateFriendGroup(group: FriendGroup): FriendGroup {
        val response = runApi {
            api.updateFriendGroup(
                group.id.trim(),
                UpdateFriendGroupRequest(
                    name = group.name.trim(),
                    members = group.members.map { it.toPayload().copy(phone = PhoneUtils.normalizePhone(it.phone)) },
                ),
            )
        }
        if (!response.ok || response.group == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update group")
        }
        return response.group
    }

    suspend fun deleteFriendGroup(id: String) {
        val response = runApi { api.deleteFriendGroup(id.trim()) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to delete group")
        }
    }

    suspend fun reorderFriendGroups(orderedIds: List<String>): List<FriendGroup> {
        val response = runApi { api.reorderFriendGroups(ReorderFriendGroupsRequest(orderedIds)) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to reorder groups")
        }
        return response.groups.orEmpty()
    }

    suspend fun checkContactStatuses(phones: List<String>): Map<String, ContactStatus> {
        if (phones.isEmpty()) return emptyMap()
        val normalized = phones.map { PhoneUtils.normalizePhone(it) }
        val response = runApi { api.checkContactStatuses(ContactStatusRequest(normalized)) }
        return response.statuses.mapValues { (_, value) ->
            ContactStatus(registered = value.registered, optedIn = value.optedIn)
        }
    }

    suspend fun getOptInMessage(phone: String, name: String, hostName: String?): ManualInvite {
        val response = runApi {
            api.getOptInMessage(
                OptInMessageRequest(
                    phone = PhoneUtils.normalizePhone(phone),
                    name = name,
                    hostName = hostName,
                ),
            )
        }
        if (!response.ok || response.message.isBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to prepare invite")
        }
        return response
    }

    suspend fun fetchTeeTimes(): List<TeeTime> {
        val response = runApi { api.fetchTeeTimes() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException("Failed to fetch tee times")
        return response.teeTimes.sortedBy { it.parsedInstant() ?: Instant.EPOCH }
    }

    suspend fun fetchTeeTime(id: String): TeeTime {
        val response = runApi { api.fetchTeeTime(id) }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch tee time")
        }
        return response.teeTime
    }

    suspend fun createTeeTime(
        courseName: String,
        courseId: String?,
        date: Instant,
        golfersNeeded: Int,
        invites: List<Friend>,
        timeMode: String = "specific",
        timeWindows: List<String> = emptyList(),
        playFormat: String? = null,
        greenFee: Double? = null,
        holesCount: Int = 18,
        roundName: String? = null,
        sendInvites: Boolean = true,
        autopilotEnabled: Boolean = false,
        autopilotIntervalHours: Int? = null,
        autopilotGroupIds: List<String> = emptyList(),
    ): TeeTimeResponse {
        val response = runApi {
            api.createTeeTime(
                CreateTeeTimeRequest(
                    courseName = courseName,
                    courseId = courseId.orEmpty(),
                    date = TeeTimeDates.format(date),
                    golfersNeeded = golfersNeeded,
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                    timeMode = timeMode,
                    timeWindows = timeWindows,
                    playFormat = playFormat,
                    greenFee = greenFee,
                    holesCount = holesCount,
                    roundName = roundName?.trim()?.takeIf { it.isNotEmpty() }?.take(60),
                    sendInvites = sendInvites,
                    autopilot = if (autopilotEnabled && autopilotGroupIds.isNotEmpty()) {
                        AutopilotConfig(
                            enabled = true,
                            intervalHours = autopilotIntervalHours ?: 24,
                            groupIds = autopilotGroupIds,
                        )
                    } else {
                        null
                    },
                ),
            )
        }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException("Failed to create tee time")
        }
        return response
    }

    suspend fun updateTeeTime(
        id: String,
        date: Instant,
        golfersNeeded: Int,
        timeMode: String,
        timeWindows: List<String>,
        playFormat: String?,
        greenFee: Double?,
        holesCount: Int? = null,
        roundName: String? = null,
    ): TeeTime {
        val response = runApi {
            api.updateTeeTime(
                id,
                UpdateTeeTimeRequest(
                    date = TeeTimeDates.format(date),
                    golfersNeeded = golfersNeeded,
                    timeMode = timeMode,
                    timeWindows = timeWindows,
                    playFormat = playFormat,
                    greenFee = greenFee,
                    holesCount = holesCount,
                    roundName = roundName?.trim()?.take(60),
                ),
            )
        }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update tee time")
        }
        return response.teeTime
    }

    suspend fun deleteTeeTime(id: String) {
        val response = runApi { api.deleteTeeTime(id) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to cancel tee time")
        }
    }

    suspend fun disableAutopilot(id: String): TeeTime {
        val body = "{}".toRequestBody("application/json".toMediaType())
        val response = runApi { api.disableAutopilot(id, body) }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to disable autopilot")
        }
        return response.teeTime
    }

    suspend fun addTeeTimeInvites(
        teeTimeId: String,
        invites: List<Friend>,
        notify: Boolean = true,
    ): AddInvitesResponse {
        val response = runApi {
            api.addTeeTimeInvites(
                teeTimeId,
                AddInvitesRequest(
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                    notify = notify,
                ),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add invitees")
        }
        return response
    }

    /** Send invites for golfers saved via "Save without inviting". */
    suspend fun sendPendingInvites(teeTimeId: String): SendInvitesResponse {
        val response = runApi { api.sendPendingInvites(teeTimeId) }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to send invites")
        }
        return response
    }

    suspend fun removeTeeTimeInvite(teeTimeId: String, userId: String?, phone: String?): TeeTime {
        val response = runApi {
            api.removeTeeTimeInvite(
                teeTimeId,
                RemoveInviteRequest(
                    userId = userId,
                    phone = phone?.let(PhoneUtils::normalizePhone),
                ),
            )
        }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to remove invitee")
        }
        return response.teeTime
    }

    /** Bump a Linkside invitee for their RSVP (backend sends push + in-app notification). */
    suspend fun bumpInvitee(teeTimeId: String, userId: String?, phone: String?) {
        val response = runApi {
            api.bumpInvitee(
                teeTimeId,
                com.linkside.app.data.model.BumpInviteeRequest(
                    userId = userId,
                    phone = phone?.let(PhoneUtils::normalizePhone),
                ),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to send reminder")
        }
    }

    /** Toggle whether a Linkside invitee can invite others (creator-only). */
    suspend fun toggleInviteAccess(teeTimeId: String, userId: String): TeeTime {
        val response = runApi {
            api.toggleInviteAccess(
                teeTimeId,
                com.linkside.app.data.model.ToggleInviteAccessRequest(userId = userId),
            )
        }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update invite access")
        }
        return response.teeTime
    }

    suspend fun updateInviteStatus(
        teeTimeId: String,
        phone: String?,
        status: String,
        userId: String? = null,
        note: String? = null,
        notifyOnYes: Boolean? = null,
    ): TeeTime {
        val response = runApi {
            if (note.isNullOrBlank() && notifyOnYes == null) {
                api.updateInviteStatus(
                    teeTimeId,
                    UpdateInviteStatusRequest(
                        status = status,
                        phone = phone?.let(PhoneUtils::normalizePhone),
                        userId = userId,
                    ),
                )
            } else {
                val body = buildMap<String, Any> {
                    put("status", status)
                    phone?.let(PhoneUtils::normalizePhone)?.takeIf { it.isNotBlank() }?.let { put("phone", it) }
                    userId?.takeIf { it.isNotBlank() }?.let { put("userId", it) }
                    note?.trim()?.takeIf { it.isNotEmpty() }?.let { put("note", it) }
                    notifyOnYes?.let { put("notifyOnYes", it) }
                }
                api.updateInviteStatusWithNote(teeTimeId, body)
            }
        }
        if (!response.ok || response.teeTime == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update RSVP")
        }
        return response.teeTime
    }

    suspend fun searchCourses(
        query: String,
        lat: Double? = null,
        lng: Double? = null,
    ): List<GolfCourse> {
        val response = runApi { api.searchCourses(query, lat, lng) }
        if (!response.ok) return emptyList()
        return response.courses
    }

    suspend fun courseLocation(placeId: String?, name: String): Pair<Double, Double>? {
        if (placeId.isNullOrBlank() && name.isBlank()) return null
        return try {
            val response = runApi {
                if (!placeId.isNullOrBlank()) {
                    api.courseLocation(placeId = placeId, name = null)
                } else {
                    api.courseLocation(placeId = null, name = name)
                }
            }
            val lat = response.lat
            val lng = response.lng
            if (response.ok && lat != null && lng != null) lat to lng else null
        } catch (_: Exception) {
            null
        }
    }

    /** Course website from Google Places via `/courses/website`. Returns null if unknown. */
    suspend fun courseWebsite(placeId: String): String? {
        if (placeId.isBlank()) return null
        return try {
            val response = runApi { api.courseWebsite(placeId) }
            response.website?.takeIf { response.ok && it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun weatherFunSummary(request: WeatherFunSummaryRequest): String? {
        return try {
            val response = runApi { api.weatherFunSummary(request) }
            if (response.ok) response.summary?.takeIf { it.isNotBlank() } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchGolfTrips(): List<GolfTrip> {
        val response = runApi { api.fetchGolfTrips() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException("Failed to fetch trips")
        return response.trips.sortedBy { it.parsedStart() ?: Instant.EPOCH }
    }

    suspend fun fetchGolfTrip(id: String): GolfTrip {
        val response = runApi { api.fetchGolfTrip(id) }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch trip")
        }
        return response.trip
    }

    suspend fun searchPlaces(query: String): List<GolfCourse> {
        val response = runApi { api.searchPlaces(query) }
        if (!response.ok) return emptyList()
        return response.places
    }

    suspend fun createGolfTrip(
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        invites: List<Friend>,
        costPerPerson: Double? = null,
        deposit: Double? = null,
        notes: String? = null,
        resortPlaceId: String? = null,
        paymentLink: String? = null,
        venmoHandle: String? = null,
    ): CreateGolfTripResult {
        val response = runApi {
            api.createGolfTrip(
                CreateGolfTripRequest(
                    name = name,
                    location = location,
                    startDate = startDate.toEpochMilli(),
                    endDate = endDate.toEpochMilli(),
                    golfersNeeded = golfersNeeded,
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                    costPerPerson = costPerPerson,
                    deposit = deposit,
                    notes = notes,
                    resortPlaceId = resortPlaceId,
                    paymentLink = paymentLink,
                    venmoHandle = venmoHandle,
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create trip")
        }
        return CreateGolfTripResult(trip = response.trip, manualInvites = response.manualInvites)
    }

    suspend fun updateGolfTrip(
        id: String,
        name: String,
        location: String,
        startDate: Instant,
        endDate: Instant,
        golfersNeeded: Int,
        costPerPerson: Double? = null,
        deposit: Double? = null,
        notes: String? = null,
        resortPlaceId: String? = null,
        paymentLink: String? = null,
        venmoHandle: String? = null,
    ): GolfTrip {
        val response = runApi {
            api.updateGolfTrip(
                id,
                UpdateGolfTripRequest(
                    name = name,
                    location = location,
                    startDate = startDate.toEpochMilli(),
                    endDate = endDate.toEpochMilli(),
                    golfersNeeded = golfersNeeded,
                    costPerPerson = costPerPerson,
                    deposit = deposit,
                    notes = notes,
                    resortPlaceId = resortPlaceId,
                    paymentLink = paymentLink,
                    venmoHandle = venmoHandle,
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save changes")
        }
        return response.trip
    }

    suspend fun deleteGolfTrip(id: String) {
        val response = runApi { api.deleteGolfTrip(id) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.message ?: "Failed to cancel trip")
        }
    }

    suspend fun addGolfTripInvites(tripId: String, invites: List<Friend>): CreateGolfTripResult {
        val response = runApi {
            api.addGolfTripInvites(
                tripId,
                AddInvitesRequest(
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add golfers")
        }
        return CreateGolfTripResult(trip = response.trip, manualInvites = response.manualInvites)
    }

    suspend fun removeGolfTripInvite(tripId: String, phone: String): GolfTrip {
        val encoded = android.net.Uri.encode(PhoneUtils.normalizePhone(phone))
        val response = runApi { api.removeGolfTripInvite(tripId, encoded) }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to remove golfer")
        }
        return response.trip
    }

    suspend fun updateGolfTripInviteStatus(
        tripId: String,
        status: String,
        phone: String?,
        userId: String?,
    ): GolfTrip {
        val response = runApi {
            api.updateGolfTripInviteStatus(
                tripId,
                TripUpdateStatusRequest(
                    status = status,
                    phone = phone?.let(PhoneUtils::normalizePhone),
                    userId = userId,
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update golfer status")
        }
        return response.trip
    }

    suspend fun tripPaymentsEnabled(tripId: String): Boolean {
        val response = runApi { api.tripPaymentInfo(tripId) }
        if (!response.ok) return false
        return response.collectEnabled
    }

    suspend fun createTripPaymentIntent(tripId: String, kind: String): TripPaymentIntentResponse {
        val response = runApi { api.createTripPaymentIntent(tripId, TripPaymentIntentRequest(kind)) }
        if (!response.ok || response.clientSecret.isNullOrBlank() || response.publishableKey.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to start payment")
        }
        return response
    }

    suspend fun stripeConnectStatus(): Boolean {
        val response = runApi { api.stripeConnectStatus() }
        return response.ok && response.connected
    }

    suspend fun stripeConnectOnboardUrl(): String {
        val response = runApi { api.stripeConnectOnboard(emptyMap()) }
        val url = response.url
        if (!response.ok || url.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to start Stripe onboarding")
        }
        return url
    }

    suspend fun rsvpGolfTrip(tripId: String, status: String, note: String? = null): GolfTrip {
        val response = runApi { api.rsvpGolfTrip(tripId, TripRsvpRequest(status, note?.trim()?.takeIf { it.isNotEmpty() })) }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update RSVP")
        }
        return response.trip
    }

    suspend fun setTripDepositPaid(tripId: String, phone: String?, userId: String?, paid: Boolean): GolfTrip {
        val response = runApi {
            api.setTripDepositPaid(
                tripId,
                TripPaymentRequest(
                    paid = paid,
                    phone = phone?.let(PhoneUtils::normalizePhone),
                    userId = userId,
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update deposit")
        }
        return response.trip
    }

    suspend fun setTripBalancePaid(tripId: String, phone: String?, userId: String?, paid: Boolean): GolfTrip {
        val response = runApi {
            api.setTripBalancePaid(
                tripId,
                TripPaymentRequest(
                    paid = paid,
                    phone = phone?.let(PhoneUtils::normalizePhone),
                    userId = userId,
                ),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update balance")
        }
        return response.trip
    }

    suspend fun fetchTripTeeTimes(tripId: String): List<TeeTime> {
        val response = runApi { api.fetchTripTeeTimes(tripId) }
        if (!response.ok) return emptyList()
        return response.teeTimes.sortedBy { it.parsedInstant() ?: Instant.EPOCH }
    }

    suspend fun fetchTripMessages(tripId: String): List<TripChatMessage> {
        val response = runApi { api.fetchTripMessages(tripId) }
        if (!response.ok) return emptyList()
        return response.messages
    }

    suspend fun sendTripMessage(
        tripId: String,
        text: String,
        mentions: List<String> = emptyList(),
    ): TripChatMessage {
        val response = runApi { api.sendTripMessage(tripId, SendTripMessageRequest(text.trim(), mentions)) }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to send message")
        }
        return response.message
    }

    suspend fun toggleTripReaction(tripId: String, messageId: String, emoji: String): TripChatMessage {
        val response = runApi {
            api.toggleTripReaction(
                tripId,
                messageId,
                com.linkside.app.data.model.MessageReactionRequest(emoji),
            )
        }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to react")
        }
        return response.message
    }

    suspend fun fetchTripPhotos(tripId: String): List<Photo> {
        val response = runApi { api.fetchTripPhotos(tripId) }
        if (!response.ok) return emptyList()
        return response.photos
    }

    suspend fun fetchTripAnnouncements(tripId: String): List<com.linkside.app.data.model.TripAnnouncement> {
        val response = runApi { api.fetchTripAnnouncements(tripId) }
        if (!response.ok) return emptyList()
        return response.announcements
    }

    suspend fun postTripAnnouncement(
        tripId: String,
        message: String,
    ): com.linkside.app.data.model.TripAnnouncement {
        val response = runApi {
            api.postTripAnnouncement(
                tripId,
                com.linkside.app.data.model.PostAnnouncementRequest(message.trim()),
            )
        }
        if (!response.ok || response.announcement == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to post announcement")
        }
        return response.announcement
    }

    suspend fun updateTripAnnouncement(
        tripId: String,
        announcementId: String,
        message: String,
    ): com.linkside.app.data.model.TripAnnouncement {
        val response = runApi {
            api.updateTripAnnouncement(
                tripId,
                announcementId,
                com.linkside.app.data.model.PostAnnouncementRequest(message.trim()),
            )
        }
        if (!response.ok || response.announcement == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save announcement")
        }
        return response.announcement
    }

    suspend fun deleteTripAnnouncement(tripId: String, announcementId: String) {
        val response = runApi { api.deleteTripAnnouncement(tripId, announcementId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to delete announcement")
        }
    }

    suspend fun setTripNotifyOnYes(tripId: String, enabled: Boolean): GolfTrip {
        val response = runApi {
            api.setTripNotifyOnYes(
                tripId,
                com.linkside.app.data.model.TripNotifyOnYesRequest(enabled),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update notification preference")
        }
        return response.trip
    }

    suspend fun toggleTripInviteAccess(tripId: String, userId: String): GolfTrip {
        val response = runApi {
            api.toggleTripInviteAccess(
                tripId,
                com.linkside.app.data.model.ToggleInviteAccessRequest(userId),
            )
        }
        if (!response.ok || response.trip == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update invite access")
        }
        return response.trip
    }

    suspend fun uploadTripPhoto(tripId: String, imageBytes: ByteArray, mimeType: String): Photo {
        val ext = if (mimeType == "image/png") "png" else "jpg"
        val body = imageBytes.toRequestBody(mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData("photo", "photo.$ext", body)
        val response = runApi { api.uploadTripPhoto(tripId, part) }
        if (!response.ok || response.photo == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to upload photo")
        }
        return response.photo
    }

    suspend fun deleteTripPhoto(tripId: String, photoId: String) {
        val response = runApi { api.deleteTripPhoto(tripId, photoId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Couldn't delete photo")
        }
    }

    suspend fun fetchTeeTimeMessages(teeTimeId: String): List<TeeTimeChatMessage> {
        val response = runApi { api.fetchTeeTimeMessages(teeTimeId) }
        if (!response.ok) return emptyList()
        return response.messages
    }

    suspend fun sendTeeTimeMessage(
        teeTimeId: String,
        text: String,
        mentions: List<String> = emptyList(),
    ): TeeTimeChatMessage {
        val response = runApi { api.sendTeeTimeMessage(teeTimeId, SendTeeTimeMessageRequest(text.trim(), mentions)) }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to send message")
        }
        return response.message
    }

    suspend fun toggleTeeTimeReaction(teeTimeId: String, messageId: String, emoji: String): TeeTimeChatMessage {
        val response = runApi {
            api.toggleTeeTimeReaction(
                teeTimeId,
                messageId,
                com.linkside.app.data.model.MessageReactionRequest(emoji),
            )
        }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to react")
        }
        return response.message
    }

    // POLLS

    suspend fun createTripPoll(
        tripId: String,
        question: String,
        options: List<String>,
        allowMultiple: Boolean,
    ): TripChatMessage {
        val response = runApi {
            api.createTripPoll(
                tripId,
                com.linkside.app.data.model.CreatePollRequest(question.trim(), options, allowMultiple),
            )
        }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create poll")
        }
        return response.message
    }

    suspend fun createIdeaThreadPoll(
        threadId: String,
        question: String,
        options: List<String>,
        allowMultiple: Boolean,
    ): IdeaMessage {
        val response = runApi {
            api.createIdeaThreadPoll(
                threadId,
                com.linkside.app.data.model.CreatePollRequest(question.trim(), options, allowMultiple),
            )
        }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create poll")
        }
        return response.message
    }

    suspend fun votePoll(pollId: String, optionIds: List<String>): Poll {
        val response = runApi { api.votePoll(pollId, com.linkside.app.data.model.VotePollRequest(optionIds)) }
        if (!response.ok || response.poll == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to vote")
        }
        return response.poll
    }

    suspend fun closePoll(pollId: String): Poll {
        val response = runApi { api.closePoll(pollId) }
        if (!response.ok || response.poll == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to close poll")
        }
        return response.poll
    }

    suspend fun deletePoll(pollId: String) {
        val response = runApi { api.deletePoll(pollId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to delete poll")
        }
    }

    suspend fun fetchTeeTimePhotos(teeTimeId: String): List<Photo> {
        val response = runApi { api.fetchTeeTimePhotos(teeTimeId) }
        if (!response.ok) return emptyList()
        return response.photos
    }

    suspend fun uploadTeeTimePhoto(teeTimeId: String, imageBytes: ByteArray, mimeType: String): Photo {
        val ext = if (mimeType == "image/png") "png" else "jpg"
        val body = imageBytes.toRequestBody(mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData("photo", "photo.$ext", body)
        val response = runApi { api.uploadTeeTimePhoto(teeTimeId, part) }
        if (!response.ok || response.photo == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to upload photo")
        }
        return response.photo
    }

    suspend fun deleteTeeTimePhoto(teeTimeId: String, photoId: String) {
        val response = runApi { api.deleteTeeTimePhoto(teeTimeId, photoId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Couldn't delete photo")
        }
    }

    suspend fun fetchRoundScores(): Map<String, Int> {
        val response = runApi { api.fetchRoundScores() }
        if (!response.ok) return emptyMap()
        return response.scores.associate { it.teeTimeId to it.score }
    }

    suspend fun saveRoundScore(teeTimeId: String, score: Int) {
        runApi { api.saveRoundScore(teeTimeId, SaveRoundScoreRequest(score)) }
    }

    suspend fun deleteRoundScore(teeTimeId: String) {
        runApi { api.deleteRoundScore(teeTimeId) }
    }

    suspend fun addManualScorecard(
        teeTimeId: String,
        playerName: String,
        holes: List<ScorecardHole>,
        front9: Int,
        back9: Int,
        total: Int,
        courseRating: Double? = null,
        courseSlope: Double? = null,
        golferKey: String? = null,
    ): TeeTimeScorecard {
        val response = runApi {
            api.addManualScorecard(
                teeTimeId,
                ManualScorecardRequest(
                    playerName = playerName,
                    holes = holes,
                    front9 = front9,
                    back9 = back9,
                    total = total,
                    courseRating = courseRating,
                    courseSlope = courseSlope,
                    golferKey = golferKey,
                ),
            )
        }
        return response.scorecard
            ?: throw ApiException(response.error ?: "Failed to save scorecard")
    }

    suspend fun scanTeeTimeScorecard(teeTimeId: String, imageBytes: ByteArray, mimeType: String): List<ScorecardPlayerDraft> {
        val response = runApi {
            api.scanTeeTimeScorecard(
                teeTimeId,
                ScorecardScanRequest(
                    imageBase64 = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP),
                    mediaType = mimeType,
                ),
            )
        }
        if (!response.ok) throw ApiException(response.error ?: "Failed to scan scorecard")
        return response.players
    }

    suspend fun saveScannedScorecards(teeTimeId: String, players: List<ScorecardPlayerDraft>): List<TeeTimeScorecard> {
        val response = runApi { api.saveTeeTimeScorecards(teeTimeId, ScorecardBatchRequest(players)) }
        if (!response.ok) throw ApiException(response.error ?: "Failed to save scanned scorecards")
        return response.scorecards
    }

    suspend fun deleteTeeTimeScorecard(teeTimeId: String, scorecardId: String) {
        runApi { api.deleteTeeTimeScorecard(teeTimeId, scorecardId) }
    }

    suspend fun generateTeeTimeRecap(teeTimeId: String): String {
        val response = runApi { api.generateTeeTimeRecap(teeTimeId) }
        return response.recap ?: throw ApiException(response.error ?: "Failed to generate recap")
    }

    suspend fun fetchCourseSpecs(courseId: String?, courseName: String): CourseSpecsCheck {
        return runApi { api.fetchCourseSpecs(courseName = courseName, courseId = courseId) }
    }

    suspend fun fetchCourseTeeCandidates(externalCourseId: String): List<CourseSpecCandidate> {
        val response = runApi { api.fetchCourseTeeCandidates(externalCourseId) }
        return response.teeCandidates
    }

    suspend fun selectCourseSpecs(courseId: String?, courseName: String, externalId: String): CourseSpecsCheck {
        return runApi {
            api.selectCourseSpecs(SelectCourseSpecsRequest(courseId = courseId, courseName = courseName, externalId = externalId))
        }
    }

    suspend fun scanScorecardSpecs(imageBytes: ByteArray, mimeType: String): ScorecardSpecs {
        val response = runApi {
            api.scanScorecardSpecs(
                ScorecardScanRequest(
                    imageBase64 = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP),
                    mediaType = mimeType,
                ),
            )
        }
        return response.specs ?: throw ApiException(response.error ?: "Failed to scan course specs")
    }

    suspend fun fetchStats(): GolfStats {
        return runApi { api.fetchStats() }
    }

    suspend fun fetchTeeTimeHandicaps(teeTimeId: String): Map<String, Double> {
        val response = runApi { api.fetchTeeTimeHandicaps(teeTimeId) }
        if (!response.ok) return emptyMap()
        return response.handicaps
    }

    suspend fun fetchWolfGame(teeTimeId: String): WolfGameResponse {
        val response = runApi { api.fetchWolfGame(teeTimeId) }
        if (!response.ok && response.error != null) {
            throw com.linkside.app.data.api.ApiException(response.error)
        }
        return response
    }

    suspend fun createWolfGame(
        teeTimeId: String,
        playerIds: List<String>,
        holeCount: Int,
        startHole: Int = 1,
    ): WolfGameResponse {
        val body = CreateWolfGameRequest(
            playerIds = playerIds,
            holeCount = holeCount,
            startHole = startHole.takeIf { it != 1 },
        )
        val response = runApi { api.createWolfGame(teeTimeId, body) }
        if (!response.ok || response.game == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to start Wolf")
        }
        return response
    }

    suspend fun saveWolfHole(
        teeTimeId: String,
        number: Int,
        revision: Int,
        mode: String?,
        partnerId: String?,
    ): WolfGameResponse {
        val response = runApi {
            api.saveWolfHole(teeTimeId, number, SaveWolfHoleRequest(revision, mode, partnerId))
        }
        if (!response.ok || response.game == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save Wolf choice")
        }
        return response
    }

    suspend fun linkWolfPlayer(
        teeTimeId: String,
        playerId: String,
        revision: Int,
        scorecardName: String?,
    ): WolfGameResponse {
        val response = runApi {
            api.linkWolfPlayer(teeTimeId, playerId, LinkWolfPlayerRequest(revision, scorecardName))
        }
        if (!response.ok || response.game == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to link scorecard")
        }
        return response
    }

    suspend fun fetchTeeTimeScorecards(teeTimeId: String): List<TeeTimeScorecard> {
        val response = runApi { api.fetchTeeTimeScorecards(teeTimeId) }
        if (!response.ok) return emptyList()
        return response.scorecards
    }

    suspend fun fetchRoundSummary(teeTimeId: String): RoundSummary {
        val response = runApi { api.fetchRoundSummary(teeTimeId) }
        if (!response.ok || response.blurb.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to load round summary")
        }
        return RoundSummary(
            blurb = response.blurb,
            courseName = response.courseName.orEmpty(),
            hasScores = response.hasScores,
        )
    }

    suspend fun fetchIdeaThreads(): List<IdeaThread> {
        val response = runApi { api.fetchIdeaThreads() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException("Failed to fetch idea threads")
        return response.threads.sortedByDescending { it.updatedAt }
    }

    suspend fun createIdeaThread(name: String, inviteePhones: List<String>): IdeaThread {
        val response = runApi {
            api.createIdeaThread(
                CreateIdeaThreadRequest(
                    name = name.trim(),
                    inviteePhones = inviteePhones.map { PhoneUtils.normalizePhone(it) },
                ),
            )
        }
        if (!response.ok || response.thread == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create thread")
        }
        return response.thread
    }

    suspend fun fetchIdeaMessages(threadId: String): List<IdeaMessage> {
        val response = runApi { api.fetchIdeaMessages(threadId) }
        if (!response.ok) return emptyList()
        return response.messages
    }

    suspend fun sendIdeaMessage(threadId: String, text: String): IdeaMessage {
        val response = runApi { api.sendIdeaMessage(threadId, SendIdeaMessageRequest(text.trim())) }
        if (!response.ok || response.message == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to send message")
        }
        return response.message
    }

    suspend fun updateTeeTimeTeamName(teeTimeId: String, teamName: String?): TeeTime {
        val response = runApi {
            api.updateTeeTimeTeamName(teeTimeId, TeamNameRequest(teamName?.trim()?.takeIf { it.isNotEmpty() }))
        }
        return response.teeTime
            ?: throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update team name")
    }

    /** Returns the new tee time ID. */
    suspend fun convertIdeaThread(
        threadId: String,
        courseName: String,
        dateMillis: Long,
        golfersNeeded: Int,
    ): String {
        val response = runApi {
            api.convertIdeaThread(
                threadId,
                ConvertIdeaThreadRequest(
                    courseName = courseName.trim(),
                    date = dateMillis.toDouble(),
                    golfersNeeded = golfersNeeded,
                ),
            )
        }
        return response.teeTimeId
            ?: throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create tee time")
    }

    suspend fun leaveIdeaThread(threadId: String) {
        runApi { api.leaveIdeaThread(threadId) }
    }

    suspend fun deleteIdeaThread(threadId: String) {
        runApi { api.deleteIdeaThread(threadId) }
    }

    suspend fun fetchNotifications(): List<AppNotification> {
        val response = runApi { api.fetchNotifications() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException("Failed to fetch notifications")
        return response.notifications
    }

    suspend fun markNotificationsRead(ids: List<String>? = null) {
        runApi { api.markNotificationsRead(MarkNotificationsReadRequest(ids)) }
    }

    suspend fun deleteNotification(id: String) {
        runApi { api.deleteNotification(id) }
    }

    suspend fun registerDeviceToken(token: String) {
        val response = runApi {
            api.registerDeviceToken(DeviceTokenRequest(token = token, platform = "android"))
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to register device token")
        }
    }

    suspend fun unregisterDeviceToken() {
        runApi { api.unregisterDeviceToken() }
    }

    suspend fun updateSmsConsent(enabled: Boolean) {
        val response = runApi { if (enabled) api.grantSmsConsent() else api.revokeSmsConsent() }
        if (!response.ok) throw ApiException(response.error ?: "Failed to update SMS preference")
    }

    /** Missing categories default to enabled (opt-out model). */
    suspend fun fetchNotificationPrefs(): Map<String, Boolean> {
        val response = runApi { api.fetchNotificationPrefs() }
        if (!response.ok) throw ApiException(response.error ?: "Failed to load notification preferences")
        return response.prefs
    }

    suspend fun updateNotificationPref(category: String, enabled: Boolean) {
        val response = runApi {
            api.updateNotificationPref(com.linkside.app.data.model.NotificationPrefRequest(category, enabled))
        }
        if (!response.ok) throw ApiException(response.error ?: "Failed to save notification preference")
    }

    /** userId → avatar URL; users without an avatar are omitted. */
    suspend fun fetchAvatars(userIds: Collection<String>): Map<String, String> {
        if (userIds.isEmpty()) return emptyMap()
        val response = runApi { api.fetchAvatars(userIds.distinct().joinToString(",")) }
        if (!response.ok) throw ApiException(response.error ?: "Failed to load avatars")
        return response.avatars.mapNotNull { (id, url) -> url?.takeIf { it.isNotBlank() }?.let { id to it } }.toMap()
    }

    suspend fun fetchTournaments(): List<Tournament> {
        val response = runApi { api.fetchTournaments() }
        if (!response.ok) throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch tournaments")
        return response.tournaments
    }

    suspend fun fetchTournament(id: String): Pair<Tournament, List<TournamentParticipant>> {
        val response = runApi { api.fetchTournament(id) }
        if (!response.ok || response.tournament == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch tournament")
        }
        return response.tournament to response.participants
    }

    suspend fun fetchTournamentProducts(id: String): List<TournamentProduct> {
        val response = runApi { api.fetchTournamentProducts(id) }
        if (!response.ok) return emptyList()
        return response.products
    }

    suspend fun registerForTournament(
        id: String,
        productIds: List<String> = emptyList(),
        teammates: List<TeamInvitePayload> = emptyList(),
        groupName: String? = null,
        teamName: String? = null,
        paymentIntentId: String? = null,
        joinSkins: Boolean? = null,
    ): TournamentRegisterResponse {
        val response = runApi {
            api.registerForTournament(
                id,
                TournamentRegisterRequest(
                    productIds = productIds,
                    teammates = teammates,
                    groupName = groupName,
                    teamName = teamName,
                    paymentIntentId = paymentIntentId,
                    joinSkins = joinSkins,
                ),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to register")
        }
        return response
    }

    suspend fun fetchSkinsGame(id: String): com.linkside.app.data.model.SkinsGame {
        val response = runApi { api.fetchSkinsGame(id) }
        if (!response.ok && response.error != null) {
            throw com.linkside.app.data.api.ApiException(response.error)
        }
        return response
    }

    suspend fun joinSkinsGame(id: String, entrantId: String? = null) {
        val response = runApi {
            api.joinSkinsGame(id, com.linkside.app.data.model.JoinSkinsRequest(entrantId))
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to join skins")
        }
    }

    suspend fun markSkinsEntryPaid(id: String, entryId: String, paid: Boolean, method: String = "venmo") {
        val response = runApi {
            api.markSkinsEntryPaid(
                id,
                entryId,
                com.linkside.app.data.model.MarkSkinsPaidRequest(paid = paid, paymentMethod = method),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update payment")
        }
    }

    suspend fun removeSkinsEntry(id: String, entryId: String): Boolean {
        val response = runApi { api.removeSkinsEntry(id, entryId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to remove entry")
        }
        return response.refunded == true
    }

    suspend fun createSkinsPaymentIntent(id: String, entryId: String): com.linkside.app.data.model.SkinsPaymentIntentResponse {
        val response = runApi { api.createSkinsPaymentIntent(id, entryId) }
        if (!response.ok || response.clientSecret.isNullOrBlank() || response.paymentIntentId.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to start payment")
        }
        return response
    }

    suspend fun confirmSkinsPayment(id: String, entryId: String, paymentIntentId: String) {
        val response = runApi {
            api.confirmSkinsPayment(
                id,
                entryId,
                com.linkside.app.data.model.ConfirmSkinsPaymentRequest(paymentIntentId),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Payment not confirmed yet")
        }
    }

    suspend fun claimSkinsPaid(id: String, entryId: String, claimed: Boolean, method: String = "venmo") {
        val response = runApi {
            api.claimSkinsPaid(
                id,
                entryId,
                com.linkside.app.data.model.ClaimSkinsPaidRequest(
                    claimed = claimed,
                    method = if (claimed) method else null,
                ),
            )
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Could not save that")
        }
    }

    suspend fun remindUnpaidSkins(id: String): com.linkside.app.data.model.SkinsReminderResponse {
        val response = runApi { api.remindUnpaidSkins(id) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Could not send reminders")
        }
        return response
    }

    suspend fun fetchTournamentGroups(id: String): List<TournamentParticipant> {
        val response = runCatching { runApi { api.fetchTournamentGroups(id) } }.getOrNull() ?: return emptyList()
        if (!response.ok) return emptyList()
        return response.participants
    }

    suspend fun fetchMyParticipant(id: String): TournamentParticipant? {
        val response = runCatching { runApi { api.fetchMyParticipant(id) } }.getOrNull() ?: return null
        if (!response.ok) return null
        return response.participant
    }

    suspend fun fetchMyTeam(id: String): MyTeamResponse? {
        val response = runCatching { runApi { api.fetchMyTeam(id) } }.getOrNull() ?: return null
        if (!response.ok || response.teamId.isNullOrBlank()) return null
        return response
    }

    suspend fun updateTeamName(id: String, teamName: String) {
        val response = runApi { api.updateTeamName(id, UpdateTeamNameRequest(teamName)) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update team name")
        }
    }

    suspend fun sendTeamInvites(
        id: String,
        teamId: String,
        teammates: List<TeamInvitePayload>,
    ): List<TournamentParticipant> {
        val response = runApi {
            api.sendTeamInvites(id, TeamInviteRequest(teamId = teamId, teammates = teammates))
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to invite teammates")
        }
        return response.invited
    }

    suspend fun createTournamentPaymentIntent(
        id: String,
        productIds: List<String>,
    ): TournamentPaymentIntentResponse {
        val response = runApi {
            api.createTournamentPaymentIntent(id, TournamentPaymentIntentRequest(productIds))
        }
        if (!response.ok || response.clientSecret.isNullOrBlank() || response.publishableKey.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to start payment")
        }
        return response
    }

    suspend fun fetchTournamentSponsors(id: String): List<TournamentSponsor> {
        val response = runCatching { runApi { api.fetchTournamentSponsors(id) } }.getOrNull() ?: return emptyList()
        if (!response.ok) return emptyList()
        return response.sponsors
    }

    suspend fun fetchTournamentPrizeHoles(id: String): List<TournamentPrizeHole> {
        val response = runCatching { runApi { api.fetchTournamentPrizeHoles(id) } }.getOrNull() ?: return emptyList()
        if (!response.ok) return emptyList()
        return response.prizeHoles
    }

    suspend fun fetchTournamentAnnouncements(id: String): List<TournamentAnnouncement> {
        val response = runCatching { runApi { api.fetchTournamentAnnouncements(id) } }.getOrNull() ?: return emptyList()
        if (!response.ok) return emptyList()
        return response.announcements
    }

    suspend fun createTournament(body: CreateTournamentRequest): Tournament {
        val response = runApi { api.createTournament(body) }
        if (!response.ok || response.tournament == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create tournament")
        }
        return response.tournament
    }

    suspend fun updateTournament(id: String, body: UpdateTournamentRequest): Tournament {
        val response = runApi { api.updateTournament(id, body) }
        if (!response.ok || response.tournament == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update tournament")
        }
        return response.tournament
    }

    suspend fun deleteTournament(id: String) {
        val response = runApi { api.deleteTournament(id) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to cancel tournament")
        }
    }

    suspend fun createTournamentProduct(
        id: String,
        name: String,
        priceCents: Int,
        description: String?,
        isAddon: Boolean,
    ): TournamentProduct {
        val response = runApi {
            api.createTournamentProduct(
                id,
                CreateTournamentProductRequest(
                    name = name,
                    priceCents = priceCents,
                    description = description,
                    isAddon = isAddon,
                ),
            )
        }
        if (!response.ok || response.product == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add product")
        }
        return response.product
    }

    suspend fun deleteTournamentProduct(id: String, productId: String) {
        val response = runApi { api.deleteTournamentProduct(id, productId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to delete product")
        }
    }

    suspend fun addTournamentParticipants(
        id: String,
        invites: List<TournamentInvitePayload>,
    ): List<TournamentParticipant> {
        val response = runApi {
            api.addTournamentParticipants(id, AddTournamentParticipantsRequest(invites))
        }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add golfers")
        }
        return response.participants
    }

    suspend fun removeTournamentParticipant(id: String, phone: String) {
        val encoded = java.net.URLEncoder.encode(phone, Charsets.UTF_8.name()).replace("+", "%20")
        val response = runApi { api.removeTournamentParticipant(id, encoded) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to remove golfer")
        }
    }

    suspend fun hostRegisterParticipant(id: String, participantId: String): TournamentParticipant {
        val response = runApi { api.hostRegisterParticipant(id, participantId) }
        if (!response.ok || response.participant == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to register golfer")
        }
        return response.participant
    }

    suspend fun setParticipantPayment(id: String, participantId: String, paid: Boolean): TournamentParticipant {
        val response = runApi {
            api.setParticipantPayment(
                id,
                participantId,
                SetParticipantPaymentRequest(if (paid) "paid" else "unpaid"),
            )
        }
        if (!response.ok || response.participant == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update payment")
        }
        return response.participant
    }

    suspend fun refundParticipant(id: String, participantId: String): TournamentParticipant {
        val response = runApi { api.refundParticipant(id, participantId) }
        if (!response.ok || response.participant == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to refund")
        }
        return response.participant
    }

    suspend fun sendTournamentInvites(id: String, phones: List<String>): SendTournamentInvitesResponse {
        val response = runApi { api.sendTournamentInvites(id, SendTournamentInvitesRequest(phones)) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to send invites")
        }
        return response
    }

    suspend fun assignTournamentGroups(
        id: String,
        pending: Map<String, com.linkside.app.data.model.GroupPending>,
    ): List<TournamentParticipant> {
        val assignments = org.json.JSONArray()
        pending.forEach { (participantId, a) ->
            val obj = org.json.JSONObject().put("participantId", participantId)
            if (a.teamId.isNullOrBlank()) {
                obj.put("teamId", org.json.JSONObject.NULL)
                obj.put("teamName", org.json.JSONObject.NULL)
                obj.put("cartNumber", org.json.JSONObject.NULL)
                obj.put("startingHole", org.json.JSONObject.NULL)
                obj.put("groupName", org.json.JSONObject.NULL)
            } else {
                obj.put("teamId", a.teamId)
                a.teamName?.let { obj.put("teamName", it) }
                a.cartNumber?.let { obj.put("cartNumber", it) }
                a.startingHole?.let { obj.put("startingHole", it) }
                if (a.groupName == null) obj.put("groupName", org.json.JSONObject.NULL)
                else obj.put("groupName", a.groupName)
            }
            assignments.put(obj)
        }
        val json = org.json.JSONObject().put("assignments", assignments).toString()
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val response = runApi { api.assignTournamentGroups(id, body) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save assignments")
        }
        return response.updated
    }

    suspend fun autoAssignTournamentGroups(id: String): List<TournamentParticipant> {
        val response = runApi { api.autoAssignTournamentGroups(id, emptyMap()) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to auto-assign")
        }
        return response.participants
    }

    suspend fun checkInParticipant(id: String, participantId: String): TournamentParticipant {
        val response = runApi { api.checkInParticipant(id, participantId) }
        if (!response.ok || response.participant == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to check in")
        }
        return response.participant
    }

    suspend fun postTournamentAnnouncement(id: String, message: String): TournamentAnnouncement {
        val response = runApi {
            api.postTournamentAnnouncement(id, com.linkside.app.data.model.PostTournamentAnnouncementRequest(message))
        }
        if (!response.ok || response.announcement == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to post announcement")
        }
        return response.announcement
    }

    suspend fun createTournamentSponsor(
        id: String,
        body: com.linkside.app.data.model.UpsertTournamentSponsorRequest,
    ): TournamentSponsor {
        val response = runApi { api.createTournamentSponsor(id, body) }
        if (!response.ok || response.sponsor == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add sponsor")
        }
        return response.sponsor
    }

    suspend fun updateTournamentSponsor(
        id: String,
        sponsorId: String,
        body: com.linkside.app.data.model.UpsertTournamentSponsorRequest,
    ): TournamentSponsor {
        val response = runApi { api.updateTournamentSponsor(id, sponsorId, body) }
        if (!response.ok || response.sponsor == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save sponsor")
        }
        return response.sponsor
    }

    suspend fun deleteTournamentSponsor(id: String, sponsorId: String) {
        val response = runApi { api.deleteTournamentSponsor(id, sponsorId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to delete sponsor")
        }
    }

    suspend fun createSponsorPaymentLink(id: String, sponsorId: String): String {
        val response = runApi { api.createSponsorPaymentLink(id, sponsorId, emptyMap()) }
        if (!response.ok || response.paymentLink.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to generate payment link")
        }
        return response.paymentLink
    }

    suspend fun createTournamentPrizeHole(
        id: String,
        body: com.linkside.app.data.model.UpsertTournamentPrizeHoleRequest,
    ): TournamentPrizeHole {
        val response = runApi { api.createTournamentPrizeHole(id, body) }
        if (!response.ok || response.prizeHole == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add prize hole")
        }
        return response.prizeHole
    }

    suspend fun updateTournamentPrizeHole(
        id: String,
        prizeHoleId: String,
        body: com.linkside.app.data.model.UpsertTournamentPrizeHoleRequest,
    ): TournamentPrizeHole {
        val response = runApi { api.updateTournamentPrizeHole(id, prizeHoleId, body) }
        if (!response.ok || response.prizeHole == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to save prize hole")
        }
        return response.prizeHole
    }

    suspend fun deleteTournamentPrizeHole(id: String, prizeHoleId: String) {
        val response = runApi { api.deleteTournamentPrizeHole(id, prizeHoleId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException("Failed to delete prize hole")
        }
    }

    suspend fun withdrawFromTournament(id: String, ref: String): TournamentParticipant {
        val response = runApi {
            api.updateTournamentParticipantStatus(
                id,
                ref,
                com.linkside.app.data.model.TournamentParticipantStatusRequest(status = "withdrawn"),
            )
        }
        if (!response.ok || response.participant == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to withdraw")
        }
        return response.participant
    }

    suspend fun fetchOutings(): List<Outing> {
        val response = runApi { api.fetchOutings() }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch outings")
        }
        return response.outings
    }

    suspend fun fetchOuting(id: String): Outing {
        val response = runApi { api.fetchOuting(id) }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to fetch outing")
        }
        return response.outing
    }

    suspend fun createOuting(
        courseName: String,
        courseId: String?,
        date: Instant,
        name: String?,
        slotTimes: List<Instant>,
        invites: List<Friend>,
    ): CreateOutingResult {
        val response = runApi {
            api.createOuting(
                CreateOutingRequest(
                    courseName = courseName,
                    courseId = courseId,
                    date = TeeTimeDates.format(date),
                    name = name?.trim()?.takeIf { it.isNotEmpty() },
                    slotTimes = slotTimes.map { TeeTimeDates.format(it) },
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                    timeZone = java.time.ZoneId.systemDefault().id,
                ),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to create outing")
        }
        return CreateOutingResult(outing = response.outing, manualInvites = response.manualInvites)
    }

    suspend fun updateOuting(
        id: String,
        name: String?,
        date: Instant,
        slotTimes: List<Instant>,
    ): Outing {
        val response = runApi {
            api.updateOuting(
                id,
                UpdateOutingRequest(
                    date = TeeTimeDates.format(date),
                    name = name?.trim().orEmpty(),
                    slotTimes = slotTimes.map { TeeTimeDates.format(it) },
                ),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update outing")
        }
        return response.outing
    }

    suspend fun cancelOuting(id: String) {
        val response = runApi { api.cancelOuting(id) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to cancel outing")
        }
    }

    suspend fun reassignOutingGolfer(
        outingId: String,
        phone: String?,
        userId: String?,
        slotId: String,
    ): Outing {
        val response = runApi {
            api.reassignOutingGolfer(
                outingId,
                OutingAssignRequest(slotId = slotId, phone = phone, userId = userId),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to reassign golfer")
        }
        return response.outing
    }

    suspend fun addOutingInvites(outingId: String, invites: List<Friend>): Outing {
        val response = runApi {
            api.addOutingInvites(
                outingId,
                AddInvitesRequest(
                    invites = invites.map {
                        InvitePayload(
                            phone = PhoneUtils.normalizePhone(it.phone),
                            name = it.fullName,
                        )
                    },
                ),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to add golfers")
        }
        return response.outing
    }

    suspend fun removeOutingInvite(outingId: String, phone: String?, userId: String?): Outing {
        val response = runApi {
            api.removeOutingInvite(
                outingId,
                OutingRemoveInviteRequest(phone = phone, userId = userId),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to remove golfer")
        }
        return response.outing
    }

    suspend fun fetchSimulatorCatalog(): SimulatorCatalog {
        return runApi { api.fetchSimulatorCatalog() }
    }

    suspend fun fetchSimulatorAvailability(from: String, to: String): SimulatorAvailabilityResponse {
        return runApi { api.fetchSimulatorAvailability(from, to) }
    }

    suspend fun simulatorTravelQuote(
        zip: String,
        address: String? = null,
        city: String? = null,
        state: String? = null,
    ): SimulatorTravelQuote {
        return runApi {
            api.simulatorTravelQuote(
                zip = zip,
                address = address?.takeIf { it.isNotBlank() },
                city = city?.takeIf { it.isNotBlank() },
                state = state?.takeIf { it.isNotBlank() },
            )
        }
    }

    suspend fun fetchSimulatorWeather(zip: String, date: String): SimulatorWeather {
        return try {
            runApi { api.fetchSimulatorWeather(zip, date) }
        } catch (_: Exception) {
            SimulatorWeather()
        }
    }

    suspend fun fetchMySimulatorBookings(): List<SimulatorBooking> {
        return runApi { api.fetchMySimulatorBookings() }.bookings
    }

    suspend fun fetchSimulatorBooking(id: String): SimulatorBooking {
        val response = runApi { api.fetchSimulatorBooking(id) }
        return response.booking ?: throw ApiException(response.error ?: "Booking not found")
    }

    suspend fun validateSimulatorDiscount(
        code: String,
        packageSlug: String,
        addons: List<SimulatorSelectedAddon>,
        slot: String,
        extraHours: Int,
    ): Pair<String, Int> {
        val response = runApi {
            api.validateSimulatorDiscount(
                SimulatorDiscountRequest(
                    code = code,
                    packageSlug = packageSlug,
                    addons = addons,
                    slot = slot,
                    extraHours = extraHours,
                ),
            )
        }
        if (!response.ok && response.discountCents <= 0) {
            throw ApiException(response.error ?: "That code isn’t valid")
        }
        return response.code.ifBlank { code } to response.discountCents
    }

    suspend fun createSimulatorBooking(draft: SimulatorCreateBookingRequest): Pair<String, Boolean> {
        val response = runApi { api.createSimulatorBooking(draft) }
        val id = response.bookingId
        if (id.isNullOrBlank()) {
            throw ApiException(response.error ?: "Could not create booking")
        }
        return id to (response.bypassed == true)
    }

    suspend fun simulatorBookingPaymentSheet(bookingId: String): Triple<String, String, Int> {
        val response = runApi { api.simulatorBookingPaymentSheet(bookingId) }
        val secret = response.paymentIntentClientSecret
        val key = response.publishableKey
        if (secret.isNullOrBlank() || key.isNullOrBlank()) {
            throw ApiException(response.error ?: "Could not start payment")
        }
        return Triple(secret, key, response.depositCents)
    }

    suspend fun simulatorBalanceCheckoutUrl(bookingId: String): String {
        val response = runApi { api.simulatorBalanceCheckout(bookingId) }
        val url = response.url
        if (url.isNullOrBlank()) {
            throw ApiException(response.error ?: "Could not start checkout")
        }
        return url
    }

    suspend fun setOutingRsvp(
        outingId: String,
        status: String,
        phone: String? = null,
        userId: String? = null,
    ): Outing {
        val response = runApi {
            api.setOutingRsvp(
                outingId,
                OutingRsvpRequest(status = status, phone = phone, userId = userId),
            )
        }
        if (!response.ok || response.outing == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to update RSVP")
        }
        return response.outing
    }

    suspend fun joinExpo(eventId: String): ExpoStatus {
        val join = runApi { api.expoJoin(ExpoJoinRequest(eventId)) }
        if (!join.ok) {
            throw com.linkside.app.data.api.ApiException(join.error ?: "Failed to join expo")
        }
        return try {
            val status = runApi { api.expoStatus(eventId) }
            if (status.ok) status.toStatus() else join.toStatus()
        } catch (_: Exception) {
            join.toStatus()
        }
    }

    suspend fun fetchExpoStatus(eventId: String): ExpoStatus {
        val response = runApi { api.expoStatus(eventId) }
        if (!response.ok) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to load expo status")
        }
        return response.toStatus()
    }

    suspend fun claimExpoSpinToken(eventId: String): String {
        val response = runApi { api.expoSpinToken(ExpoJoinRequest(eventId)) }
        val token = response.token
        if (!response.ok || token.isNullOrBlank()) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to get spin token")
        }
        return token
    }

    suspend fun analyzeSwing(frames: List<SwingFrame>): SwingAnalysisResult {
        val response = runApi { api.analyzeSwing(SwingAnalyzeRequest(frames)) }
        val analysis = response.analysis
        if (!response.ok || analysis == null) {
            throw com.linkside.app.data.api.ApiException(response.error ?: "Failed to analyze swing")
        }
        return analysis
    }

    suspend fun adminFetchSimulatorBookings(
        status: String? = null,
        search: String? = null,
    ): List<SimulatorBooking> {
        return runApi { api.adminFetchSimulatorBookings(status, search) }.bookings
    }

    suspend fun adminFetchSimulatorBooking(id: String): SimulatorBooking {
        val response = runApi { api.adminFetchSimulatorBooking(id) }
        return response.booking ?: throw ApiException(response.error ?: "Booking not found")
    }

    suspend fun adminSubmitDeliverySignature(
        bookingId: String,
        signatureDataUrl: String,
        signedName: String,
    ): SimulatorBooking {
        val response = runApi {
            api.adminSubmitDeliverySignature(
                bookingId,
                DeliverySignatureRequest(signatureDataUrl = signatureDataUrl, signedName = signedName),
            )
        }
        return response.booking ?: throw ApiException(response.error ?: "Failed to save signature")
    }
}
