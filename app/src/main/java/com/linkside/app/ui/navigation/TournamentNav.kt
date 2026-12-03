package com.linkside.app.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.linkside.app.BuildConfig
import com.linkside.app.data.model.User
import com.linkside.app.data.model.teamInviteSmsBody
import com.linkside.app.data.model.tournamentJoinUrl
import com.linkside.app.ui.tournaments.TournamentDetailScreen
import com.linkside.app.ui.tournaments.TournamentJoinPrefill
import com.linkside.app.ui.tournaments.TournamentJoinScreen
import com.linkside.app.ui.tournaments.TournamentMyTeamScreen
import com.linkside.app.viewmodel.GolfersUiState
import com.linkside.app.viewmodel.TournamentUiState
import com.linkside.app.viewmodel.TournamentViewModel

fun NavGraphBuilder.tournamentPlayerRoutes(
    nav: NavHostController,
    fallbackRoute: String,
    user: User,
    tournamentViewModel: TournamentViewModel,
    tournamentState: TournamentUiState,
    golfersState: GolfersUiState,
    context: Context,
) {
    composable(
        route = Routes.TournamentDetail,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        LaunchedEffect(id) { tournamentViewModel.loadTournament(id) }
        val tournament = tournamentState.selected?.takeIf { it.id == id }
            ?: tournamentState.tournaments.firstOrNull { it.id == id }
        if (tournament != null) {
            TournamentDetailScreen(
                tournament = tournament,
                participants = tournamentState.participants,
                products = tournamentState.products,
                sponsors = tournamentState.sponsors,
                prizeHoles = tournamentState.prizeHoles,
                announcements = tournamentState.announcements,
                currentUserId = user.id,
                user = user,
                savedGolfers = golfersState.golfers,
                isLoading = tournamentState.isLoading,
                isWithdrawing = tournamentState.isWithdrawing,
                onBack = { nav.safePopBack(fallbackRoute) },
                onJoin = { nav.navigate(Routes.tournamentJoin(id)) { launchSingleTop = true } },
                onMyTeam = { nav.navigate(Routes.tournamentMyTeam(id)) { launchSingleTop = true } },
                onWithdraw = {
                    tournamentViewModel.withdraw(id, user.phone ?: user.id) {
                        Toast.makeText(context, "You’ve withdrawn.", Toast.LENGTH_SHORT).show()
                    }
                },
            )
        } else {
            LoadingWithBack(onBack = { nav.safePopBack(fallbackRoute) })
        }
    }
    composable(
        route = Routes.TournamentJoin,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        LaunchedEffect(id) { tournamentViewModel.loadTournament(id) }
        val tournament = tournamentState.selected?.takeIf { it.id == id }
            ?: tournamentState.tournaments.firstOrNull { it.id == id }
        if (tournament != null) {
            val prefill = TournamentJoinPrefill.groupName
            TournamentJoinScreen(
                tournament = tournament,
                user = user,
                products = tournamentState.products,
                sponsors = tournamentState.sponsors,
                groupParticipants = tournamentState.groupParticipants.ifEmpty { tournamentState.participants },
                myParticipant = tournamentState.myParticipant,
                pendingPayment = tournamentState.pendingPayment,
                isLoading = tournamentState.isLoading,
                isRegistering = tournamentState.isRegistering,
                isWithdrawing = tournamentState.isWithdrawing,
                errorMessage = tournamentState.errorMessage,
                savedGolfers = golfersState.golfers,
                friendGroups = golfersState.groups,
                prefillGroupName = prefill,
                onBack = {
                    TournamentJoinPrefill.groupName = null
                    nav.safePopBack(fallbackRoute)
                },
                onRegister = { productIds, teammates, groupName, teamName ->
                    TournamentJoinPrefill.groupName = null
                    tournamentViewModel.registerJoin(
                        id = id,
                        productIds = productIds,
                        teammates = teammates,
                        groupName = groupName,
                        teamName = teamName,
                    ) { waitlisted, participant ->
                        if (waitlisted) {
                            Toast.makeText(context, "You’re on the waitlist.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "You’re registered!", Toast.LENGTH_SHORT).show()
                        }
                        val teamId = participant?.teamId
                        if (!waitlisted && teamId != null && teammates.isNotEmpty()) {
                            tournamentViewModel.inviteTeammates(id, teamId, teammates) { invited ->
                                openTeamInviteSms(context, user, tournament, invited)
                            }
                        }
                    }
                },
                onStartPayment = { productIds, teammates, groupName, teamName ->
                    TournamentJoinPrefill.groupName = null
                    tournamentViewModel.startPayment(id, productIds, groupName, teamName, teammates)
                },
                onPaymentCompleted = {
                    val teammates = tournamentState.pendingPayment?.teammates.orEmpty()
                    tournamentViewModel.confirmPaidRegistration { waitlisted, participant ->
                        if (waitlisted) {
                            Toast.makeText(context, "You’re on the waitlist.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "You’re registered!", Toast.LENGTH_SHORT).show()
                        }
                        val teamId = participant?.teamId
                        if (!waitlisted && teamId != null && teammates.isNotEmpty()) {
                            tournamentViewModel.inviteTeammates(id, teamId, teammates) { invited ->
                                openTeamInviteSms(context, user, tournament, invited)
                            }
                        }
                    }
                },
                onPaymentCanceled = { tournamentViewModel.cancelPayment() },
                onPaymentFailed = { tournamentViewModel.paymentFailed(it) },
                onWithdraw = {
                    tournamentViewModel.withdraw(id, user.phone ?: user.id) {
                        Toast.makeText(context, "You’ve withdrawn.", Toast.LENGTH_SHORT).show()
                    }
                },
                onInviteTeammates = { teamId, teammates ->
                    tournamentViewModel.inviteTeammates(id, teamId, teammates) { invited ->
                        openTeamInviteSms(context, user, tournament, invited)
                    }
                },
                onUpdateTeamName = { name -> tournamentViewModel.updateTeamName(id, name) },
                onOpenSms = { phones, body -> openSms(context, phones, body) },
            )
        } else {
            LoadingWithBack(onBack = { nav.safePopBack(fallbackRoute) })
        }
    }
    composable(
        route = Routes.TournamentMyTeam,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        LaunchedEffect(id) { tournamentViewModel.loadTournament(id) }
        val tournament = tournamentState.selected?.takeIf { it.id == id }
            ?: tournamentState.tournaments.firstOrNull { it.id == id }
        if (tournament != null) {
            TournamentMyTeamScreen(
                tournament = tournament,
                user = user,
                myTeam = tournamentState.myTeam,
                isLoading = tournamentState.isLoading,
                isInviting = tournamentState.isInvitingTeam,
                errorMessage = tournamentState.errorMessage,
                savedGolfers = golfersState.golfers,
                friendGroups = golfersState.groups,
                onBack = { nav.safePopBack(fallbackRoute) },
                onLoad = { tournamentViewModel.loadMyTeam(id) },
                onInvite = { teamId, teammates ->
                    tournamentViewModel.inviteTeammates(id, teamId, teammates) { invited ->
                        openTeamInviteSms(context, user, tournament, invited)
                    }
                },
                onOpenSms = { phones, body -> openSms(context, phones, body) },
            )
        } else {
            LoadingWithBack(onBack = { nav.safePopBack(fallbackRoute) })
        }
    }
}

private fun openTeamInviteSms(
    context: Context,
    user: User,
    tournament: com.linkside.app.data.model.Tournament,
    invited: List<com.linkside.app.data.model.TournamentParticipant>,
) {
    val phones = invited.filter { it.userId == null }.mapNotNull { it.phone?.takeIf { phone -> phone.isNotBlank() } }
    if (phones.isEmpty()) return
    val group = invited.mapNotNull { it.groupName?.takeIf { name -> name.isNotBlank() } }.firstOrNull()
    val body = teamInviteSmsBody(
        captainName = user.displayName.ifBlank { "Your teammate" },
        tournamentName = tournament.name,
        dateLabel = tournament.formattedDate(),
        courseName = tournament.courseName,
        joinUrl = tournamentJoinUrl(BuildConfig.API_BASE_URL, tournament.id, group),
    )
    openSms(context, phones, body)
}

private fun openSms(context: Context, phones: List<String>, body: String) {
    val first = phones.firstOrNull() ?: return
    val smsUri = Uri.parse("smsto:${Uri.encode(first)}")
    val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
        putExtra("sms_body", body)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Could not open Messages.", Toast.LENGTH_LONG).show()
    }
    if (phones.size > 1) {
        Toast.makeText(
            context,
            "Invite draft opened. ${phones.size - 1} more teammate(s) still need a text.",
            Toast.LENGTH_LONG,
        ).show()
    }
}
