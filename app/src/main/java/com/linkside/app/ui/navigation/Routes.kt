package com.linkside.app.ui.navigation

object Routes {
    const val Welcome = "welcome"
    const val PhoneLogin = "phone_login"
    const val EmailAuth = "email_auth"
    const val VerifyCode = "verify_code/{phone}"
    const val Onboarding = "onboarding"

    const val HomeMain = "home_main"
    const val Golfers = "golfers_main"
    const val SimulatorsMain = "simulators_main"
    const val SimulatorBooking = "simulator_booking/{packageSlug}"
    const val SimulatorMyBookings = "simulator_my_bookings"
    const val SimulatorBookingDetail = "simulator_booking_detail/{id}"
    const val SimulatorBookingConfirm = "simulator_booking_confirm/{id}"
    const val TripsMain = "trips_main"
    const val CreateTeeTime = "create_tee_time"
    const val CreateOuting = "create_outing"
    const val OutingDetail = "outing_detail/{id}"
    const val EditOuting = "edit_outing/{id}"
    const val OnlineBooking = "online_booking"
    const val ComingSoonTrip = "coming_soon_trip"
    const val CreateGolfTrip = "create_golf_trip"
    const val EditGolfTrip = "edit_golf_trip/{id}"
    const val ManageTripInvitees = "manage_trip_invitees/{id}"
    const val ComingSoonSwing = "coming_soon_swing"
    const val EditTeeTime = "edit_tee_time/{id}"
    const val TeeTimeDetail = "tee_time_detail/{id}"
    const val TeeTimeChat = "tee_time_chat/{id}"
    const val TripDetail = "trip_detail/{id}"
    const val TripChat = "trip_chat/{id}"
    const val FriendGroups = "friend_groups"
    const val EditGroup = "edit_group/{id}"
    const val GolferPicker = "golfer_picker"
    const val IdeaThreads = "idea_threads"
    const val IdeaThreadDetail = "idea_thread_detail/{id}"
    const val CreateIdeaThread = "create_idea_thread"
    const val Notifications = "notifications"
    const val ManageInvitees = "manage_invitees/{id}"
    const val Scorecards = "scorecards/{id}"
    const val EnterScores = "enter_scores/{id}"
    const val Stats = "stats"
    const val RoundSummary = "round_summary/{id}"
    const val PlayerOfTheDay = "player_of_the_day/{id}"
    const val Tournaments = "tournaments"
    const val TournamentDetail = "tournament_detail/{id}"
    const val TournamentJoin = "tournament_join/{id}"
    const val TournamentMyTeam = "tournament_my_team/{id}"
    const val CreateTournament = "create_tournament"
    const val CreateTournamentWizard = "create_tournament_wizard"
    const val CreateTournamentManual = "create_tournament_manual"
    const val EditTournament = "edit_tournament/{id}"
    const val ManageTournamentProducts = "manage_tournament_products/{id}"
    const val ManageTournamentParticipants = "manage_tournament_participants/{id}"
    const val ForgotPassword = "forgot_password"
    const val LinkEmail = "link_email"
    fun verifyCode(phone: String): String = "verify_code/${phone.encodeRoute()}"
    fun teeTimeDetail(id: String): String = "tee_time_detail/${id.encodeRoute()}"
    fun editTeeTime(id: String): String = "edit_tee_time/${id.encodeRoute()}"
    fun teeTimeChat(id: String): String = "tee_time_chat/${id.encodeRoute()}"
    fun tripDetail(id: String): String = "trip_detail/${id.encodeRoute()}"
    fun tripChat(id: String): String = "trip_chat/${id.encodeRoute()}"
    fun editGolfTrip(id: String): String = "edit_golf_trip/${id.encodeRoute()}"
    fun manageTripInvitees(id: String): String = "manage_trip_invitees/${id.encodeRoute()}"
    fun ideaThreadDetail(id: String): String = "idea_thread_detail/${id.encodeRoute()}"
    fun editGroup(id: String?): String = "edit_group/${(id ?: "new").encodeRoute()}"
    fun manageInvitees(id: String): String = "manage_invitees/${id.encodeRoute()}"
    fun scorecards(id: String): String = "scorecards/${id.encodeRoute()}"
    fun enterScores(id: String): String = "enter_scores/${id.encodeRoute()}"
    fun roundSummary(id: String): String = "round_summary/${id.encodeRoute()}"
    fun playerOfTheDay(id: String): String = "player_of_the_day/${id.encodeRoute()}"
    fun tournamentDetail(id: String): String = "tournament_detail/${id.encodeRoute()}"
    fun tournamentJoin(id: String): String = "tournament_join/${id.encodeRoute()}"
    fun tournamentMyTeam(id: String): String = "tournament_my_team/${id.encodeRoute()}"
    fun editTournament(id: String): String = "edit_tournament/${id.encodeRoute()}"
    fun manageTournamentProducts(id: String): String = "manage_tournament_products/${id.encodeRoute()}"
    fun manageTournamentParticipants(id: String): String = "manage_tournament_participants/${id.encodeRoute()}"
    fun outingDetail(id: String): String = "outing_detail/${id.encodeRoute()}"
    fun editOuting(id: String): String = "edit_outing/${id.encodeRoute()}"
    fun simulatorBooking(packageSlug: String): String = "simulator_booking/${packageSlug.encodeRoute()}"
    fun simulatorBookingDetail(id: String): String = "simulator_booking_detail/${id.encodeRoute()}"
    fun simulatorBookingConfirm(id: String): String = "simulator_booking_confirm/${id.encodeRoute()}"
}

enum class MainTab(val tag: Int, val label: String) {
    Home(0, "Home"),
    Simulators(5, "Simulators"),
    Trips(1, "Trips"),
    Tourneys(2, "Tourneys"),
    Profile(4, "Profile");

    companion object {
        fun fromTag(tag: Int): MainTab = entries.firstOrNull { it.tag == tag } ?: Home
    }
}

private fun String.encodeRoute(): String = java.net.URLEncoder.encode(this, Charsets.UTF_8.name())

fun String.decodeRoute(): String = java.net.URLDecoder.decode(this, Charsets.UTF_8.name())
