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
import com.linkside.app.ui.tournaments.CreateTournamentEntryScreen
import com.linkside.app.ui.tournaments.CreateTournamentScreen
import com.linkside.app.ui.tournaments.EditTournamentScreen
import com.linkside.app.ui.tournaments.ManageProductsScreen
import com.linkside.app.ui.tournaments.ManageTournamentParticipantsScreen
import com.linkside.app.ui.tournaments.TournamentDetailScreen
import com.linkside.app.ui.tournaments.TournamentJoinPrefill
import com.linkside.app.ui.tournaments.TournamentJoinScreen
import com.linkside.app.ui.tournaments.TournamentMyTeamScreen
import com.linkside.app.ui.tournaments.TournamentSetupWizardScreen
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
                onEdit = { nav.navigate(Routes.editTournament(id)) { launchSingleTop = true } },
                onManageProducts = { nav.navigate(Routes.manageTournamentProducts(id)) { launchSingleTop = true } },
                onManageParticipants = { nav.navigate(Routes.manageTournamentParticipants(id)) { launchSingleTop = true } },
                onConnectStripe = {
                    tournamentViewModel.startStripeOnboard { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                },
                onCancelTournament = {
                    tournamentViewModel.deleteTournament(id) {
                        Toast.makeText(context, "Tournament canceled.", Toast.LENGTH_SHORT).show()
                        nav.safePopBack(fallbackRoute)
                    }
                },
                stripeConnected = tournamentState.stripeConnected,
                isOnboarding = tournamentState.isOnboarding,
            )
            LaunchedEffect(id, tournament.isCreator(user.id), tournament.paymentMode) {
                if (tournament.isCreator(user.id) && tournament.paymentMode != "external") {
                    tournamentViewModel.loadStripeStatus()
                }
            }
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
    composable(Routes.CreateTournament) {
        CreateTournamentEntryScreen(
            onBack = { nav.safePopBack(fallbackRoute) },
            onWizard = { nav.navigate(Routes.CreateTournamentWizard) },
            onManual = { nav.navigate(Routes.CreateTournamentManual) },
        )
    }
    composable(Routes.CreateTournamentWizard) {
        TournamentSetupWizardScreen(
            courseResults = tournamentState.courseSearchResults,
            isSearchingCourse = tournamentState.isSearchingCourses,
            isSaving = tournamentState.isSaving,
            errorMessage = tournamentState.errorMessage,
            onBack = { nav.popBackStack() },
            onSearchCourse = { tournamentViewModel.searchCourses(it) },
            onClearCourseSearch = { tournamentViewModel.clearCourseSearch() },
            onCreate = { form, status ->
                tournamentViewModel.createTournament(form.toCreateRequest(status)) { created ->
                    nav.navigate(Routes.tournamentDetail(created.id)) {
                        popUpTo(fallbackRoute) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            },
        )
    }
    composable(Routes.CreateTournamentManual) {
        CreateTournamentScreen(
            courseResults = tournamentState.courseSearchResults,
            isSearchingCourse = tournamentState.isSearchingCourses,
            isSaving = tournamentState.isSaving,
            errorMessage = tournamentState.errorMessage,
            onBack = { nav.popBackStack() },
            onSearchCourse = { tournamentViewModel.searchCourses(it) },
            onClearCourseSearch = { tournamentViewModel.clearCourseSearch() },
            onCreate = { form, status ->
                tournamentViewModel.createTournament(form.toCreateRequest(status)) { created ->
                    nav.navigate(Routes.tournamentDetail(created.id)) {
                        popUpTo(fallbackRoute) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            },
        )
    }
    composable(
        route = Routes.EditTournament,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        val tournament = tournamentState.selected?.takeIf { it.id == id }
            ?: tournamentState.tournaments.firstOrNull { it.id == id }
        if (tournament != null) {
            EditTournamentScreen(
                tournament = tournament,
                courseResults = tournamentState.courseSearchResults,
                isSearchingCourse = tournamentState.isSearchingCourses,
                isSaving = tournamentState.isSaving,
                errorMessage = tournamentState.errorMessage,
                onBack = { nav.popBackStack() },
                onSearchCourse = { tournamentViewModel.searchCourses(it) },
                onClearCourseSearch = { tournamentViewModel.clearCourseSearch() },
                onSave = { form ->
                    tournamentViewModel.updateTournament(id, form.toUpdateRequest()) {
                        nav.popBackStack()
                    }
                },
            )
        } else {
            LoadingWithBack(onBack = { nav.popBackStack() })
        }
    }
    composable(
        route = Routes.ManageTournamentProducts,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        LaunchedEffect(id) { tournamentViewModel.loadTournament(id) }
        ManageProductsScreen(
            products = tournamentState.products,
            isSaving = tournamentState.isSaving,
            errorMessage = tournamentState.errorMessage,
            onBack = { nav.popBackStack() },
            onAdd = { name, cents, desc, addon ->
                tournamentViewModel.addProduct(id, name, cents, desc, addon)
            },
            onDelete = { tournamentViewModel.deleteProduct(id, it.id) },
        )
    }
    composable(
        route = Routes.ManageTournamentParticipants,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
        LaunchedEffect(id) { tournamentViewModel.loadTournament(id) }
        val tournament = tournamentState.selected?.takeIf { it.id == id }
            ?: tournamentState.tournaments.firstOrNull { it.id == id }
        if (tournament != null) {
            ManageTournamentParticipantsScreen(
                tournament = tournament,
                user = user,
                participants = tournamentState.participants,
                savedGolfers = golfersState.golfers,
                friendGroups = golfersState.groups,
                isSaving = tournamentState.isSaving,
                errorMessage = tournamentState.errorMessage,
                onBack = { nav.popBackStack() },
                onAdd = { tournamentViewModel.addParticipants(id, it) },
                onRemove = { p ->
                    p.phone?.let { tournamentViewModel.removeParticipant(id, it) }
                },
                onHostRegister = { tournamentViewModel.hostRegisterParticipant(id, it.id) },
                onSetPaid = { p, paid -> tournamentViewModel.setParticipantPayment(id, p.id, paid) },
                onRefund = { tournamentViewModel.refundParticipant(id, it.id) },
                onSendInvites = { phones, onResult -> tournamentViewModel.sendInvites(id, phones, onResult) },
                onOpenSms = { phones, body -> openSms(context, phones, body) },
            )
        } else {
            LoadingWithBack(onBack = { nav.popBackStack() })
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
