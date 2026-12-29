package com.linkside.app.data.api

import com.linkside.app.BuildConfig
import com.linkside.app.data.auth.TokenStore
import com.linkside.app.data.model.AddInvitesRequest
import com.linkside.app.data.model.AddInvitesResponse
import com.linkside.app.data.model.AuthResponse
import com.linkside.app.data.model.BumpInviteeRequest
import com.linkside.app.data.model.ToggleInviteAccessRequest
import com.linkside.app.data.model.ContactStatusRequest
import com.linkside.app.data.model.ContactStatusResponse
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.OptInMessageRequest
import com.linkside.app.data.model.CourseLocationResponse
import com.linkside.app.data.model.CourseSearchResponse
import com.linkside.app.data.model.CourseWebsiteResponse
import com.linkside.app.data.model.CreateFriendGroupRequest
import com.linkside.app.data.model.CrashReportRequest
import com.linkside.app.data.model.DeliverySignatureRequest
import com.linkside.app.data.model.ExpoJoinRequest
import com.linkside.app.data.model.SwingAnalyzeRequest
import com.linkside.app.data.model.SwingAnalyzeResponse
import com.linkside.app.data.model.ExpoJoinResponse
import com.linkside.app.data.model.ExpoSpinTokenResponse
import com.linkside.app.data.model.ExpoStatusResponse
import com.linkside.app.data.model.ReorderFriendGroupsRequest
import com.linkside.app.data.model.ConvertIdeaThreadRequest
import com.linkside.app.data.model.ConvertIdeaThreadResponse
import com.linkside.app.data.model.CreateIdeaThreadRequest
import com.linkside.app.data.model.CreateTeeTimeRequest
import com.linkside.app.data.model.DeleteTeeTimeResponse
import com.linkside.app.data.model.DeviceTokenRequest
import com.linkside.app.data.model.UpdateTeeTimeRequest
import com.linkside.app.data.model.FriendGroupResponse
import com.linkside.app.data.model.ForgotPasswordRequest
import com.linkside.app.data.model.GolfTripsListResponse
import com.linkside.app.data.model.GolfTripResponse
import com.linkside.app.data.model.GolfersResponse
import com.linkside.app.data.model.EmailLoginRequest
import com.linkside.app.data.model.EmailRegisterRequest
import com.linkside.app.data.model.GoogleAuthRequest
import com.linkside.app.data.model.IdeaMessageResponse
import com.linkside.app.data.model.IdeaMessagesResponse
import com.linkside.app.data.model.IdeaThreadResponse
import com.linkside.app.data.model.IdeaThreadsResponse
import com.linkside.app.data.model.LinkEmailRequest
import com.linkside.app.data.model.LinkPhoneRequest
import com.linkside.app.data.model.MarkNotificationsReadRequest
import com.linkside.app.data.model.NotificationsResponse
import com.linkside.app.data.model.AvatarsResponse
import com.linkside.app.data.model.NotificationPrefRequest
import com.linkside.app.data.model.NotificationPrefsResponse
import com.linkside.app.data.model.OkResponse
import com.linkside.app.data.model.OutingAssignRequest
import com.linkside.app.data.model.SimulatorAvailabilityResponse
import com.linkside.app.data.model.SimulatorBookingResponse
import com.linkside.app.data.model.SimulatorBookingsListResponse
import com.linkside.app.data.model.SimulatorCatalog
import com.linkside.app.data.model.SimulatorCheckoutUrlResponse
import com.linkside.app.data.model.SimulatorCreateBookingRequest
import com.linkside.app.data.model.SimulatorCreateBookingResponse
import com.linkside.app.data.model.SimulatorDiscountRequest
import com.linkside.app.data.model.SimulatorDiscountResponse
import com.linkside.app.data.model.SimulatorPaymentSheetResponse
import com.linkside.app.data.model.SimulatorTravelQuote
import com.linkside.app.data.model.SimulatorWeather
import com.linkside.app.data.model.OutingRemoveInviteRequest
import com.linkside.app.data.model.OutingResponse
import com.linkside.app.data.model.OutingRsvpRequest
import com.linkside.app.data.model.OutingsListResponse
import com.linkside.app.data.model.CreateOutingRequest
import com.linkside.app.data.model.CreateGolfTripRequest
import com.linkside.app.data.model.GolfTripCreateResponse
import com.linkside.app.data.model.PlaceSearchResponse
import com.linkside.app.data.model.StripeConnectOnboardResponse
import com.linkside.app.data.model.StripeConnectStatusResponse
import com.linkside.app.data.model.TripPaymentInfoResponse
import com.linkside.app.data.model.TripPaymentIntentRequest
import com.linkside.app.data.model.TripPaymentIntentResponse
import com.linkside.app.data.model.TripUpdateStatusRequest
import com.linkside.app.data.model.UpdateGolfTripRequest
import com.linkside.app.data.model.UpdateOutingRequest
import com.linkside.app.data.model.PhotoResponse
import com.linkside.app.data.model.PhotosResponse
import com.linkside.app.data.model.PostAnnouncementRequest
import com.linkside.app.data.model.TripNotifyOnYesRequest
import com.linkside.app.data.model.PostAnnouncementResponse
import com.linkside.app.data.model.TripAnnouncementsResponse
import com.linkside.app.data.model.RemoveInviteRequest
import com.linkside.app.data.model.ResetPasswordRequest
import com.linkside.app.data.model.RoundScoresResponse
import com.linkside.app.data.model.RoundSummaryResponse
import com.linkside.app.data.model.SaveGolfersRequest
import com.linkside.app.data.model.CreatePollRequest
import com.linkside.app.data.model.MessageReactionRequest
import com.linkside.app.data.model.PollResponse
import com.linkside.app.data.model.SaveRoundScoreRequest
import com.linkside.app.data.model.SendInvitesResponse
import com.linkside.app.data.model.VotePollRequest
import com.linkside.app.data.model.SendCodeRequest
import com.linkside.app.data.model.SendIdeaMessageRequest
import com.linkside.app.data.model.SendTripMessageRequest
import com.linkside.app.data.model.SendTeeTimeMessageRequest
import com.linkside.app.data.model.TeeTimeListResponse
import com.linkside.app.data.model.TeeTimeMessageResponse
import com.linkside.app.data.model.TeeTimeMessagesResponse
import com.linkside.app.data.model.TeeTimeResponse
import com.linkside.app.data.model.TeeTimeScorecardsResponse
import com.linkside.app.data.model.AddTournamentParticipantsRequest
import com.linkside.app.data.model.CreateTournamentProductRequest
import com.linkside.app.data.model.CreateTournamentRequest
import com.linkside.app.data.model.SendTournamentInvitesRequest
import com.linkside.app.data.model.SendTournamentInvitesResponse
import com.linkside.app.data.model.SetParticipantPaymentRequest
import com.linkside.app.data.model.PostTournamentAnnouncementRequest
import com.linkside.app.data.model.TournamentAnnouncementMutationResponse
import com.linkside.app.data.model.TournamentAnnouncementsResponse
import com.linkside.app.data.model.TournamentAssignResponse
import com.linkside.app.data.model.TournamentDetailResponse
import com.linkside.app.data.model.TournamentGroupsResponse
import com.linkside.app.data.model.TournamentMutationResponse
import com.linkside.app.data.model.TournamentPrizeHoleMutationResponse
import com.linkside.app.data.model.TournamentSponsorMutationResponse
import com.linkside.app.data.model.TournamentSponsorPaymentLinkResponse
import com.linkside.app.data.model.UpsertTournamentPrizeHoleRequest
import com.linkside.app.data.model.UpsertTournamentSponsorRequest
import com.linkside.app.data.model.TournamentParticipantsMutationResponse
import com.linkside.app.data.model.TournamentProductMutationResponse
import com.linkside.app.data.model.UpdateTournamentRequest
import com.linkside.app.data.model.TournamentParticipantResponse
import com.linkside.app.data.model.TournamentParticipantStatusRequest
import com.linkside.app.data.model.TournamentPaymentIntentRequest
import com.linkside.app.data.model.TournamentPaymentIntentResponse
import com.linkside.app.data.model.TournamentPrizeHolesResponse
import com.linkside.app.data.model.TournamentProductsResponse
import com.linkside.app.data.model.TournamentRegisterRequest
import com.linkside.app.data.model.TournamentRegisterResponse
import com.linkside.app.data.model.TournamentSponsorsResponse
import com.linkside.app.data.model.TournamentsListResponse
import com.linkside.app.data.model.ClaimSkinsPaidRequest
import com.linkside.app.data.model.ConfirmSkinsPaymentRequest
import com.linkside.app.data.model.JoinSkinsRequest
import com.linkside.app.data.model.MarkSkinsPaidRequest
import com.linkside.app.data.model.SkinsGame
import com.linkside.app.data.model.SkinsJoinResponse
import com.linkside.app.data.model.SkinsPaymentIntentResponse
import com.linkside.app.data.model.SkinsReminderResponse
import com.linkside.app.data.model.SkinsRemoveResponse
import com.linkside.app.data.model.MyTeamResponse
import com.linkside.app.data.model.TeamInviteRequest
import com.linkside.app.data.model.TeamInviteResponse
import com.linkside.app.data.model.UpdateTeamNameRequest
import com.linkside.app.data.model.TripMessageResponse
import com.linkside.app.data.model.TripMessagesResponse
import com.linkside.app.data.model.TripPaymentRequest
import com.linkside.app.data.model.TeamNameRequest
import com.linkside.app.data.model.TripRsvpRequest
import com.linkside.app.data.model.UpdateFriendGroupRequest
import com.linkside.app.data.model.UpdateInviteStatusRequest
import com.linkside.app.data.model.UpdateProfileRequest
import com.linkside.app.data.model.UserResponse
import com.linkside.app.data.model.VerifyCodeRequest
import com.linkside.app.data.model.WeatherFunSummaryRequest
import com.linkside.app.data.model.CourseSpecsCheck
import com.linkside.app.data.model.CourseTeeCandidatesResponse
import com.linkside.app.data.model.GolfStats
import com.linkside.app.data.model.HandicapsResponse
import com.linkside.app.data.model.ManualScorecardRequest
import com.linkside.app.data.model.RecapResponse
import com.linkside.app.data.model.ScorecardBatchRequest
import com.linkside.app.data.model.ScorecardBatchResponse
import com.linkside.app.data.model.ScorecardResponse
import com.linkside.app.data.model.ScorecardScanRequest
import com.linkside.app.data.model.ScorecardScanResponse
import com.linkside.app.data.model.ScorecardSpecsResponse
import com.linkside.app.data.model.SelectCourseSpecsRequest
import com.linkside.app.data.model.CreateWolfGameRequest
import com.linkside.app.data.model.LinkWolfPlayerRequest
import com.linkside.app.data.model.SaveWolfHoleRequest
import com.linkside.app.data.model.WolfGameResponse
import com.linkside.app.data.model.WeatherFunSummaryResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface LinksideApi {
    // Auth
    @POST("send-code")
    suspend fun sendCode(@Body body: SendCodeRequest): OkResponse

    @POST("verify-code")
    suspend fun verifyCode(@Body body: VerifyCodeRequest): OkResponse

    @POST("auth/google")
    suspend fun googleAuth(@Body body: GoogleAuthRequest): AuthResponse

    @POST("auth/email/login")
    suspend fun emailLogin(@Body body: EmailLoginRequest): AuthResponse

    @POST("auth/email/register")
    suspend fun emailRegister(@Body body: EmailRegisterRequest): AuthResponse

    @POST("auth/email/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): OkResponse

    @POST("auth/email/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): OkResponse

    @GET("me")
    suspend fun me(): UserResponse

    @PATCH("me")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): UserResponse

    @PATCH("me")
    suspend fun patchProfile(@Body body: Map<String, @JvmSuppressWildcards Any?>): UserResponse

    @DELETE("me")
    suspend fun deleteAccount(): OkResponse

    @POST("me/link-phone")
    suspend fun linkPhone(@Body body: LinkPhoneRequest): UserResponse

    @POST("me/link-email")
    suspend fun linkEmail(@Body body: LinkEmailRequest): UserResponse

    @POST("me/link-google")
    suspend fun linkGoogle(@Body body: GoogleAuthRequest): UserResponse

    @Multipart
    @POST("me/avatar")
    suspend fun uploadAvatar(@Part photo: MultipartBody.Part): UserResponse

    @DELETE("me/avatar")
    suspend fun deleteAvatar(): UserResponse

    // Golfers
    @GET("me/golfers")
    suspend fun fetchSavedGolfers(): GolfersResponse

    @PUT("me/golfers")
    suspend fun saveGolfers(@Body body: SaveGolfersRequest): GolfersResponse

    // Friend groups
    @GET("friend-groups")
    suspend fun fetchFriendGroups(): FriendGroupResponse

    @POST("friend-groups")
    suspend fun createFriendGroup(@Body body: CreateFriendGroupRequest): FriendGroupResponse

    @PUT("friend-groups/{id}")
    suspend fun updateFriendGroup(
        @Path(value = "id", encoded = true) id: String,
        @Body body: UpdateFriendGroupRequest,
    ): FriendGroupResponse

    @DELETE("friend-groups/{id}")
    suspend fun deleteFriendGroup(@Path(value = "id", encoded = true) id: String): OkResponse

    @PUT("friend-groups/reorder")
    suspend fun reorderFriendGroups(@Body body: ReorderFriendGroupsRequest): FriendGroupResponse

    // Contacts
    @POST("contacts/status")
    suspend fun checkContactStatuses(@Body body: ContactStatusRequest): ContactStatusResponse

    @POST("contacts/opt-in-message")
    suspend fun getOptInMessage(@Body body: OptInMessageRequest): ManualInvite

    // Tee times
    @GET("tee-times")
    suspend fun fetchTeeTimes(): TeeTimeListResponse

    @GET("tee-times/{id}")
    suspend fun fetchTeeTime(@Path("id") id: String): TeeTimeResponse

    @POST("tee-times")
    suspend fun createTeeTime(@Body body: CreateTeeTimeRequest): TeeTimeResponse

    @PATCH("tee-times/{id}")
    suspend fun updateTeeTime(
        @Path("id") id: String,
        @Body body: UpdateTeeTimeRequest,
    ): TeeTimeResponse

    @DELETE("tee-times/{id}")
    suspend fun deleteTeeTime(@Path("id") id: String): DeleteTeeTimeResponse

    @POST("tee-times/{id}/disable-autopilot")
    suspend fun disableAutopilot(
        @Path("id") id: String,
        @Body body: RequestBody,
    ): TeeTimeResponse

    @POST("tee-times/{id}/invites")
    suspend fun addTeeTimeInvites(
        @Path("id") id: String,
        @Body body: AddInvitesRequest,
    ): AddInvitesResponse

    /** Send invites for golfers saved via "Save without inviting". */
    @POST("tee-times/{id}/send-invites")
    suspend fun sendPendingInvites(@Path("id") id: String): SendInvitesResponse

    @POST("tee-times/{id}/invites/remove")
    suspend fun removeTeeTimeInvite(
        @Path("id") id: String,
        @Body body: RemoveInviteRequest,
    ): TeeTimeResponse

    @POST("tee-times/{id}/bump")
    suspend fun bumpInvitee(
        @Path("id") id: String,
        @Body body: BumpInviteeRequest,
    ): OkResponse

    @POST("tee-times/{id}/invites/toggle-invite-access")
    suspend fun toggleInviteAccess(
        @Path("id") id: String,
        @Body body: ToggleInviteAccessRequest,
    ): TeeTimeResponse

    @POST("tee-times/{id}/update-status")
    suspend fun updateInviteStatus(
        @Path("id") id: String,
        @Body body: UpdateInviteStatusRequest,
    ): TeeTimeResponse

    /** Same endpoint, with a body that omits unset keys (the server treats a present `notifyOnYes` as a change). */
    @POST("tee-times/{id}/update-status")
    suspend fun updateInviteStatusWithNote(
        @Path("id") id: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>,
    ): TeeTimeResponse

    @GET("tee-times/{id}/messages")
    suspend fun fetchTeeTimeMessages(@Path("id") id: String): TeeTimeMessagesResponse

    @POST("tee-times/{id}/messages")
    suspend fun sendTeeTimeMessage(
        @Path("id") id: String,
        @Body body: SendTeeTimeMessageRequest,
    ): TeeTimeMessageResponse

    @POST("tee-times/{id}/messages/{messageId}/reactions")
    suspend fun toggleTeeTimeReaction(
        @Path("id") id: String,
        @Path("messageId") messageId: String,
        @Body body: MessageReactionRequest,
    ): TeeTimeMessageResponse

    @GET("tee-times/{id}/photos")
    suspend fun fetchTeeTimePhotos(@Path("id") id: String): PhotosResponse

    @Multipart
    @POST("tee-times/{id}/photos")
    suspend fun uploadTeeTimePhoto(@Path("id") id: String, @Part photo: MultipartBody.Part): PhotoResponse

    @DELETE("tee-times/{id}/photos/{photoId}")
    suspend fun deleteTeeTimePhoto(@Path("id") id: String, @Path("photoId") photoId: String): OkResponse

    @POST("tee-times/{id}/score")
    suspend fun saveRoundScore(@Path("id") id: String, @Body body: SaveRoundScoreRequest): OkResponse

    @DELETE("tee-times/{id}/score")
    suspend fun deleteRoundScore(@Path("id") id: String): OkResponse

    @GET("round-scores")
    suspend fun fetchRoundScores(): RoundScoresResponse

    @GET("tee-times/{id}/scorecards")
    suspend fun fetchTeeTimeScorecards(@Path("id") id: String): TeeTimeScorecardsResponse

    @GET("tee-times/{id}/wolf")
    suspend fun fetchWolfGame(@Path("id") id: String): WolfGameResponse

    @POST("tee-times/{id}/wolf")
    suspend fun createWolfGame(
        @Path("id") id: String,
        @Body body: CreateWolfGameRequest,
    ): WolfGameResponse

    @PUT("tee-times/{id}/wolf/holes/{number}")
    suspend fun saveWolfHole(
        @Path("id") id: String,
        @Path("number") number: Int,
        @Body body: SaveWolfHoleRequest,
    ): WolfGameResponse

    @PUT("tee-times/{id}/wolf/players/{playerId}")
    suspend fun linkWolfPlayer(
        @Path("id") id: String,
        @Path("playerId") playerId: String,
        @Body body: LinkWolfPlayerRequest,
    ): WolfGameResponse

    @POST("tee-times/{id}/scorecards/manual")
    suspend fun addManualScorecard(
        @Path("id") id: String,
        @Body body: ManualScorecardRequest,
    ): ScorecardResponse

    @POST("tee-times/{id}/scorecards/scan")
    suspend fun scanTeeTimeScorecard(
        @Path("id") id: String,
        @Body body: ScorecardScanRequest,
    ): ScorecardScanResponse

    @POST("tee-times/{id}/scorecards/batch")
    suspend fun saveTeeTimeScorecards(
        @Path("id") id: String,
        @Body body: ScorecardBatchRequest,
    ): ScorecardBatchResponse

    @DELETE("tee-times/{id}/scorecards/{scorecardId}")
    suspend fun deleteTeeTimeScorecard(
        @Path("id") id: String,
        @Path("scorecardId") scorecardId: String,
    ): OkResponse

    @POST("tee-times/{id}/recap")
    suspend fun generateTeeTimeRecap(@Path("id") id: String): RecapResponse

    @GET("tee-times/{id}/handicaps")
    suspend fun fetchTeeTimeHandicaps(@Path("id") id: String): HandicapsResponse

    @GET("courses/specs")
    suspend fun fetchCourseSpecs(
        @Query("courseName") courseName: String,
        @Query("courseId") courseId: String? = null,
    ): CourseSpecsCheck

    @GET("courses/specs/tees")
    suspend fun fetchCourseTeeCandidates(
        @Query("externalCourseId") externalCourseId: String,
    ): CourseTeeCandidatesResponse

    @POST("courses/specs/select")
    suspend fun selectCourseSpecs(@Body body: SelectCourseSpecsRequest): CourseSpecsCheck

    @POST("scorecard/scan-specs")
    suspend fun scanScorecardSpecs(@Body body: ScorecardScanRequest): ScorecardSpecsResponse

    @GET("me/stats")
    suspend fun fetchStats(): GolfStats

    /** Shareable AI blurb for a completed round (free for all tiers). */
    @GET("tee-times/{id}/round-summary")
    suspend fun fetchRoundSummary(@Path("id") id: String): RoundSummaryResponse

    // Courses
    @GET("courses/search")
    suspend fun searchCourses(
        @Query("q") query: String,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
    ): CourseSearchResponse

    @GET("courses/location")
    suspend fun courseLocation(
        @Query("placeId") placeId: String? = null,
        @Query("name") name: String? = null,
    ): CourseLocationResponse

    @GET("courses/website")
    suspend fun courseWebsite(@Query("placeId") placeId: String): CourseWebsiteResponse

    @POST("weather/fun-summary")
    suspend fun weatherFunSummary(@Body body: WeatherFunSummaryRequest): WeatherFunSummaryResponse

    @GET("places/search")
    suspend fun searchPlaces(@Query("q") query: String): PlaceSearchResponse

    // Golf trips
    @GET("golf-trips")
    suspend fun fetchGolfTrips(): GolfTripsListResponse

    @GET("golf-trips/{id}")
    suspend fun fetchGolfTrip(@Path("id") id: String): GolfTripResponse

    @POST("golf-trips")
    suspend fun createGolfTrip(@Body body: CreateGolfTripRequest): GolfTripCreateResponse

    @PUT("golf-trips/{id}")
    suspend fun updateGolfTrip(@Path("id") id: String, @Body body: UpdateGolfTripRequest): GolfTripResponse

    @DELETE("golf-trips/{id}")
    suspend fun deleteGolfTrip(@Path("id") id: String): OkResponse

    @POST("golf-trips/{id}/invites")
    suspend fun addGolfTripInvites(
        @Path("id") id: String,
        @Body body: AddInvitesRequest,
    ): GolfTripCreateResponse

    @DELETE("golf-trips/{tripId}/invites/{phone}")
    suspend fun removeGolfTripInvite(
        @Path("tripId") tripId: String,
        @Path(value = "phone", encoded = true) phone: String,
    ): GolfTripResponse

    @POST("golf-trips/{id}/update-status")
    suspend fun updateGolfTripInviteStatus(
        @Path("id") id: String,
        @Body body: TripUpdateStatusRequest,
    ): GolfTripResponse

    @GET("golf-trips/{id}/payment-info")
    suspend fun tripPaymentInfo(@Path("id") id: String): TripPaymentInfoResponse

    @POST("golf-trips/{id}/payment-intent")
    suspend fun createTripPaymentIntent(
        @Path("id") id: String,
        @Body body: TripPaymentIntentRequest,
    ): TripPaymentIntentResponse

    @GET("stripe/connect/status")
    suspend fun stripeConnectStatus(): StripeConnectStatusResponse

    @POST("stripe/connect/onboard")
    suspend fun stripeConnectOnboard(@Body body: Map<String, String>): StripeConnectOnboardResponse

    @POST("golf-trips/{id}/rsvp")
    suspend fun rsvpGolfTrip(@Path("id") id: String, @Body body: TripRsvpRequest): GolfTripResponse

    @PATCH("golf-trips/{id}/invites/deposit-paid")
    suspend fun setTripDepositPaid(@Path("id") id: String, @Body body: TripPaymentRequest): GolfTripResponse

    @PATCH("golf-trips/{id}/invites/balance-paid")
    suspend fun setTripBalancePaid(@Path("id") id: String, @Body body: TripPaymentRequest): GolfTripResponse

    @GET("golf-trips/{id}/tee-times")
    suspend fun fetchTripTeeTimes(@Path("id") id: String): TeeTimeListResponse

    @GET("golf-trips/{id}/announcements")
    suspend fun fetchTripAnnouncements(@Path("id") id: String): TripAnnouncementsResponse

    @POST("golf-trips/{id}/announcements")
    suspend fun postTripAnnouncement(
        @Path("id") id: String,
        @Body body: PostAnnouncementRequest,
    ): PostAnnouncementResponse

    @PATCH("golf-trips/{id}/announcements/{announcementId}")
    suspend fun updateTripAnnouncement(
        @Path("id") id: String,
        @Path("announcementId") announcementId: String,
        @Body body: PostAnnouncementRequest,
    ): PostAnnouncementResponse

    @DELETE("golf-trips/{id}/announcements/{announcementId}")
    suspend fun deleteTripAnnouncement(
        @Path("id") id: String,
        @Path("announcementId") announcementId: String,
    ): OkResponse

    @PATCH("golf-trips/{id}/notify-on-yes")
    suspend fun setTripNotifyOnYes(
        @Path("id") id: String,
        @Body body: TripNotifyOnYesRequest,
    ): GolfTripResponse

    @POST("golf-trips/{id}/invites/toggle-invite-access")
    suspend fun toggleTripInviteAccess(
        @Path("id") id: String,
        @Body body: ToggleInviteAccessRequest,
    ): GolfTripResponse

    @GET("golf-trips/{id}/messages")
    suspend fun fetchTripMessages(@Path("id") id: String): TripMessagesResponse

    @POST("golf-trips/{id}/messages")
    suspend fun sendTripMessage(@Path("id") id: String, @Body body: SendTripMessageRequest): TripMessageResponse

    @POST("golf-trips/{id}/messages/{messageId}/reactions")
    suspend fun toggleTripReaction(
        @Path("id") id: String,
        @Path("messageId") messageId: String,
        @Body body: MessageReactionRequest,
    ): TripMessageResponse

    // POLLS (idea threads + golf-trip chats)

    @POST("idea-threads/{id}/polls")
    suspend fun createIdeaThreadPoll(
        @Path("id") id: String,
        @Body body: CreatePollRequest,
    ): IdeaMessageResponse

    @POST("golf-trips/{id}/polls")
    suspend fun createTripPoll(
        @Path("id") id: String,
        @Body body: CreatePollRequest,
    ): TripMessageResponse

    @POST("polls/{pollId}/vote")
    suspend fun votePoll(
        @Path("pollId") pollId: String,
        @Body body: VotePollRequest,
    ): PollResponse

    @POST("polls/{pollId}/close")
    suspend fun closePoll(@Path("pollId") pollId: String): PollResponse

    @DELETE("polls/{pollId}")
    suspend fun deletePoll(@Path("pollId") pollId: String): OkResponse

    @GET("golf-trips/{id}/photos")
    suspend fun fetchTripPhotos(@Path("id") id: String): PhotosResponse

    @Multipart
    @POST("golf-trips/{id}/photos")
    suspend fun uploadTripPhoto(@Path("id") id: String, @Part photo: MultipartBody.Part): PhotoResponse

    @DELETE("golf-trips/{id}/photos/{photoId}")
    suspend fun deleteTripPhoto(@Path("id") id: String, @Path("photoId") photoId: String): OkResponse

    // Idea threads
    @GET("idea-threads")
    suspend fun fetchIdeaThreads(): IdeaThreadsResponse

    @POST("idea-threads")
    suspend fun createIdeaThread(@Body body: CreateIdeaThreadRequest): IdeaThreadResponse

    @GET("idea-threads/{id}/messages")
    suspend fun fetchIdeaMessages(@Path("id") id: String): IdeaMessagesResponse

    @POST("idea-threads/{id}/messages")
    suspend fun sendIdeaMessage(
        @Path("id") id: String,
        @Body body: SendIdeaMessageRequest,
    ): IdeaMessageResponse

    /** Trip tee times only. Any assigned golfer or the trip host can set (or clear) it. */
    @PATCH("tee-times/{id}/team-name")
    suspend fun updateTeeTimeTeamName(
        @Path("id") id: String,
        @Body body: TeamNameRequest,
    ): TeeTimeResponse

    @POST("idea-threads/{id}/convert")
    suspend fun convertIdeaThread(
        @Path("id") id: String,
        @Body body: ConvertIdeaThreadRequest,
    ): ConvertIdeaThreadResponse

    @POST("idea-threads/{id}/leave")
    suspend fun leaveIdeaThread(@Path("id") id: String): OkResponse

    @DELETE("idea-threads/{id}")
    suspend fun deleteIdeaThread(@Path("id") id: String): OkResponse

    // Notifications
    @GET("notifications")
    suspend fun fetchNotifications(): NotificationsResponse

    @POST("notifications/mark-read")
    suspend fun markNotificationsRead(@Body body: MarkNotificationsReadRequest): OkResponse

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: String): OkResponse

    @POST("device-token")
    suspend fun registerDeviceToken(@Body body: DeviceTokenRequest): OkResponse

    @DELETE("device-token")
    suspend fun unregisterDeviceToken(): OkResponse

    @POST("me/sms-consent")
    suspend fun grantSmsConsent(): OkResponse

    @DELETE("me/sms-consent")
    suspend fun revokeSmsConsent(): OkResponse

    @GET("me/notification-prefs")
    suspend fun fetchNotificationPrefs(): NotificationPrefsResponse

    @PATCH("me/notification-prefs")
    suspend fun updateNotificationPref(@Body body: NotificationPrefRequest): OkResponse

    @GET("users/avatars")
    suspend fun fetchAvatars(@Query("ids") ids: String): AvatarsResponse

    // Tournaments (Bronze: list, detail, register)
    @GET("tournaments")
    suspend fun fetchTournaments(): TournamentsListResponse

    @GET("tournaments/{id}")
    suspend fun fetchTournament(@Path("id") id: String): TournamentDetailResponse

    @GET("tournaments/{id}/products")
    suspend fun fetchTournamentProducts(@Path("id") id: String): TournamentProductsResponse

    @POST("tournaments/{id}/register")
    suspend fun registerForTournament(
        @Path("id") id: String,
        @Body body: TournamentRegisterRequest,
    ): TournamentRegisterResponse

    @GET("tournaments/{id}/groups")
    suspend fun fetchTournamentGroups(@Path("id") id: String): TournamentGroupsResponse

    @GET("tournaments/{id}/my-participant")
    suspend fun fetchMyParticipant(@Path("id") id: String): TournamentParticipantResponse

    @GET("tournaments/{id}/my-team")
    suspend fun fetchMyTeam(@Path("id") id: String): MyTeamResponse

    @PATCH("tournaments/{id}/my-team/name")
    suspend fun updateTeamName(
        @Path("id") id: String,
        @Body body: UpdateTeamNameRequest,
    ): OkResponse

    @POST("tournaments/{id}/team-invite")
    suspend fun sendTeamInvites(
        @Path("id") id: String,
        @Body body: TeamInviteRequest,
    ): TeamInviteResponse

    @POST("tournaments/{id}/payment-intent")
    suspend fun createTournamentPaymentIntent(
        @Path("id") id: String,
        @Body body: TournamentPaymentIntentRequest,
    ): TournamentPaymentIntentResponse

    @GET("tournaments/{id}/sponsors")
    suspend fun fetchTournamentSponsors(@Path("id") id: String): TournamentSponsorsResponse

    @GET("tournaments/{id}/prize-holes")
    suspend fun fetchTournamentPrizeHoles(@Path("id") id: String): TournamentPrizeHolesResponse

    @GET("tournaments/{id}/announcements")
    suspend fun fetchTournamentAnnouncements(@Path("id") id: String): TournamentAnnouncementsResponse

    @POST("tournaments")
    suspend fun createTournament(@Body body: CreateTournamentRequest): TournamentMutationResponse

    @PATCH("tournaments/{id}")
    suspend fun updateTournament(
        @Path("id") id: String,
        @Body body: UpdateTournamentRequest,
    ): TournamentMutationResponse

    @DELETE("tournaments/{id}")
    suspend fun deleteTournament(@Path("id") id: String): OkResponse

    @POST("tournaments/{id}/products")
    suspend fun createTournamentProduct(
        @Path("id") id: String,
        @Body body: CreateTournamentProductRequest,
    ): TournamentProductMutationResponse

    @DELETE("tournaments/{id}/products/{productId}")
    suspend fun deleteTournamentProduct(
        @Path("id") id: String,
        @Path("productId") productId: String,
    ): OkResponse

    @POST("tournaments/{id}/participants")
    suspend fun addTournamentParticipants(
        @Path("id") id: String,
        @Body body: AddTournamentParticipantsRequest,
    ): TournamentParticipantsMutationResponse

    @DELETE("tournaments/{id}/participants/{phone}")
    suspend fun removeTournamentParticipant(
        @Path("id") id: String,
        @Path(value = "phone", encoded = true) phone: String,
    ): OkResponse

    @PATCH("tournaments/{id}/participants/{participantId}/register")
    suspend fun hostRegisterParticipant(
        @Path("id") id: String,
        @Path("participantId") participantId: String,
    ): TournamentParticipantResponse

    @PATCH("tournaments/{id}/participants/{participantId}/payment")
    suspend fun setParticipantPayment(
        @Path("id") id: String,
        @Path("participantId") participantId: String,
        @Body body: SetParticipantPaymentRequest,
    ): TournamentParticipantResponse

    @POST("tournaments/{id}/participants/{participantId}/refund")
    suspend fun refundParticipant(
        @Path("id") id: String,
        @Path("participantId") participantId: String,
    ): TournamentParticipantResponse

    @POST("tournaments/{id}/send-invites")
    suspend fun sendTournamentInvites(
        @Path("id") id: String,
        @Body body: SendTournamentInvitesRequest,
    ): SendTournamentInvitesResponse

    @PATCH("tournaments/{id}/participants/assign")
    suspend fun assignTournamentGroups(
        @Path("id") id: String,
        @Body body: RequestBody,
    ): TournamentAssignResponse

    @POST("tournaments/{id}/auto-assign")
    suspend fun autoAssignTournamentGroups(
        @Path("id") id: String,
        @Body body: Map<String, String>,
    ): TournamentGroupsResponse

    @PATCH("tournaments/{id}/checkin/{participantId}")
    suspend fun checkInParticipant(
        @Path("id") id: String,
        @Path("participantId") participantId: String,
    ): TournamentParticipantResponse

    @GET("tournaments/{id}/skins")
    suspend fun fetchSkinsGame(@Path("id") id: String): SkinsGame

    @POST("tournaments/{id}/skins/entries")
    suspend fun joinSkinsGame(
        @Path("id") id: String,
        @Body body: JoinSkinsRequest = JoinSkinsRequest(),
    ): SkinsJoinResponse

    @PATCH("tournaments/{id}/skins/entries/{entryId}")
    suspend fun markSkinsEntryPaid(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
        @Body body: MarkSkinsPaidRequest,
    ): OkResponse

    @DELETE("tournaments/{id}/skins/entries/{entryId}")
    suspend fun removeSkinsEntry(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
    ): SkinsRemoveResponse

    @POST("tournaments/{id}/skins/entries/{entryId}/payment-intent")
    suspend fun createSkinsPaymentIntent(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
        @Body body: Map<String, String> = emptyMap(),
    ): SkinsPaymentIntentResponse

    @POST("tournaments/{id}/skins/entries/{entryId}/confirm-payment")
    suspend fun confirmSkinsPayment(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
        @Body body: ConfirmSkinsPaymentRequest,
    ): OkResponse

    @POST("tournaments/{id}/skins/entries/{entryId}/claim-paid")
    suspend fun claimSkinsPaid(
        @Path("id") id: String,
        @Path("entryId") entryId: String,
        @Body body: ClaimSkinsPaidRequest,
    ): OkResponse

    @POST("tournaments/{id}/skins/remind-unpaid")
    suspend fun remindUnpaidSkins(
        @Path("id") id: String,
        @Body body: Map<String, String> = emptyMap(),
    ): SkinsReminderResponse

    @POST("tournaments/{id}/announcements")
    suspend fun postTournamentAnnouncement(
        @Path("id") id: String,
        @Body body: PostTournamentAnnouncementRequest,
    ): TournamentAnnouncementMutationResponse

    @POST("tournaments/{id}/sponsors")
    suspend fun createTournamentSponsor(
        @Path("id") id: String,
        @Body body: UpsertTournamentSponsorRequest,
    ): TournamentSponsorMutationResponse

    @PUT("tournaments/{id}/sponsors/{sponsorId}")
    suspend fun updateTournamentSponsor(
        @Path("id") id: String,
        @Path("sponsorId") sponsorId: String,
        @Body body: UpsertTournamentSponsorRequest,
    ): TournamentSponsorMutationResponse

    @DELETE("tournaments/{id}/sponsors/{sponsorId}")
    suspend fun deleteTournamentSponsor(
        @Path("id") id: String,
        @Path("sponsorId") sponsorId: String,
    ): OkResponse

    @POST("tournaments/{id}/sponsors/{sponsorId}/payment-link")
    suspend fun createSponsorPaymentLink(
        @Path("id") id: String,
        @Path("sponsorId") sponsorId: String,
        @Body body: Map<String, String>,
    ): TournamentSponsorPaymentLinkResponse

    @POST("tournaments/{id}/prize-holes")
    suspend fun createTournamentPrizeHole(
        @Path("id") id: String,
        @Body body: UpsertTournamentPrizeHoleRequest,
    ): TournamentPrizeHoleMutationResponse

    @PUT("tournaments/{id}/prize-holes/{prizeHoleId}")
    suspend fun updateTournamentPrizeHole(
        @Path("id") id: String,
        @Path("prizeHoleId") prizeHoleId: String,
        @Body body: UpsertTournamentPrizeHoleRequest,
    ): TournamentPrizeHoleMutationResponse

    @DELETE("tournaments/{id}/prize-holes/{prizeHoleId}")
    suspend fun deleteTournamentPrizeHole(
        @Path("id") id: String,
        @Path("prizeHoleId") prizeHoleId: String,
    ): OkResponse

    @GET("outings")
    suspend fun fetchOutings(): OutingsListResponse

    @GET("outings/{id}")
    suspend fun fetchOuting(@Path("id") id: String): OutingResponse

    @POST("outings")
    suspend fun createOuting(@Body body: CreateOutingRequest): OutingResponse

    @PATCH("outings/{id}")
    suspend fun updateOuting(@Path("id") id: String, @Body body: UpdateOutingRequest): OutingResponse

    @DELETE("outings/{id}")
    suspend fun cancelOuting(@Path("id") id: String): OkResponse

    @POST("outings/{outingId}/assign")
    suspend fun reassignOutingGolfer(
        @Path("outingId") outingId: String,
        @Body body: OutingAssignRequest,
    ): OutingResponse

    @POST("outings/{outingId}/invites")
    suspend fun addOutingInvites(
        @Path("outingId") outingId: String,
        @Body body: AddInvitesRequest,
    ): OutingResponse

    @POST("outings/{outingId}/remove-invite")
    suspend fun removeOutingInvite(
        @Path("outingId") outingId: String,
        @Body body: OutingRemoveInviteRequest,
    ): OutingResponse

    @POST("outings/{outingId}/rsvp")
    suspend fun setOutingRsvp(
        @Path("outingId") outingId: String,
        @Body body: OutingRsvpRequest,
    ): OutingResponse

    // Self RSVP update (e.g. withdraw). Backend matches by the authenticated user,
    // so the path segment is only a placeholder.
    @PATCH("tournaments/{id}/participants/{ref}")
    suspend fun updateTournamentParticipantStatus(
        @Path("id") id: String,
        @Path("ref") ref: String,
        @Body body: TournamentParticipantStatusRequest,
    ): TournamentParticipantResponse

    // Simulator rentals. Catalog / availability / quote / weather are public.
    @GET("simulator/catalog")
    suspend fun fetchSimulatorCatalog(): SimulatorCatalog

    @GET("simulator/availability")
    suspend fun fetchSimulatorAvailability(
        @Query("from") from: String,
        @Query("to") to: String,
    ): SimulatorAvailabilityResponse

    @GET("simulator/travel-quote")
    suspend fun simulatorTravelQuote(
        @Query("zip") zip: String,
        @Query("address") address: String? = null,
        @Query("city") city: String? = null,
        @Query("state") state: String? = null,
    ): SimulatorTravelQuote

    @GET("simulator/weather")
    suspend fun fetchSimulatorWeather(
        @Query("zip") zip: String,
        @Query("date") date: String,
    ): SimulatorWeather

    @GET("simulator/bookings")
    suspend fun fetchMySimulatorBookings(): SimulatorBookingsListResponse

    @GET("simulator/bookings/{id}")
    suspend fun fetchSimulatorBooking(@Path("id") id: String): SimulatorBookingResponse

    @POST("simulator/validate-discount")
    suspend fun validateSimulatorDiscount(@Body body: SimulatorDiscountRequest): SimulatorDiscountResponse

    @POST("simulator/bookings")
    suspend fun createSimulatorBooking(@Body body: SimulatorCreateBookingRequest): SimulatorCreateBookingResponse

    @POST("simulator/bookings/{id}/payment-sheet")
    suspend fun simulatorBookingPaymentSheet(@Path("id") id: String): SimulatorPaymentSheetResponse

    @POST("simulator/bookings/{id}/balance-checkout")
    suspend fun simulatorBalanceCheckout(@Path("id") id: String): SimulatorCheckoutUrlResponse

    @POST("expo/join")
    suspend fun expoJoin(@Body body: ExpoJoinRequest): ExpoJoinResponse

    @GET("expo/status")
    suspend fun expoStatus(@Query("eventId") eventId: String): ExpoStatusResponse

    @POST("expo/spin-token")
    suspend fun expoSpinToken(@Body body: ExpoJoinRequest): ExpoSpinTokenResponse

    @POST("swing/analyze")
    suspend fun analyzeSwing(@Body body: SwingAnalyzeRequest): SwingAnalyzeResponse

    @GET("admin/simulator/bookings")
    suspend fun adminFetchSimulatorBookings(
        @Query("status") status: String? = null,
        @Query("q") search: String? = null,
    ): SimulatorBookingsListResponse

    @GET("admin/simulator/bookings/{id}")
    suspend fun adminFetchSimulatorBooking(@Path("id") id: String): SimulatorBookingResponse

    @POST("admin/simulator/bookings/{id}/delivery-signature")
    suspend fun adminSubmitDeliverySignature(
        @Path("id") id: String,
        @Body body: DeliverySignatureRequest,
    ): SimulatorBookingResponse

    @POST("internal/crash-report")
    suspend fun uploadCrashReport(@Body body: CrashReportRequest): OkResponse
}

object ApiClient {
    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    fun create(tokenStore: TokenStore): LinksideApi {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val token = tokenStore.readToken()
            val authenticated = if (!token.isNullOrBlank()) {
                request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                request
            }
            chain.proceed(authenticated)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val baseUrl = ensureTrailingSlash(BuildConfig.API_BASE_URL)
        if (BuildConfig.DEBUG) {
            android.util.Log.i("LinksideApi", "Retrofit baseUrl=$baseUrl")
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi).withNullSerialization())
            .build()
            .create(LinksideApi::class.java)
    }

    private fun ensureTrailingSlash(url: String): String =
        if (url.endsWith("/")) url else "$url/"
}

suspend fun <T> runApi(block: suspend () -> T): T {
    return try {
        block()
    } catch (e: HttpException) {
        throw ApiException(parseApiError(e.response()?.errorBody()?.string()))
    }
}
