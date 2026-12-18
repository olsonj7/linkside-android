package com.linkside.app.ui.navigation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.linkside.app.ui.components.rememberAvatars
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.BackHandler
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkside.app.data.contacts.ContactsHelper
import com.linkside.app.data.location.LocationHelper
import com.linkside.app.data.model.Friend
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.User
import com.linkside.app.data.model.toScorecardGolfers
import com.linkside.app.data.prefs.ProfilePreferences
import com.linkside.app.auth.GoogleSignInHelper
import android.os.Build
import androidx.compose.runtime.DisposableEffect
import com.linkside.app.LinksideApplication
import com.linkside.app.push.PushNotificationHelper
import com.linkside.app.push.PushRoute
import com.linkside.app.push.PushRouter
import com.linkside.app.push.PushTokenManager
import com.linkside.app.push.TeeTimeReminders
import com.linkside.app.ui.auth.LinkEmailScreen
import com.linkside.app.ui.admin.AdminHomeScreen
import com.linkside.app.ui.admin.AdminSimulatorBookingDetailScreen
import com.linkside.app.ui.admin.AdminSimulatorBookingsScreen
import com.linkside.app.ui.expo.ExpoCardScreen
import com.linkside.app.ui.swing.SavedSwingDetailScreen
import com.linkside.app.ui.swing.SwingAnalysisScreen
import com.linkside.app.ui.golfers.ContactPickerSheet
import com.linkside.app.ui.golfers.EditGroupScreen
import com.linkside.app.ui.golfers.FriendGroupsScreen
import com.linkside.app.ui.golfers.GolfersScreen
import com.linkside.app.ui.golfers.ManualGolferDialog
import com.linkside.app.ui.ideas.CreateIdeaThreadScreen
import com.linkside.app.ui.ideas.IdeaThreadDetailScreen
import com.linkside.app.ui.ideas.IdeaThreadsScreen
import com.linkside.app.ui.notifications.NotificationsScreen
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.TierUpsellSheet
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.components.MentionCandidate
import com.linkside.app.ui.components.ProfileAvatarView
import com.linkside.app.ui.home.ComingSoonKind
import com.linkside.app.ui.home.ComingSoonScreen
import com.linkside.app.ui.home.HomeAction
import com.linkside.app.ui.home.HomeScreen
import com.linkside.app.ui.outings.EditOutingScreen
import com.linkside.app.ui.simulators.SimulatorBookingDetailScreen
import com.linkside.app.ui.simulators.SimulatorBookingScreen
import com.linkside.app.ui.simulators.SimulatorMyBookingsScreen
import com.linkside.app.ui.simulators.SimulatorRentalsScreen
import com.linkside.app.ui.outings.OutingDetailScreen
import com.linkside.app.ui.profile.EditProfileScreen
import com.linkside.app.ui.profile.ProfileScreen
import com.linkside.app.ui.profile.StatsScreen
import com.linkside.app.ui.teetimes.CreateTeeTimeScreen
import com.linkside.app.ui.teetimes.HoleByHoleEntryScreen
import com.linkside.app.ui.teetimes.EditTeeTimeScreen
import com.linkside.app.ui.teetimes.ManageInviteesScreen
import com.linkside.app.ui.teetimes.PlayerOfTheDayScreen
import com.linkside.app.ui.teetimes.RoundSummaryScreen
import com.linkside.app.ui.teetimes.ScorecardViewerScreen
import com.linkside.app.ui.teetimes.TeeTimeChatScreen
import com.linkside.app.ui.teetimes.TeeTimeDetailScreen
import com.linkside.app.ui.teetimes.WolfGameScreen
import com.linkside.app.viewmodel.WolfGameViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkside.app.ui.tournaments.TournamentJoinPrefill
import com.linkside.app.ui.tournaments.TournamentsScreen
import com.linkside.app.ui.trips.TripChatScreen
import com.linkside.app.ui.trips.TripsListScreen
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.AdminViewModel
import com.linkside.app.viewmodel.AuthViewModel
import com.linkside.app.viewmodel.SwingAnalysisViewModel
import java.time.Instant
import com.linkside.app.viewmodel.GolfersViewModel
import com.linkside.app.viewmodel.IdeaThreadViewModel
import com.linkside.app.viewmodel.NotificationsViewModel
import com.linkside.app.viewmodel.TeeTimeViewModel
import com.linkside.app.viewmodel.OutingViewModel
import com.linkside.app.viewmodel.SimulatorBookingViewModel
import com.linkside.app.viewmodel.SimulatorRentalViewModel
import com.linkside.app.viewmodel.TournamentViewModel
import com.linkside.app.viewmodel.TripViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabShell(
    authViewModel: AuthViewModel,
    profilePreferences: ProfilePreferences,
    golfersViewModel: GolfersViewModel,
    teeTimeViewModel: TeeTimeViewModel,
    tripViewModel: TripViewModel,
    ideaThreadViewModel: IdeaThreadViewModel,
    notificationsViewModel: NotificationsViewModel,
    tournamentViewModel: TournamentViewModel,
    outingViewModel: OutingViewModel,
    simulatorViewModel: SimulatorRentalViewModel,
    onDarkModeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = context.applicationContext as LinksideApplication
    val scope = rememberCoroutineScope()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val user = authState.user ?: return
    var selectedTab by rememberSaveable { mutableIntStateOf(MainTab.Home.tag) }
    val homeNav = rememberNavController()
    val simulatorsNav = rememberNavController()
    val tripsNav = rememberNavController()
    val tourneysNav = rememberNavController()
    val profileNav = rememberNavController()

    val golfersState by golfersViewModel.uiState.collectAsStateWithLifecycle()
    val teeTimeState by teeTimeViewModel.uiState.collectAsStateWithLifecycle()
    val tripState by tripViewModel.uiState.collectAsStateWithLifecycle()
    val ideaState by ideaThreadViewModel.uiState.collectAsStateWithLifecycle()
    val notificationsState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
    val tournamentState by tournamentViewModel.uiState.collectAsStateWithLifecycle()
    val outingState by outingViewModel.uiState.collectAsStateWithLifecycle()
    val simulatorState by simulatorViewModel.uiState.collectAsStateWithLifecycle()

    var showManualGolfer by remember { mutableStateOf(false) }
    var showContactPicker by remember { mutableStateOf(false) }
    var pickerSelection by remember { mutableStateOf(setOf<String>()) }
    var courseQuery by remember { mutableStateOf("") }
    var profileCourseQuery by remember { mutableStateOf("") }
    // Cached one-shot device coordinate used to bias course search toward nearby
    // courses (mirrors iOS). Null when unavailable or permission was declined.
    var searchLatLng by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var expoEventId by remember { mutableStateOf<String?>(null) }
    val swingViewModel: SwingAnalysisViewModel = viewModel(
        factory = SwingAnalysisViewModel.Factory(app, app.linksideRepository, user.id),
    )
    val adminViewModel: AdminViewModel = viewModel(
        factory = AdminViewModel.Factory(app.linksideRepository),
    )

    fun refreshSearchLocation() {
        if (!LocationHelper.hasPermission(context)) return
        scope.launch { searchLatLng = LocationHelper.currentLatLng(context) }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) refreshSearchLocation()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            scope.launch { PushTokenManager.syncWithServer(context, app.linksideRepository) }
        }
    }

    fun navigateFromPush(route: PushRoute) {
        when (route) {
            is PushRoute.RoundSummary -> {
                selectedTab = 0
                homeNav.navigate(Routes.roundSummary(route.teeTimeId)) { launchSingleTop = true }
            }
            is PushRoute.PlayerOfTheDay -> {
                selectedTab = 0
                // Match iOS: potd taps land on round recap share flow.
                homeNav.navigate(Routes.roundSummary(route.teeTimeId)) { launchSingleTop = true }
            }
            is PushRoute.TeeTime -> {
                selectedTab = 0
                homeNav.navigate(Routes.teeTimeDetail(route.id)) { launchSingleTop = true }
            }
            is PushRoute.Trip -> {
                selectedTab = MainTab.Home.tag
                homeNav.navigate(Routes.tripDetail(route.id)) { launchSingleTop = true }
            }
            is PushRoute.Tournament -> {
                selectedTab = MainTab.Tourneys.tag
                TournamentJoinPrefill.groupName = route.groupName
                tourneysNav.navigate(Routes.tournamentDetail(route.id)) { launchSingleTop = true }
            }
            is PushRoute.IdeaThread -> {
                selectedTab = MainTab.Home.tag
                homeNav.navigate(Routes.ideaThreadDetail(route.id)) { launchSingleTop = true }
            }
            is PushRoute.Outing -> {
                selectedTab = MainTab.Home.tag
                outingViewModel.refreshOuting(route.id)
                homeNav.navigate(Routes.outingDetail(route.id)) { launchSingleTop = true }
            }
            is PushRoute.Expo -> {
                selectedTab = MainTab.Home.tag
                expoEventId = route.eventId
            }
        }
        notificationsViewModel.loadNotifications()
    }

    DisposableEffect(user.id) {
        val listener: (PushRoute) -> Unit = { navigateFromPush(it) }
        PushRouter.addListener(listener)
        PushRouter.consumePending()?.let { route -> navigateFromPush(route) }
        onDispose { PushRouter.removeListener(listener) }
    }

    fun ensureSearchLocation() {
        if (LocationHelper.hasPermission(context)) {
            refreshSearchLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val now = Instant.now()
    // Only show upcoming declined events in the profile; past ones drop off.
    val declinedTeeTimes = teeTimeState.teeTimes
        .filter { it.isActiveDeclined(user) && it.parsedInstant()?.isAfter(now) == true }
        .sortedBy { it.parsedInstant() ?: Instant.MAX }
    val declinedTrips = tripViewModel.declinedTrips(user)
        .filter { it.parsedEnd()?.isAfter(now) == true }
    val withdrawnTournaments = tournamentViewModel.withdrawnTournaments()
    val previousTeeTimes = teeTimeViewModel.previousTeeTimes(user)

    LaunchedEffect(selectedTab) {
        when (MainTab.fromTag(selectedTab)) {
            MainTab.Home -> authViewModel.refreshUser()
            MainTab.Simulators -> simulatorViewModel.loadCatalog()
            MainTab.Trips -> tripViewModel.loadTrips()
            MainTab.Tourneys -> tournamentViewModel.loadTournaments()
            MainTab.Profile -> {
                teeTimeViewModel.loadTeeTimes()
                tripViewModel.loadTrips()
                tournamentViewModel.loadTournaments()
                outingViewModel.loadOutings()
            }
        }
    }

    // If a nested NavHost is popped past its start destination, content goes blank
    // (scaffold green shows through). Restore the tab root.
    val homeEntry by homeNav.currentBackStackEntryAsState()
    val simulatorsEntry by simulatorsNav.currentBackStackEntryAsState()
    val tripsEntry by tripsNav.currentBackStackEntryAsState()
    val tourneysEntry by tourneysNav.currentBackStackEntryAsState()
    val profileEntry by profileNav.currentBackStackEntryAsState()
    LaunchedEffect(selectedTab, homeEntry, simulatorsEntry, tripsEntry, tourneysEntry, profileEntry) {
        when (MainTab.fromTag(selectedTab)) {
            MainTab.Home -> if (homeEntry == null) {
                homeNav.navigate(Routes.HomeMain) { launchSingleTop = true }
            }
            MainTab.Simulators -> if (simulatorsEntry == null) {
                simulatorsNav.navigate(Routes.SimulatorsMain) { launchSingleTop = true }
            }
            MainTab.Trips -> if (tripsEntry == null) {
                tripsNav.navigate(Routes.TripsMain) { launchSingleTop = true }
            }
            MainTab.Tourneys -> if (tourneysEntry == null) {
                tourneysNav.navigate(Routes.Tournaments) { launchSingleTop = true }
            }
            MainTab.Profile -> if (profileEntry == null) {
                profileNav.navigate("profile_main") { launchSingleTop = true }
            }
        }
    }

    LaunchedEffect(user.id) {
        teeTimeViewModel.currentUser = user
        tripViewModel.currentUser = user
        authViewModel.refreshUser()
        golfersViewModel.syncFromServer()
        teeTimeViewModel.loadTeeTimes()
        tripViewModel.loadTrips()
        ideaThreadViewModel.loadThreads()
        notificationsViewModel.loadNotifications()
        tournamentViewModel.loadTournaments()
        outingViewModel.loadOutings()
        outingViewModel.currentUser = user
        if (profilePreferences.pushNotificationsEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !PushNotificationHelper.canPostNotifications(context)
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                PushTokenManager.syncWithServer(context, app.linksideRepository)
            }
        }
    }

    LaunchedEffect(teeTimeState.teeTimes, user.id) {
        teeTimeViewModel.loadScorecardsForCurrentRounds(user)
    }

    LaunchedEffect(teeTimeState.teeTimes, teeTimeState.hasLoadedTeeTimes, user.id) {
        if (teeTimeState.hasLoadedTeeTimes) {
            TeeTimeReminders.schedule(context, teeTimeState.teeTimes.filterNot { it.isDeclinedBy(user) })
        }
    }

    LaunchedEffect(ideaState.errorMessage, notificationsState.errorMessage, tournamentState.errorMessage) {
        ideaState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            ideaThreadViewModel.clearError()
        }
        notificationsState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            notificationsViewModel.clearError()
        }
        tournamentState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            tournamentViewModel.clearError()
        }
    }

    LaunchedEffect(outingState.errorMessage) {
        outingState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            outingViewModel.clearError()
        }
    }

    LaunchedEffect(golfersState.errorMessage, teeTimeState.errorMessage, tripState.errorMessage) {
        golfersState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            golfersViewModel.clearError()
        }
        teeTimeState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            teeTimeViewModel.clearError()
        }
        tripState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            tripViewModel.clearError()
        }
    }

    LaunchedEffect(courseQuery) {
        if (courseQuery.length < 2) {
            teeTimeViewModel.clearCourseSearch()
            return@LaunchedEffect
        }
        delay(350)
        teeTimeViewModel.searchCourses(courseQuery, searchLatLng?.first, searchLatLng?.second)
    }

    LaunchedEffect(profileCourseQuery) {
        if (profileCourseQuery.length < 2) {
            return@LaunchedEffect
        }
        delay(350)
        teeTimeViewModel.searchCourses(profileCourseQuery)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val contacts = ContactsHelper.loadContacts(context)
            golfersViewModel.loadDeviceContacts(contacts)
            pickerSelection = golfersState.golfers.map { it.phone }.toSet()
            showContactPicker = true
        }
    }

    fun openContactPicker() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val contacts = ContactsHelper.loadContacts(context)
            golfersViewModel.loadDeviceContacts(contacts)
            pickerSelection = golfersState.golfers.map { it.phone }.toSet()
            showContactPicker = true
        } else {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    if (showManualGolfer) {
        ManualGolferDialog(
            onDismiss = { showManualGolfer = false },
            onAdd = { golfersViewModel.addManualGolfer(it) },
        )
    }

    if (showContactPicker) {
        ContactPickerSheet(
            contacts = golfersState.deviceContacts.ifEmpty { golfersState.golfers },
            selectedPhones = pickerSelection,
            contactStatuses = golfersState.contactStatuses,
            onToggle = { phone ->
                pickerSelection = if (pickerSelection.contains(phone)) pickerSelection - phone else pickerSelection + phone
            },
            onDone = {
                val selected = golfersState.deviceContacts.filter { pickerSelection.contains(it.phone) }
                if (selected.isNotEmpty()) golfersViewModel.saveGolfers(selected)
                showContactPicker = false
            },
            onDismiss = { showContactPicker = false },
        )
    }

    val pendingExpoEventId = expoEventId
    if (pendingExpoEventId != null) {
        Dialog(
            onDismissRequest = { expoEventId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            ExpoCardScreen(
                eventId = pendingExpoEventId,
                onDismiss = { expoEventId = null },
            )
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        bottomBar = {
            NavigationBar(
                containerColor = LinksideColors.Primary,
                contentColor = LinksideColors.TextSecondary,
            ) {
                NavigationBarItem(
                    selected = selectedTab == MainTab.Home.tag,
                    onClick = { selectedTab = MainTab.Home.tag },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") },
                    colors = navItemColors(),
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.Simulators.tag,
                    onClick = { selectedTab = MainTab.Simulators.tag },
                    icon = { Icon(Icons.Default.SportsEsports, contentDescription = null) },
                    label = { Text("Simulators") },
                    colors = navItemColors(),
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.Trips.tag,
                    onClick = { selectedTab = MainTab.Trips.tag },
                    icon = { Icon(Icons.Default.Flight, contentDescription = null) },
                    label = { Text("Trips") },
                    colors = navItemColors(),
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.Tourneys.tag,
                    onClick = { selectedTab = MainTab.Tourneys.tag },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                    label = { Text("Tourneys") },
                    colors = navItemColors(),
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.Profile.tag,
                    onClick = { selectedTab = MainTab.Profile.tag },
                    icon = {
                        ProfileAvatarView(
                            name = user.displayName,
                            remoteUrl = user.avatarUrl,
                            size = 24.dp,
                        )
                    },
                    label = { Text("Profile") },
                    colors = navItemColors(),
                )
            }
        },
    ) { padding ->
        when (MainTab.fromTag(selectedTab)) {
            MainTab.Home -> NavHost(
                navController = homeNav,
                startDestination = Routes.HomeMain,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.HomeMain) {
                    // Consume system/gesture back at the tab root so Home can't be popped
                    // out of the NavHost (blank green content area).
                    BackHandler(enabled = selectedTab == MainTab.Home.tag) { }
                    HomeScreen(
                        user = user,
                        nextUpTeeTime = teeTimeViewModel.nextUpTeeTime(user),
                        currentRounds = teeTimeViewModel.currentRoundTeeTimes(user),
                        scorecardsByTeeTime = teeTimeState.teeTimeScorecards,
                        teeTimes = teeTimeState.teeTimes,
                        trips = tripViewModel.upcomingTrips(user),
                        groups = golfersState.groups,
                        ideaThreads = ideaState.threads.take(3),
                        openTournaments = tournamentState.tournaments.filter { it.isOpen && !it.isWithdrawn },
                        unreadNotifications = notificationsViewModel.unreadCount,
                        isLoading = teeTimeState.isLoading,
                        isTripsLoading = tripState.isLoading,
                        onRefresh = {
                            authViewModel.refreshUser()
                            teeTimeViewModel.loadTeeTimes()
                            tripViewModel.loadTrips()
                            golfersViewModel.syncFromServer()
                            ideaThreadViewModel.loadThreads()
                            notificationsViewModel.loadNotifications()
                            tournamentViewModel.loadTournaments()
                            outingViewModel.loadOutings()
                        },
                        onCreateTeeTime = { homeNav.navigate(Routes.CreateTeeTime) },
                        onTeeTimeClick = { id -> homeNav.navigate(Routes.teeTimeDetail(id)) },
                        onTripClick = { id -> homeNav.navigate(Routes.tripDetail(id)) },
                        onFriendGroups = { homeNav.navigate(Routes.FriendGroups) },
                        onEditGroup = { group -> homeNav.navigate(Routes.editGroup(group.id)) },
                        onIdeaThreads = { homeNav.navigate(Routes.IdeaThreads) },
                        onIdeaThreadClick = { id -> homeNav.navigate(Routes.ideaThreadDetail(id)) },
                        onTournaments = { selectedTab = MainTab.Tourneys.tag },
                        onTournamentClick = { id -> homeNav.navigate(Routes.tournamentDetail(id)) },
                        onNotifications = { homeNav.navigate(Routes.Notifications) },
                        golferCount = golfersState.golfers.size,
                        onAddGolfers = { homeNav.navigate(Routes.Golfers) },
                        onNotificationsEnabled = {
                            scope.launch { PushTokenManager.syncWithServer(context, app.linksideRepository) }
                        },
                        outings = outingViewModel.upcomingOutings(),
                        isOutingsLoading = outingState.isLoading,
                        onOutingClick = { id -> homeNav.navigate(Routes.outingDetail(id)) },
                        onHomeAction = { action ->
                            when (action) {
                                HomeAction.Simulators -> selectedTab = MainTab.Simulators.tag
                                HomeAction.BookTeeTime -> homeNav.navigate(Routes.OnlineBooking)
                                HomeAction.IdeaThread -> homeNav.navigate(Routes.IdeaThreads)
                                HomeAction.Tournaments -> selectedTab = MainTab.Tourneys.tag
                                HomeAction.GolfTrips -> selectedTab = MainTab.Trips.tag
                                HomeAction.CreateTeeTime -> homeNav.navigate(Routes.CreateTeeTime)
                                HomeAction.CreateGolfTrip -> homeNav.navigate(Routes.CreateGolfTrip)
                                HomeAction.CreateOuting -> homeNav.navigate(Routes.CreateOuting)
                                HomeAction.Golfers -> homeNav.navigate(Routes.Golfers)
                                HomeAction.FriendGroups -> homeNav.navigate(Routes.FriendGroups)
                                HomeAction.PreviousRounds -> selectedTab = MainTab.Profile.tag
                                HomeAction.SwingCheck -> homeNav.navigate(Routes.SwingCheck)
                                HomeAction.Handicap -> homeNav.navigate(Routes.Stats)
                            }
                        },
                    )
                }
                composable(Routes.CreateTeeTime) {
                    val latestAuth by authViewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        courseQuery = ""
                        teeTimeViewModel.clearCourseSearch()
                        golfersViewModel.syncFromServer()
                        // Ask for (or refresh) location so course search prefers nearby courses.
                        ensureSearchLocation()
                    }
                    CreateTeeTimeScreen(
                        savedGolfers = golfersState.golfers,
                        friendGroups = golfersState.groups,
                        contactStatuses = golfersState.contactStatuses,
                        favoriteCourses = latestAuth.user?.favoriteCourses.orEmpty(),
                        defaultGroupSize = profilePreferences.defaultGroupSize.coerceIn(2, 4),
                        courseResults = teeTimeState.courseSearchResults,
                        isSearching = teeTimeState.isSearchingCourses,
                        isLoading = teeTimeState.isLoading,
                        user = latestAuth.user,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onSearchCourses = { query -> courseQuery = query },
                        onClearCourseSearch = { teeTimeViewModel.clearCourseSearch() },
                        onToggleFavoriteCourse = authViewModel::toggleFavoriteCourse,
                        onCreate = { courseName, courseId, date, golfersNeeded, invites, timeMode, timeWindows, playFormat, greenFee, holesCount, roundName, sendInvites, autopilotEnabled, autopilotIntervalHours, autopilotGroupIds ->
                            teeTimeViewModel.createTeeTime(
                                courseName,
                                courseId,
                                date,
                                golfersNeeded,
                                invites,
                                timeMode,
                                timeWindows,
                                playFormat,
                                greenFee,
                                holesCount,
                                roundName,
                                sendInvites,
                                autopilotEnabled,
                                autopilotIntervalHours,
                                autopilotGroupIds,
                            ) { _, manuals ->
                                if (manuals.isNotEmpty()) {
                                    openManualInviteSms(context, manuals)
                                }
                                homeNav.safePopBack(Routes.HomeMain)
                            }
                        },
                    )
                }
                composable(Routes.CreateOuting) {
                    val latestAuth by authViewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        courseQuery = ""
                        teeTimeViewModel.clearCourseSearch()
                        golfersViewModel.syncFromServer()
                        ensureSearchLocation()
                    }
                    CreateTeeTimeScreen(
                        savedGolfers = golfersState.golfers,
                        friendGroups = golfersState.groups,
                        contactStatuses = golfersState.contactStatuses,
                        favoriteCourses = latestAuth.user?.favoriteCourses.orEmpty(),
                        defaultGroupSize = profilePreferences.defaultGroupSize.coerceIn(1, 20),
                        courseResults = teeTimeState.courseSearchResults,
                        isSearching = teeTimeState.isSearchingCourses,
                        isLoading = outingState.isLoading,
                        isOuting = true,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onSearchCourses = { query -> courseQuery = query },
                        onClearCourseSearch = { teeTimeViewModel.clearCourseSearch() },
                        onToggleFavoriteCourse = authViewModel::toggleFavoriteCourse,
                        onCreate = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onCreateOuting = { courseName, courseId, date, name, slotTimes, invites ->
                            outingViewModel.createOuting(
                                courseName, courseId, date, name, slotTimes, invites,
                            ) { result ->
                                if (result.manualInvites.isNotEmpty()) {
                                    openManualInviteSms(context, result.manualInvites)
                                }
                                homeNav.safePopBack(Routes.HomeMain)
                                homeNav.navigate(Routes.outingDetail(result.outing.id))
                            }
                        },
                    )
                }
                composable(
                    route = Routes.OutingDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    LaunchedEffect(id) { outingViewModel.refreshOuting(id) }
                    val outing = outingViewModel.outing(id)
                    if (outing != null) {
                        OutingDetailScreen(
                            outing = outing,
                            user = user,
                            savedGolfers = golfersState.golfers,
                            weatherTeeTime = outingState.weatherTeeTime,
                            isLoading = outingState.isLoading,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onRefresh = { outingViewModel.refreshOuting(id) },
                            onEdit = { homeNav.navigate(Routes.editOuting(id)) },
                            onCancel = {
                                outingViewModel.cancel(id) { homeNav.safePopBack(Routes.HomeMain) }
                            },
                            onSlotClick = { slotId -> homeNav.navigate(Routes.teeTimeDetail(slotId)) },
                            onReassign = { golfer, slotId -> outingViewModel.reassign(id, golfer, slotId) },
                            onSetStatus = { golfer, status -> outingViewModel.setStatus(id, golfer, status) },
                            onRemove = { golfer -> outingViewModel.removeGolfer(id, golfer) },
                            onAddGolfers = { friends -> outingViewModel.addGolfers(id, friends) },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.EditOuting,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val outing = outingViewModel.outing(id)
                    if (outing != null) {
                        EditOutingScreen(
                            outing = outing,
                            isLoading = outingState.isLoading,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onSave = { name, date, slots ->
                                outingViewModel.updateOuting(id, name, date, slots) {
                                    homeNav.safePopBack(Routes.HomeMain)
                                }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(Routes.Golfers) {
                    GolfersScreen(
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        golfers = golfersState.golfers,
                        contactStatuses = golfersState.contactStatuses,
                        isLoading = golfersState.isLoading,
                        isPreparingInvite = golfersState.isPreparingInvite,
                        inviteError = golfersState.inviteError,
                        onClearInviteError = golfersViewModel::clearInviteError,
                        onRefresh = { golfersViewModel.syncFromServer() },
                        onOpenGroups = { homeNav.navigate(Routes.FriendGroups) },
                        onAddFromContacts = { openContactPicker() },
                        onAddManual = { showManualGolfer = true },
                        onRemove = { golfersViewModel.removeGolfer(it) },
                        onInviteToApp = { friend ->
                            golfersViewModel.prepareAppInvite(
                                friend = friend,
                                hostName = user.displayName,
                            ) { phone, message ->
                                val smsUri = Uri.parse("smsto:${Uri.encode(phone)}")
                                val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                                    putExtra("sms_body", message)
                                }
                                runCatching { context.startActivity(intent) }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "Could not open Messages. Please text ${friend.fullName} manually.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        },
                    )
                }
                composable(Routes.OnlineBooking) {
                    ComingSoonScreen(ComingSoonKind.OnlineBooking, onBack = { homeNav.safePopBack(Routes.HomeMain) })
                }
                composable(Routes.ComingSoonTrip) {
                    ComingSoonScreen(ComingSoonKind.CreateTrip, onBack = { homeNav.safePopBack(Routes.HomeMain) })
                }
                composable(Routes.CreateGolfTrip) {
                    WiredCreateGolfTrip(
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onCreated = { tripId, manuals ->
                            if (manuals.isNotEmpty()) openManualInviteSms(context, manuals)
                            homeNav.safePopBack(Routes.HomeMain)
                            homeNav.navigate(Routes.tripDetail(tripId))
                        },
                    )
                }
                composable(
                    route = Routes.EditGolfTrip,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredEditGolfTrip(
                        tripId = id,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onSaved = { homeNav.safePopBack(Routes.HomeMain) },
                    )
                }
                composable(
                    route = Routes.ManageTripInvitees,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredManageTripInvitees(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onManualInvites = { openManualInviteSms(context, it) },
                    )
                }
                composable(Routes.ComingSoonSwing) {
                    ComingSoonScreen(ComingSoonKind.SwingCheck, onBack = { homeNav.safePopBack(Routes.HomeMain) })
                }
                composable(Routes.SwingCheck) {
                    SwingAnalysisScreen(
                        user = user,
                        viewModel = swingViewModel,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onOpenSaved = { saved -> homeNav.navigate(Routes.savedSwing(saved.id)) },
                    )
                }
                composable(
                    route = Routes.SavedSwing,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val swingState by swingViewModel.uiState.collectAsStateWithLifecycle()
                    val saved = swingState.savedAnalyses.firstOrNull { it.id == id }
                    if (saved != null) {
                        SavedSwingDetailScreen(
                            saved = saved,
                            onBack = { homeNav.safePopBack(Routes.SwingCheck) },
                            onDelete = {
                                swingViewModel.deleteSaved(id)
                                homeNav.safePopBack(Routes.SwingCheck)
                            },
                        )
                    } else {
                        LaunchedEffect(id) { homeNav.safePopBack(Routes.SwingCheck) }
                    }
                }
                composable(Routes.Stats) {
                    StatsScreen(
                        stats = teeTimeState.golfStats,
                        isLoading = teeTimeState.isLoadingStats,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onLoad = { teeTimeViewModel.loadStats() },
                    )
                }
                composable(
                    route = Routes.TeeTimeDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        TeeTimeDetailScreen(
                            teeTime = teeTime,
                            user = user,
                            photos = teeTimeState.teeTimePhotos[id].orEmpty(),
                            myScore = teeTimeState.roundScores[id],
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            courseWebsiteUrl = teeTime.courseId?.let { teeTimeState.courseWebsites[it] },
                            inviteeAvatars = rememberAvatars(app.linksideRepository, teeTime.invites.map { it.userId }),
                            canEditTeamName = teeTime.creatorId == user.id ||
                                teeTime.myInvite(user) != null ||
                                tripState.trips.firstOrNull { it.id == teeTime.tripId }?.isHost(user) == true,
                            onSaveTeamName = { name -> teeTimeViewModel.updateTeamName(id, name) },
                            isLoading = teeTimeState.isLoading,
                            isUploadingPhoto = teeTimeState.isUploadingPhoto,
                            isSavingScore = teeTimeState.isSavingScore,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onRsvp = { status, note, notifyOnYes ->
                                teeTimeViewModel.updateRsvp(
                                    teeTimeId = id,
                                    phone = user.phone,
                                    status = status,
                                    userId = user.id,
                                    note = note,
                                    notifyOnYes = notifyOnYes,
                                )
                            },
                            onOpenChat = { homeNav.navigate(Routes.teeTimeChat(id)) },
                            onUploadPhoto = { bytes, mime -> teeTimeViewModel.uploadPhoto(id, bytes, mime) },
                            onDeletePhoto = { photo -> teeTimeViewModel.deletePhoto(id, photo.id) },
                            chatMessages = teeTimeState.teeTimeMessages[id].orEmpty(),
                            onLoadMessages = { teeTimeViewModel.loadMessages(id) },
                            onSaveScore = { score -> teeTimeViewModel.saveRoundScore(id, score) },
                            onEdit = { homeNav.navigate(Routes.editTeeTime(id)) },
                            onManageInvitees = { homeNav.navigate(Routes.manageInvitees(id)) },
                            onSendPendingInvites = {
                                teeTimeViewModel.sendPendingInvites(id) { manuals ->
                                    if (manuals.isNotEmpty()) {
                                        openManualInviteSms(context, manuals)
                                    }
                                }
                            },
                            onViewScorecards = { homeNav.navigate(Routes.scorecards(id)) },
                            onEnterScores = { homeNav.navigate(Routes.enterScores(id)) },
                            onWolf = { homeNav.navigate(Routes.wolfGame(id)) },
                            handicaps = teeTimeState.teeTimeHandicaps[id].orEmpty(),
                            onShareRound = { homeNav.navigate(Routes.roundSummary(id)) },
                            onCancelTeeTime = {
                                teeTimeViewModel.deleteTeeTime(id) {
                                    homeNav.safePopBack(Routes.HomeMain)
                                }
                            },
                            isDisablingAutopilot = teeTimeState.isDisablingAutopilot,
                            onDisableAutopilot = { teeTimeViewModel.disableAutopilot(id) },
                            onBumpInvite = { invite ->
                                bumpInvitee(context, teeTimeViewModel, teeTime, invite, user.displayName)
                            },
                            onToggleInviteAccess = { invite ->
                                invite.userId?.let { teeTimeViewModel.toggleInviteAccess(id, it) }
                            },
                            onSendLinksideInvite = { invite ->
                                invite.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                                    teeTimeViewModel.prepareLinksideInvite(phone, invite.name, user.displayName) { manual ->
                                        openManualInviteSms(context, listOf(manual))
                                    }
                                }
                            },
                            onRemoveInvite = { invite ->
                                teeTimeViewModel.removeInvite(id, invite.userId, invite.phone)
                            },
                            onManageResponse = { invite, status ->
                                teeTimeViewModel.updateRsvp(
                                    teeTimeId = id,
                                    phone = invite.phone,
                                    status = status,
                                    userId = invite.userId,
                                )
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.EditTeeTime,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        teeTimeViewModel.clearError()
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                    }
                    if (teeTime != null) {
                        EditTeeTimeScreen(
                            teeTime = teeTime,
                            isLoading = teeTimeState.isLoading,
                            errorMessage = teeTimeState.errorMessage,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onSave = { date, golfersNeeded, timeMode, timeWindows, playFormat, greenFee, holesCount, roundName ->
                                teeTimeViewModel.updateTeeTime(
                                    id = id,
                                    date = date,
                                    golfersNeeded = golfersNeeded,
                                    timeMode = timeMode,
                                    timeWindows = timeWindows,
                                    playFormat = playFormat,
                                    greenFee = greenFee,
                                    holesCount = holesCount,
                                    roundName = roundName,
                                ) {
                                    homeNav.safePopBack(Routes.HomeMain)
                                }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.TeeTimeChat,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                    }
                    val current = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    if (current != null) {
                        TeeTimeChatScreen(
                            courseName = current.courseName,
                            teeTimeId = id,
                            user = user,
                            messages = teeTimeState.teeTimeMessages[id].orEmpty(),
                            isSending = teeTimeState.isSendingMessage,
                            mentionCandidates = mentionCandidatesFrom(current.invites, user.id),
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onLoad = { teeTimeViewModel.loadMessages(id) },
                            onStartPolling = { teeTimeViewModel.startChatPolling(id) },
                            onStopPolling = { teeTimeViewModel.stopChatPolling() },
                            onSend = { text, mentions -> teeTimeViewModel.sendMessage(id, text, mentions) },
                            onToggleReaction = { messageId, emoji ->
                                teeTimeViewModel.toggleReaction(id, messageId, emoji)
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.TripDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    WiredTripDetail(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onOpenChat = { homeNav.navigate(Routes.tripChat(id)) },
                        onTeeTimeClick = { teeTimeId -> homeNav.navigate(Routes.teeTimeDetail(teeTimeId)) },
                        onEdit = { homeNav.navigate(Routes.editGolfTrip(it)) },
                        onManageInvitees = { homeNav.navigate(Routes.manageTripInvitees(it)) },
                        onDeleted = { homeNav.safePopBack(Routes.HomeMain) },
                        onManualInvites = { openManualInviteSms(context, it) },
                        onOpenUrl = { url ->
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        },
                    )
                }
                composable(
                    route = Routes.TripChat,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val trip = tripViewModel.trip(id)
                    LaunchedEffect(id) {
                        if (trip == null) tripViewModel.refreshTrip(id)
                    }
                    val currentTrip = tripViewModel.trip(id)
                    if (currentTrip != null) {
                        TripChatScreen(
                            tripName = currentTrip.name,
                            tripId = id,
                            user = user,
                            messages = tripState.tripMessages[id].orEmpty(),
                            isSending = tripState.isSendingMessage,
                            isCreatingPoll = tripState.isCreatingPoll,
                            tripCreatorId = currentTrip.creatorId,
                            mentionCandidates = mentionCandidatesFrom(currentTrip.invites, user.id),
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onLoad = { tripViewModel.loadMessages(id) },
                            onStartPolling = { tripViewModel.startChatPolling(id) },
                            onStopPolling = { tripViewModel.stopChatPolling() },
                            onSend = { text, mentions -> tripViewModel.sendMessage(id, text, mentions) },
                            onToggleReaction = { messageId, emoji ->
                                tripViewModel.toggleReaction(id, messageId, emoji)
                            },
                            onCreatePoll = { q, opts, multi -> tripViewModel.createPoll(id, q, opts, multi) },
                            onVotePoll = { pollId, ids -> tripViewModel.votePoll(id, pollId, ids) },
                            onClosePoll = { pollId -> tripViewModel.closePoll(id, pollId) },
                            onDeletePoll = { pollId -> tripViewModel.deletePoll(id, pollId) },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(Routes.Notifications) {
                    val notificationsUi by notificationsViewModel.uiState.collectAsStateWithLifecycle()
                    NotificationsScreen(
                        notifications = notificationsUi.notifications,
                        isLoading = notificationsUi.isLoading,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onMarkAllRead = { notificationsViewModel.markAllRead() },
                        onNotificationClick = { notification ->
                            notificationsViewModel.markAllRead()
                            val refId = notification.refId
                            when {
                                // Post-round: Player of the Day copy → trophy share card;
                                // otherwise the round summary share screen (IG/FB).
                                refId != null && notification.isRoundRecap() -> {
                                    val potd = notification.title.contains("Player of the Day", ignoreCase = true)
                                    homeNav.navigate(
                                        if (potd) Routes.playerOfTheDay(refId)
                                        else Routes.roundSummary(refId),
                                    )
                                }
                                // Message / poll notifications jump straight into the chat.
                                refId != null && notification.type == "tee_time_message" ->
                                    homeNav.navigate(Routes.teeTimeChat(refId))
                                refId != null && (notification.type == "trip_message" || notification.type == "trip_poll") ->
                                    homeNav.navigate(Routes.tripChat(refId))
                                refId != null && notification.isIdeaThreadRelated() ->
                                    homeNav.navigate(Routes.ideaThreadDetail(refId))
                                notification.isTeeTimeRelated() && refId != null ->
                                    homeNav.navigate(Routes.teeTimeDetail(refId))
                                notification.isTripRelated() && refId != null ->
                                    homeNav.navigate(Routes.tripDetail(refId))
                                notification.isTournamentRelated() && refId != null ->
                                    homeNav.navigate(Routes.tournamentDetail(refId))
                            }
                        },
                        onDelete = { notificationsViewModel.deleteNotification(it) },
                    )
                }
                composable(Routes.IdeaThreads) {
                    IdeaThreadsScreen(
                        threads = ideaState.threads,
                        currentUserId = user.id,
                        isLoading = ideaState.isLoading,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onThreadClick = { id -> homeNav.navigate(Routes.ideaThreadDetail(id)) },
                        onCreateClick = { homeNav.navigate(Routes.CreateIdeaThread) },
                        onDeleteThread = { thread -> ideaThreadViewModel.deleteThread(thread.id) },
                        onLeaveThread = { thread -> ideaThreadViewModel.leaveThread(thread.id) },
                    )
                }
                composable(Routes.CreateIdeaThread) {
                    LaunchedEffect(Unit) { golfersViewModel.syncFromServer() }
                    CreateIdeaThreadScreen(
                        golfers = golfersState.golfers,
                        isCreating = ideaState.isCreating,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onCreate = { name, phones ->
                            ideaThreadViewModel.createThread(name, phones) {
                                homeNav.safePopBack(Routes.HomeMain)
                                homeNav.navigate(Routes.ideaThreadDetail(it.id))
                            }
                        },
                    )
                }
                composable(
                    route = Routes.IdeaThreadDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val thread = ideaState.threads.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (thread == null) ideaThreadViewModel.loadThreads()
                    }
                    val current = ideaState.threads.firstOrNull { it.id == id }
                    if (current != null) {
                        IdeaThreadDetailScreen(
                            thread = current,
                            user = user,
                            messages = ideaState.threadMessages[id].orEmpty(),
                            isSending = ideaState.isSendingMessage,
                            isCreatingPoll = ideaState.isCreatingPoll,
                            isConverting = ideaState.isConverting,
                            isLeaving = ideaState.isLeaving,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onConvert = { course, millis, onDone ->
                                ideaThreadViewModel.convertThread(
                                    threadId = id,
                                    courseName = course,
                                    dateMillis = millis,
                                    golfersNeeded = current.invitees.size + 1,
                                ) { teeTimeId ->
                                    onDone()
                                    teeTimeViewModel.loadTeeTimes()
                                    homeNav.navigate(Routes.teeTimeDetail(teeTimeId))
                                }
                            },
                            onLeave = {
                                ideaThreadViewModel.leaveThread(id) {
                                    homeNav.safePopBack(Routes.HomeMain)
                                }
                            },
                            onOpenTeeTime = { teeTimeId -> homeNav.navigate(Routes.teeTimeDetail(teeTimeId)) },
                            onLoad = { ideaThreadViewModel.loadMessages(id) },
                            onStartPolling = { ideaThreadViewModel.startChatPolling(id) },
                            onStopPolling = { ideaThreadViewModel.stopChatPolling() },
                            onSend = { text -> ideaThreadViewModel.sendMessage(id, text) },
                            onCreatePoll = { q, opts, multi -> ideaThreadViewModel.createPoll(id, q, opts, multi) },
                            onVotePoll = { pollId, ids -> ideaThreadViewModel.votePoll(id, pollId, ids) },
                            onClosePoll = { pollId -> ideaThreadViewModel.closePoll(id, pollId) },
                            onDeletePoll = { pollId -> ideaThreadViewModel.deletePoll(id, pollId) },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                friendGroupRoutes(
                    nav = homeNav,
                    rootRoute = Routes.HomeMain,
                    user = user,
                    golfersViewModel = golfersViewModel,
                    context = context,
                )
                composable(
                    route = Routes.ManageInvitees,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        golfersViewModel.syncFromServer()
                    }
                    if (teeTime != null) {
                        val tripId = teeTime.tripId
                        val trip = tripId?.let { tripViewModel.trip(it) }
                        LaunchedEffect(tripId) {
                            if (!tripId.isNullOrBlank() && trip == null) {
                                tripViewModel.refreshTrip(tripId)
                            }
                        }
                        val tripRoster = trip?.invites?.mapNotNull { invite ->
                            val phone = invite.phone?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            val parts = invite.name.trim().split(Regex("\\s+"), limit = 2)
                            Friend(
                                phone = phone,
                                firstName = parts.getOrElse(0) { invite.name },
                                lastName = parts.getOrElse(1) { "" },
                            )
                        }
                        ManageInviteesScreen(
                            teeTime = teeTime,
                            groups = golfersState.groups,
                            savedGolfers = golfersState.golfers,
                            tripRoster = tripRoster,
                            isLoading = teeTimeState.isLoading,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onRemove = { invite ->
                                teeTimeViewModel.removeInvite(id, invite.userId, invite.phone)
                            },
                            onAdd = { friends ->
                                val notify = !teeTime.hasPendingInvites
                                teeTimeViewModel.addInvites(id, friends, notify = notify) { manuals ->
                                    if (manuals.isNotEmpty()) {
                                        openManualInviteSms(context, manuals)
                                    }
                                }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.Scorecards,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    ScorecardViewerScreen(
                        courseName = teeTime?.courseName ?: "Scorecards",
                        scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onShareRound = { homeNav.navigate(Routes.roundSummary(id)) },
                        onPlayerOfTheDay = { homeNav.navigate(Routes.playerOfTheDay(id)) },
                        onEnterScores = { homeNav.navigate(Routes.enterScores(id)) },
                        onScanImage = { bytes, mime -> teeTimeViewModel.scanScorecard(id, bytes, mime) },
                        onDeleteScorecard = { card -> teeTimeViewModel.deleteScorecard(id, card.id) },
                        onSaveScanDrafts = { drafts -> teeTimeViewModel.saveScanDrafts(id, drafts) },
                        onDismissScanDrafts = { teeTimeViewModel.clearScanDrafts() },
                        scanDrafts = teeTimeState.scanDrafts,
                        golfers = teeTime?.invites.orEmpty().toScorecardGolfers(),
                        currentUserId = user.id,
                        user = user,
                        isScanning = teeTimeState.isScanningScorecard,
                        isSaving = teeTimeState.isSavingScorecard,
                    )
                }
                composable(
                    route = Routes.EnterScores,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        HoleByHoleEntryScreen(
                            teeTime = teeTime,
                            user = user,
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            repository = app.linksideRepository,
                            isSaving = teeTimeState.isSavingScorecard,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onSave = { name, holes, front9, back9, total, rating, slope, golferKey ->
                                teeTimeViewModel.saveManualScorecard(
                                    teeTimeId = id,
                                    playerName = name,
                                    holes = holes,
                                    front9 = front9,
                                    back9 = back9,
                                    total = total,
                                    courseRating = rating,
                                    courseSlope = slope,
                                    golferKey = golferKey,
                                ) { homeNav.safePopBack(Routes.HomeMain) }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.WolfGame,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                    }
                    val wolfVm: WolfGameViewModel = viewModel(
                        key = "wolf-$id",
                        factory = WolfGameViewModel.Factory(app.linksideRepository, id),
                    )
                    WolfGameScreen(
                        viewModel = wolfVm,
                        holesCount = teeTime?.holesCount ?: 18,
                        onBack = { homeNav.popBackStack() },
                    )
                }
                composable(
                    route = Routes.RoundSummary,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        teeTimeViewModel.refreshTeeTime(id)
                    }
                    if (teeTime != null) {
                        RoundSummaryScreen(
                            teeTime = teeTime,
                            summary = teeTimeState.roundSummaries[id],
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            isLoading = teeTimeState.isLoadingRoundSummary,
                            errorMessage = teeTimeState.errorMessage,
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                            onLoad = { teeTimeViewModel.loadRoundSummary(id) },
                            onOpenPlayerOfTheDay = { homeNav.navigate(Routes.playerOfTheDay(id)) },
                            onGenerateRecap = { teeTimeViewModel.generateRecap(id) },
                            isGeneratingRecap = teeTimeState.isGeneratingRecap,
                            user = user,
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(
                    route = Routes.PlayerOfTheDay,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        PlayerOfTheDayScreen(
                            teeTime = teeTime,
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        )
                    } else {
                        LoadingWithBack(onBack = { homeNav.safePopBack(Routes.HomeMain) })
                    }
                }
                composable(Routes.Tournaments) {
                    LaunchedEffect(Unit) { tournamentViewModel.loadTournaments() }
                    TournamentsScreen(
                        upcoming = tournamentViewModel.upcomingTournaments(),
                        recent = tournamentViewModel.recentTournaments(),
                        isLoading = tournamentState.isLoading,
                        onBack = { homeNav.safePopBack(Routes.HomeMain) },
                        onTournamentClick = { tid -> homeNav.navigate(Routes.tournamentDetail(tid)) },
                    )
                }
                tournamentPlayerRoutes(
                    nav = homeNav,
                    fallbackRoute = Routes.HomeMain,
                    user = user,
                    tournamentViewModel = tournamentViewModel,
                    golfersState = golfersState,
                    context = context,
                )
            }

            MainTab.Simulators -> NavHost(
                navController = simulatorsNav,
                startDestination = Routes.SimulatorsMain,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.SimulatorsMain) {
                    BackHandler(enabled = selectedTab == MainTab.Simulators.tag) { }
                    SimulatorRentalsScreen(
                        state = simulatorState,
                        onLoad = { simulatorViewModel.loadCatalog() },
                        onBook = { slug ->
                            simulatorsNav.navigate(Routes.simulatorBooking(slug)) { launchSingleTop = true }
                        },
                        onMyBookings = {
                            simulatorsNav.navigate(Routes.SimulatorMyBookings) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    Routes.SimulatorBooking,
                    arguments = listOf(navArgument("packageSlug") { type = NavType.StringType }),
                ) { entry ->
                    val slug = entry.arguments?.getString("packageSlug")?.decodeRoute().orEmpty()
                    val bookingViewModel: SimulatorBookingViewModel = viewModel(
                        factory = SimulatorBookingViewModel.Factory(app.linksideRepository),
                    )
                    val bookingState by bookingViewModel.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(slug) {
                        bookingViewModel.setup(slug, user, simulatorState.catalog)
                    }
                    LaunchedEffect(bookingState.goToConfirmation, bookingState.bookedId) {
                        val id = bookingState.bookedId
                        if (bookingState.goToConfirmation && !id.isNullOrBlank()) {
                            bookingViewModel.consumeConfirmation()
                            simulatorViewModel.loadMyBookings()
                            simulatorsNav.navigate(Routes.simulatorBookingConfirm(id)) {
                                popUpTo(Routes.SimulatorsMain)
                                launchSingleTop = true
                            }
                        }
                    }
                    SimulatorBookingScreen(
                        state = bookingState,
                        onBack = { simulatorsNav.safePopBack(Routes.SimulatorsMain) },
                        onPackageChange = bookingViewModel::setPackageSlug,
                        onDateChange = bookingViewModel::setEventDate,
                        onSlotChange = bookingViewModel::setSlot,
                        onExtraHours = bookingViewModel::setExtraHours,
                        onFullDayStart = bookingViewModel::setFullDayStart,
                        onToggleAddon = bookingViewModel::toggleAddon,
                        onAddonQty = bookingViewModel::setAddonQuantity,
                        onField = bookingViewModel::updateField,
                        onHomeChanged = bookingViewModel::onHomeChanged,
                        onEventLocationChanged = bookingViewModel::onEventLocationChanged,
                        onSameAsHome = bookingViewModel::setSameAsHome,
                        onToggleExperience = bookingViewModel::toggleExperience,
                        onApplyDiscount = bookingViewModel::applyDiscount,
                        onReserve = bookingViewModel::reserve,
                        onPaymentCompleted = {
                            simulatorViewModel.loadMyBookings()
                            bookingViewModel.onPaymentCompleted()
                        },
                        onPaymentCanceled = bookingViewModel::onPaymentCanceled,
                        onPaymentFailed = bookingViewModel::onPaymentFailed,
                    )
                }
                composable(Routes.SimulatorMyBookings) {
                    SimulatorMyBookingsScreen(
                        state = simulatorState,
                        onLoad = { simulatorViewModel.loadMyBookings() },
                        onBack = { simulatorsNav.safePopBack(Routes.SimulatorsMain) },
                        onOpen = { id ->
                            simulatorsNav.navigate(Routes.simulatorBookingDetail(id)) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    Routes.SimulatorBookingDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id")?.decodeRoute().orEmpty()
                    SimulatorBookingDetailScreen(
                        bookingId = id,
                        repository = app.linksideRepository,
                        isConfirmation = false,
                        onBack = { simulatorsNav.safePopBack(Routes.SimulatorMyBookings) },
                        onFinish = { simulatorsNav.safePopBack(Routes.SimulatorsMain) },
                        onViewMyBookings = {
                            simulatorsNav.navigate(Routes.SimulatorMyBookings) { launchSingleTop = true }
                        },
                    )
                }
                composable(
                    Routes.SimulatorBookingConfirm,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id")?.decodeRoute().orEmpty()
                    SimulatorBookingDetailScreen(
                        bookingId = id,
                        repository = app.linksideRepository,
                        isConfirmation = true,
                        onBack = { simulatorsNav.safePopBack(Routes.SimulatorsMain) },
                        onFinish = {
                            simulatorsNav.popBackStack(Routes.SimulatorsMain, inclusive = false)
                            selectedTab = MainTab.Home.tag
                        },
                        onViewMyBookings = {
                            simulatorsNav.navigate(Routes.SimulatorMyBookings) {
                                popUpTo(Routes.SimulatorsMain)
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }

            MainTab.Trips -> NavHost(
                navController = tripsNav,
                startDestination = Routes.TripsMain,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.TripsMain) {
                    BackHandler(enabled = selectedTab == MainTab.Trips.tag) { }
                    TripsListScreen(
                        trips = tripState.trips,
                        user = user,
                        isLoading = tripState.isLoading,
                        onRefresh = { tripViewModel.loadTrips() },
                        onTripClick = { id -> tripsNav.navigate(Routes.tripDetail(id)) },
                        onCreateTrip = { tripsNav.navigate(Routes.CreateGolfTrip) },
                    )
                }
                composable(Routes.CreateGolfTrip) {
                    WiredCreateGolfTrip(
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        onBack = { tripsNav.safePopBack(Routes.TripsMain) },
                        onCreated = { tripId, manuals ->
                            if (manuals.isNotEmpty()) openManualInviteSms(context, manuals)
                            tripsNav.safePopBack(Routes.TripsMain)
                            tripsNav.navigate(Routes.tripDetail(tripId))
                        },
                    )
                }
                composable(
                    route = Routes.TripDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredTripDetail(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { tripsNav.safePopBack(Routes.TripsMain) },
                        onOpenChat = { tripsNav.navigate(Routes.tripChat(id)) },
                        onTeeTimeClick = { teeTimeId ->
                            selectedTab = MainTab.Home.tag
                            homeNav.navigate(Routes.teeTimeDetail(teeTimeId)) { launchSingleTop = true }
                        },
                        onEdit = { tripsNav.navigate(Routes.editGolfTrip(it)) },
                        onManageInvitees = { tripsNav.navigate(Routes.manageTripInvitees(it)) },
                        onDeleted = { tripsNav.safePopBack(Routes.TripsMain) },
                        onManualInvites = { openManualInviteSms(context, it) },
                        onOpenUrl = { url ->
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        },
                    )
                }
                composable(
                    route = Routes.TripChat,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val currentTrip = tripViewModel.trip(id)
                    if (currentTrip != null) {
                        TripChatScreen(
                            tripName = currentTrip.name,
                            tripId = id,
                            user = user,
                            messages = tripState.tripMessages[id].orEmpty(),
                            isSending = tripState.isSendingMessage,
                            isCreatingPoll = tripState.isCreatingPoll,
                            tripCreatorId = currentTrip.creatorId,
                            mentionCandidates = mentionCandidatesFrom(currentTrip.invites, user.id),
                            onBack = { tripsNav.safePopBack(Routes.TripsMain) },
                            onLoad = { tripViewModel.loadMessages(id) },
                            onStartPolling = { tripViewModel.startChatPolling(id) },
                            onStopPolling = { tripViewModel.stopChatPolling() },
                            onSend = { text, mentions -> tripViewModel.sendMessage(id, text, mentions) },
                            onToggleReaction = { messageId, emoji ->
                                tripViewModel.toggleReaction(id, messageId, emoji)
                            },
                            onCreatePoll = { q, opts, multi -> tripViewModel.createPoll(id, q, opts, multi) },
                            onVotePoll = { pollId, ids -> tripViewModel.votePoll(id, pollId, ids) },
                            onClosePoll = { pollId -> tripViewModel.closePoll(id, pollId) },
                            onDeletePoll = { pollId -> tripViewModel.deletePoll(id, pollId) },
                        )
                    } else {
                        LoadingWithBack(onBack = { tripsNav.safePopBack(Routes.TripsMain) })
                    }
                }
                composable(
                    route = Routes.EditGolfTrip,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredEditGolfTrip(
                        tripId = id,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        onBack = { tripsNav.safePopBack(Routes.TripsMain) },
                        onSaved = { tripsNav.safePopBack(Routes.TripsMain) },
                    )
                }
                composable(
                    route = Routes.ManageTripInvitees,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredManageTripInvitees(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { tripsNav.safePopBack(Routes.TripsMain) },
                        onManualInvites = { openManualInviteSms(context, it) },
                    )
                }
            }

            MainTab.Tourneys -> NavHost(
                navController = tourneysNav,
                startDestination = Routes.Tournaments,
                modifier = Modifier.padding(padding),
            ) {
                composable(Routes.Tournaments) {
                    BackHandler(enabled = selectedTab == MainTab.Tourneys.tag) { }
                    LaunchedEffect(Unit) { tournamentViewModel.loadTournaments() }
                    var showGoldUpsell by remember { mutableStateOf(false) }
                    if (showGoldUpsell) TierUpsellSheet(Tier.Gold) { showGoldUpsell = false }
                    TournamentsScreen(
                        upcoming = tournamentViewModel.upcomingTournaments(),
                        recent = tournamentViewModel.recentTournaments(),
                        isLoading = tournamentState.isLoading,
                        onBack = null,
                        onCreate = {
                            if (user.hasTier(Tier.Gold)) {
                                tourneysNav.navigate(Routes.CreateTournament) { launchSingleTop = true }
                            } else {
                                showGoldUpsell = true
                            }
                        },
                        onTournamentClick = { tid -> tourneysNav.navigate(Routes.tournamentDetail(tid)) },
                    )
                }
                tournamentPlayerRoutes(
                    nav = tourneysNav,
                    fallbackRoute = Routes.Tournaments,
                    user = user,
                    tournamentViewModel = tournamentViewModel,
                    golfersState = golfersState,
                    context = context,
                )
            }

            MainTab.Profile -> NavHost(
                navController = profileNav,
                startDestination = "profile_main",
                modifier = Modifier.padding(padding),
            ) {
                composable("profile_main") {
                    BackHandler(enabled = selectedTab == MainTab.Profile.tag) { }
                    var notificationPrefs by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
                    LaunchedEffect(user.id) {
                        runCatching { app.linksideRepository.fetchNotificationPrefs() }
                            .onSuccess { notificationPrefs = it }
                    }
                    ProfileScreen(
                        user = user,
                        profilePreferences = profilePreferences,
                        courseSearchResults = teeTimeState.courseSearchResults,
                        isSearchingCourses = teeTimeState.isSearchingCourses,
                        isUploadingAvatar = authState.isUploadingAvatar,
                        declinedTeeTimes = declinedTeeTimes,
                        declinedTrips = declinedTrips,
                        withdrawnTournaments = withdrawnTournaments,
                        previousTeeTimes = previousTeeTimes,
                        pastOutings = outingViewModel.pastOutings(user),
                        roundScores = teeTimeState.roundScores,
                        onDarkModeChange = onDarkModeChange,
                        onEditProfile = { profileNav.navigate("edit_profile") },
                        onSearchCourses = { query -> profileCourseQuery = query },
                        onAddFavoriteCourse = authViewModel::addFavoriteCourse,
                        onRemoveFavoriteCourse = authViewModel::removeFavoriteCourse,
                        onUploadAvatar = authViewModel::uploadAvatar,
                        onDeleteAvatar = authViewModel::deleteAvatar,
                        onDeclinedTeeTimeClick = { id -> profileNav.navigate(Routes.teeTimeDetail(id)) },
                        onDeclinedTripClick = { id -> profileNav.navigate(Routes.tripDetail(id)) },
                        onWithdrawnTournamentClick = { id -> profileNav.navigate(Routes.tournamentDetail(id)) },
                        onPreviousTeeTimeClick = { id -> profileNav.navigate(Routes.teeTimeDetail(id)) },
                        onPastOutingClick = { id -> profileNav.navigate(Routes.outingDetail(id)) },
                        onOpenStats = { profileNav.navigate(Routes.Stats) },
                        notificationPrefs = notificationPrefs,
                        onNotificationPrefChange = { category, enabled ->
                            val previous = notificationPrefs
                            notificationPrefs = previous + (category to enabled)
                            scope.launch {
                                runCatching { app.linksideRepository.updateNotificationPref(category, enabled) }
                                    .onFailure {
                                        notificationPrefs = previous
                                        Toast.makeText(context, "Couldn't save that preference", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        },
                        onSmsConsentChange = { enabled ->
                            scope.launch { runCatching { app.linksideRepository.updateSmsConsent(enabled) } }
                        },
                        onLinkEmail = { profileNav.navigate(Routes.LinkEmail) },
                        onLinkGoogle = {
                            scope.launch {
                                GoogleSignInHelper.signIn(context)
                                    .onSuccess { token ->
                                        authViewModel.linkGoogle(token) {
                                            Toast.makeText(context, "Google account linked", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .onFailure { error ->
                                        if (error !is androidx.credentials.exceptions.GetCredentialCancellationException) {
                                            Toast.makeText(
                                                context,
                                                error.message ?: "Google link failed",
                                                Toast.LENGTH_LONG,
                                            ).show()
                                        }
                                    }
                            }
                        },
                        isLinkingGoogle = authState.isLoading,
                        onOpenAdmin = if (user.isAdmin) {
                            { profileNav.navigate(Routes.AdminHome) }
                        } else {
                            null
                        },
                        onSignOut = onSignOut,
                        onDeleteAccount = {
                            scope.launch {
                                PushTokenManager.unregisterFromServer(app.linksideRepository)
                                PushTokenManager.clearCache(context)
                                TeeTimeReminders.cancelAll(context)
                                golfersViewModel.clearLocalData()
                                authViewModel.deleteAccount {}
                            }
                        },
                    )
                }
                composable(Routes.AdminHome) {
                    AdminHomeScreen(
                        onBack = { profileNav.safePopBack("profile_main") },
                        onOpenSimulator = { profileNav.navigate(Routes.AdminSimulatorBookings) },
                    )
                }
                composable(Routes.AdminSimulatorBookings) {
                    AdminSimulatorBookingsScreen(
                        viewModel = adminViewModel,
                        onBack = { profileNav.safePopBack(Routes.AdminHome) },
                        onOpenBooking = { booking ->
                            adminViewModel.loadBooking(booking.id, booking)
                            profileNav.navigate(Routes.adminSimulatorBooking(booking.id))
                        },
                    )
                }
                composable(
                    route = Routes.AdminSimulatorBooking,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    AdminSimulatorBookingDetailScreen(
                        bookingId = id,
                        viewModel = adminViewModel,
                        onBack = { profileNav.safePopBack(Routes.AdminSimulatorBookings) },
                    )
                }
                composable(Routes.LinkEmail) {
                    LinkEmailScreen(
                        isLoading = authState.isLoading,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onLink = { email, password ->
                            authViewModel.linkEmail(email, password) {
                                Toast.makeText(context, "Email linked", Toast.LENGTH_SHORT).show()
                                profileNav.safePopBack("profile_main")
                            }
                        },
                    )
                }
                tournamentPlayerRoutes(
                    nav = profileNav,
                    fallbackRoute = "profile_main",
                    user = user,
                    tournamentViewModel = tournamentViewModel,
                    golfersState = golfersState,
                    context = context,
                )
                composable(
                    route = Routes.TripDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredTripDetail(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onOpenChat = { profileNav.navigate(Routes.tripChat(id)) },
                        onTeeTimeClick = { teeTimeId -> profileNav.navigate(Routes.teeTimeDetail(teeTimeId)) },
                        onEdit = { profileNav.navigate(Routes.editGolfTrip(it)) },
                        onManageInvitees = { profileNav.navigate(Routes.manageTripInvitees(it)) },
                        onDeleted = { profileNav.safePopBack("profile_main") },
                        onManualInvites = { openManualInviteSms(context, it) },
                        onOpenUrl = { url ->
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        },
                    )
                }
                composable(
                    route = Routes.TripChat,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val trip = tripViewModel.trip(id)
                    LaunchedEffect(id) {
                        if (trip == null) tripViewModel.refreshTrip(id)
                    }
                    val currentTrip = tripViewModel.trip(id)
                    if (currentTrip != null) {
                        TripChatScreen(
                            tripName = currentTrip.name,
                            tripId = id,
                            user = user,
                            messages = tripState.tripMessages[id].orEmpty(),
                            isSending = tripState.isSendingMessage,
                            isCreatingPoll = tripState.isCreatingPoll,
                            tripCreatorId = currentTrip.creatorId,
                            mentionCandidates = mentionCandidatesFrom(currentTrip.invites, user.id),
                            onBack = { profileNav.safePopBack("profile_main") },
                            onLoad = { tripViewModel.loadMessages(id) },
                            onStartPolling = { tripViewModel.startChatPolling(id) },
                            onStopPolling = { tripViewModel.stopChatPolling() },
                            onSend = { text, mentions -> tripViewModel.sendMessage(id, text, mentions) },
                            onToggleReaction = { messageId, emoji ->
                                tripViewModel.toggleReaction(id, messageId, emoji)
                            },
                            onCreatePoll = { q, opts, multi -> tripViewModel.createPoll(id, q, opts, multi) },
                            onVotePoll = { pollId, ids -> tripViewModel.votePoll(id, pollId, ids) },
                            onClosePoll = { pollId -> tripViewModel.closePoll(id, pollId) },
                            onDeletePoll = { pollId -> tripViewModel.deletePoll(id, pollId) },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.EditGolfTrip,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredEditGolfTrip(
                        tripId = id,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onSaved = { profileNav.safePopBack("profile_main") },
                    )
                }
                composable(
                    route = Routes.ManageTripInvitees,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    WiredManageTripInvitees(
                        tripId = id,
                        user = user,
                        tripViewModel = tripViewModel,
                        tripState = tripState,
                        golfersState = golfersState,
                        golfersViewModel = golfersViewModel,
                        repository = app.linksideRepository,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onManualInvites = { openManualInviteSms(context, it) },
                    )
                }
                composable(
                    route = Routes.TeeTimeDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        TeeTimeDetailScreen(
                            teeTime = teeTime,
                            user = user,
                            photos = teeTimeState.teeTimePhotos[id].orEmpty(),
                            myScore = teeTimeState.roundScores[id],
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            courseWebsiteUrl = teeTime.courseId?.let { teeTimeState.courseWebsites[it] },
                            inviteeAvatars = rememberAvatars(app.linksideRepository, teeTime.invites.map { it.userId }),
                            canEditTeamName = teeTime.creatorId == user.id ||
                                teeTime.myInvite(user) != null ||
                                tripState.trips.firstOrNull { it.id == teeTime.tripId }?.isHost(user) == true,
                            onSaveTeamName = { name -> teeTimeViewModel.updateTeamName(id, name) },
                            isLoading = teeTimeState.isLoading,
                            isUploadingPhoto = teeTimeState.isUploadingPhoto,
                            isSavingScore = teeTimeState.isSavingScore,
                            onBack = { profileNav.safePopBack("profile_main") },
                            onRsvp = { status, note, notifyOnYes ->
                                teeTimeViewModel.updateRsvp(
                                    teeTimeId = id,
                                    phone = user.phone,
                                    status = status,
                                    userId = user.id,
                                    note = note,
                                    notifyOnYes = notifyOnYes,
                                )
                            },
                            onOpenChat = { profileNav.navigate(Routes.teeTimeChat(id)) },
                            onUploadPhoto = { bytes, mime -> teeTimeViewModel.uploadPhoto(id, bytes, mime) },
                            onDeletePhoto = { photo -> teeTimeViewModel.deletePhoto(id, photo.id) },
                            chatMessages = teeTimeState.teeTimeMessages[id].orEmpty(),
                            onLoadMessages = { teeTimeViewModel.loadMessages(id) },
                            onSaveScore = { score -> teeTimeViewModel.saveRoundScore(id, score) },
                            onEdit = null,
                            onSendPendingInvites = {
                                teeTimeViewModel.sendPendingInvites(id) { manuals ->
                                    if (manuals.isNotEmpty()) {
                                        openManualInviteSms(context, manuals)
                                    }
                                }
                            },
                            onViewScorecards = { profileNav.navigate(Routes.scorecards(id)) },
                            onEnterScores = { profileNav.navigate(Routes.enterScores(id)) },
                            onWolf = { profileNav.navigate(Routes.wolfGame(id)) },
                            handicaps = teeTimeState.teeTimeHandicaps[id].orEmpty(),
                            onShareRound = { profileNav.navigate(Routes.roundSummary(id)) },
                            onBumpInvite = { invite ->
                                bumpInvitee(context, teeTimeViewModel, teeTime, invite, user.displayName)
                            },
                            onToggleInviteAccess = { invite ->
                                invite.userId?.let { teeTimeViewModel.toggleInviteAccess(id, it) }
                            },
                            onSendLinksideInvite = { invite ->
                                invite.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                                    teeTimeViewModel.prepareLinksideInvite(phone, invite.name, user.displayName) { manual ->
                                        openManualInviteSms(context, listOf(manual))
                                    }
                                }
                            },
                            onRemoveInvite = { invite ->
                                teeTimeViewModel.removeInvite(id, invite.userId, invite.phone)
                            },
                            onManageResponse = { invite, status ->
                                teeTimeViewModel.updateRsvp(
                                    teeTimeId = id,
                                    phone = invite.phone,
                                    status = status,
                                    userId = invite.userId,
                                )
                            },
                            isDisablingAutopilot = teeTimeState.isDisablingAutopilot,
                            onDisableAutopilot = { teeTimeViewModel.disableAutopilot(id) },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.Scorecards,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    ScorecardViewerScreen(
                        courseName = teeTime?.courseName ?: "Scorecards",
                        scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                        onBack = { profileNav.safePopBack("profile_main") },
                        onShareRound = { profileNav.navigate(Routes.roundSummary(id)) },
                        onPlayerOfTheDay = { profileNav.navigate(Routes.playerOfTheDay(id)) },
                        onEnterScores = { profileNav.navigate(Routes.enterScores(id)) },
                        onScanImage = { bytes, mime -> teeTimeViewModel.scanScorecard(id, bytes, mime) },
                        onDeleteScorecard = { card -> teeTimeViewModel.deleteScorecard(id, card.id) },
                        onSaveScanDrafts = { drafts -> teeTimeViewModel.saveScanDrafts(id, drafts) },
                        onDismissScanDrafts = { teeTimeViewModel.clearScanDrafts() },
                        scanDrafts = teeTimeState.scanDrafts,
                        golfers = teeTime?.invites.orEmpty().toScorecardGolfers(),
                        currentUserId = user.id,
                        user = user,
                        isScanning = teeTimeState.isScanningScorecard,
                        isSaving = teeTimeState.isSavingScorecard,
                    )
                }
                composable(
                    route = Routes.EnterScores,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        HoleByHoleEntryScreen(
                            teeTime = teeTime,
                            user = user,
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            repository = app.linksideRepository,
                            isSaving = teeTimeState.isSavingScorecard,
                            onBack = { profileNav.safePopBack("profile_main") },
                            onSave = { name, holes, front9, back9, total, rating, slope, golferKey ->
                                teeTimeViewModel.saveManualScorecard(
                                    teeTimeId = id,
                                    playerName = name,
                                    holes = holes,
                                    front9 = front9,
                                    back9 = back9,
                                    total = total,
                                    courseRating = rating,
                                    courseSlope = slope,
                                    golferKey = golferKey,
                                ) { profileNav.safePopBack("profile_main") }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.WolfGame,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                    }
                    val wolfVm: WolfGameViewModel = viewModel(
                        key = "wolf-profile-$id",
                        factory = WolfGameViewModel.Factory(app.linksideRepository, id),
                    )
                    WolfGameScreen(
                        viewModel = wolfVm,
                        holesCount = teeTime?.holesCount ?: 18,
                        onBack = { profileNav.popBackStack() },
                    )
                }
                composable(
                    route = Routes.RoundSummary,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        teeTimeViewModel.refreshTeeTime(id)
                    }
                    if (teeTime != null) {
                        RoundSummaryScreen(
                            teeTime = teeTime,
                            summary = teeTimeState.roundSummaries[id],
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            isLoading = teeTimeState.isLoadingRoundSummary,
                            errorMessage = teeTimeState.errorMessage,
                            onBack = { profileNav.safePopBack("profile_main") },
                            onLoad = { teeTimeViewModel.loadRoundSummary(id) },
                            onOpenPlayerOfTheDay = { profileNav.navigate(Routes.playerOfTheDay(id)) },
                            onGenerateRecap = { teeTimeViewModel.generateRecap(id) },
                            isGeneratingRecap = teeTimeState.isGeneratingRecap,
                            user = user,
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.PlayerOfTheDay,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        teeTimeViewModel.refreshTeeTime(id)
                        teeTimeViewModel.loadTeeTimeDetail(id)
                    }
                    if (teeTime != null) {
                        PlayerOfTheDayScreen(
                            teeTime = teeTime,
                            scorecards = teeTimeState.teeTimeScorecards[id].orEmpty(),
                            onBack = { profileNav.safePopBack("profile_main") },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.TeeTimeChat,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val teeTime = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    LaunchedEffect(id) {
                        if (teeTime == null) teeTimeViewModel.refreshTeeTime(id)
                    }
                    val current = teeTimeState.teeTimes.firstOrNull { it.id == id }
                    if (current != null) {
                        TeeTimeChatScreen(
                            courseName = current.courseName,
                            teeTimeId = id,
                            user = user,
                            messages = teeTimeState.teeTimeMessages[id].orEmpty(),
                            isSending = teeTimeState.isSendingMessage,
                            mentionCandidates = mentionCandidatesFrom(current.invites, user.id),
                            onBack = { profileNav.safePopBack("profile_main") },
                            onLoad = { teeTimeViewModel.loadMessages(id) },
                            onStartPolling = { teeTimeViewModel.startChatPolling(id) },
                            onStopPolling = { teeTimeViewModel.stopChatPolling() },
                            onSend = { text, mentions -> teeTimeViewModel.sendMessage(id, text, mentions) },
                            onToggleReaction = { messageId, emoji ->
                                teeTimeViewModel.toggleReaction(id, messageId, emoji)
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.OutingDetail,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    LaunchedEffect(id) { outingViewModel.refreshOuting(id) }
                    val outing = outingViewModel.outing(id)
                    if (outing != null) {
                        OutingDetailScreen(
                            outing = outing,
                            user = user,
                            savedGolfers = golfersState.golfers,
                            weatherTeeTime = outingState.weatherTeeTime,
                            isLoading = outingState.isLoading,
                            onBack = { profileNav.safePopBack("profile_main") },
                            onRefresh = { outingViewModel.refreshOuting(id) },
                            onEdit = { profileNav.navigate(Routes.editOuting(id)) },
                            onCancel = {
                                outingViewModel.cancel(id) { profileNav.safePopBack("profile_main") }
                            },
                            onSlotClick = { slotId -> profileNav.navigate(Routes.teeTimeDetail(slotId)) },
                            onReassign = { golfer, slotId -> outingViewModel.reassign(id, golfer, slotId) },
                            onSetStatus = { golfer, status -> outingViewModel.setStatus(id, golfer, status) },
                            onRemove = { golfer -> outingViewModel.removeGolfer(id, golfer) },
                            onAddGolfers = { friends -> outingViewModel.addGolfers(id, friends) },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(
                    route = Routes.EditOuting,
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty().decodeRoute()
                    val outing = outingViewModel.outing(id)
                    if (outing != null) {
                        EditOutingScreen(
                            outing = outing,
                            isLoading = outingState.isLoading,
                            onBack = { profileNav.safePopBack("profile_main") },
                            onSave = { name, date, slots ->
                                outingViewModel.updateOuting(id, name, date, slots) {
                                    profileNav.safePopBack("profile_main")
                                }
                            },
                        )
                    } else {
                        LoadingWithBack(onBack = { profileNav.safePopBack("profile_main") })
                    }
                }
                composable(Routes.Stats) {
                    StatsScreen(
                        stats = teeTimeState.golfStats,
                        isLoading = teeTimeState.isLoadingStats,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onLoad = { teeTimeViewModel.loadStats() },
                    )
                }
                composable("edit_profile") {
                    EditProfileScreen(
                        user = user,
                        isLoading = authState.isLoading,
                        onBack = { profileNav.safePopBack("profile_main") },
                        onSave = { firstName, lastName, address, city, state, zipCode, handicapText ->
                            authViewModel.updateProfileExtended(
                                firstName = firstName,
                                lastName = lastName,
                                address = address,
                                city = city,
                                state = state,
                                zipCode = zipCode,
                                handicapText = handicapText,
                            ) {
                                profileNav.safePopBack("profile_main")
                            }
                        },
                        onSendPhoneCode = { phone, onResult ->
                            authViewModel.sendPhoneVerificationCode(phone, onResult)
                        },
                        onChangePhone = { phone, code, onSuccess ->
                            authViewModel.linkPhone(phone, code) {
                                onSuccess()
                                Toast.makeText(context, "Phone number updated", Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }
            }
        }
    }
}


/**
 * Opens the Messages app for the first manual invite SMS; toasts if more remain.
 */
/**
 * Bumps an invitee for their RSVP. Linkside users get a server-side push/in-app
 * notification; non-Linkside golfers are bumped by opening a pre-filled SMS.
 * Mirrors iOS TeeTimeDetailView.sendBump.
 */
private fun bumpInvitee(
    context: android.content.Context,
    viewModel: com.linkside.app.viewmodel.TeeTimeViewModel,
    teeTime: com.linkside.app.data.model.TeeTime,
    invite: com.linkside.app.data.model.Invite,
    hostName: String,
) {
    if (!invite.userId.isNullOrBlank()) {
        viewModel.bumpInvitee(teeTime.id, invite.userId, invite.phone) { success ->
            Toast.makeText(
                context,
                if (success) "Reminder sent to ${invite.name}" else "Couldn’t send reminder. Please try again.",
                if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG,
            ).show()
        }
    } else if (!invite.phone.isNullOrBlank()) {
        val body = "\u26F3 $hostName here — are you in for golf at ${teeTime.courseName} on " +
            "${teeTime.formattedDate()}? Reply YES, NO, or MAYBE!"
        openManualInviteSms(
            context,
            listOf(ManualInvite(phone = invite.phone!!, name = invite.name, message = body)),
        )
    }
}

private fun openManualInviteSms(context: android.content.Context, invites: List<ManualInvite>) {
    val pending = invites.filter { it.message.isNotBlank() && it.phone.isNotBlank() }
    if (pending.isEmpty()) return
    val first = pending.first()
    val smsUri = Uri.parse("smsto:${Uri.encode(first.phone)}")
    val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
        putExtra("sms_body", first.message)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(
            context,
            "Could not open Messages. Please text ${first.name} manually.",
            Toast.LENGTH_LONG,
        ).show()
    }
    if (pending.size > 1) {
        Toast.makeText(
            context,
            "Invite sent draft opened. ${pending.size - 1} more invite(s) still need a text.",
            Toast.LENGTH_LONG,
        ).show()
    }
}

/**
 * Chat @mention candidates from an invite list: named participants (excluding
 * self), de-duplicated by name. SMS-only invitees keep a null userId so they can
 * be tagged visually without receiving a push. Mirrors iOS mentionCandidates.
 */
private fun mentionCandidatesFrom(
    invites: List<com.linkside.app.data.model.Invite>,
    myId: String,
): List<MentionCandidate> {
    val seen = mutableSetOf<String>()
    return invites.mapNotNull { inv ->
        val name = inv.name.trim()
        if (name.isEmpty()) return@mapNotNull null
        if (inv.userId != null && inv.userId == myId) return@mapNotNull null
        if (!seen.add(name.lowercase())) return@mapNotNull null
        MentionCandidate(userId = inv.userId, name = name)
    }
}

/**
 * Pops one level, but never removes [rootRoute] from the stack.
 * A second tap after returning home (same spot as the back button) used to
 * call popBackStack() on the root and leave the NavHost empty / solid green.
 */
internal fun NavHostController.safePopBack(rootRoute: String) {
    val currentRoute = currentDestination?.route
    if (currentRoute == null || currentRoute == rootRoute) return
    if (previousBackStackEntry == null) return
    popBackStack()
}

@Composable
internal fun LoadingWithBack(
    onBack: () -> Unit,
    title: String? = null,
) {
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = title, onBack = onBack) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = LinksideColors.Accent)
        }
    }
}

private fun NavGraphBuilder.friendGroupRoutes(
    nav: NavHostController,
    rootRoute: String,
    user: User,
    golfersViewModel: GolfersViewModel,
    context: android.content.Context,
) {
    composable(Routes.FriendGroups) {
        val golfersState by golfersViewModel.uiState.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { golfersViewModel.syncFromServer() }
        FriendGroupsScreen(
            groups = golfersState.groups,
            canCreateGroup = golfersViewModel.canCreateGroup(user),
            onBack = { nav.safePopBack(rootRoute) },
            onCreateGroup = {
                if (golfersViewModel.canCreateGroup(user)) {
                    nav.navigate(Routes.editGroup(null))
                } else {
                    Toast.makeText(context, "Bronze accounts are limited to 3 friend groups.", Toast.LENGTH_LONG).show()
                }
            },
            onEditGroup = { group -> nav.navigate(Routes.editGroup(group.id)) },
            onDeleteGroup = { golfersViewModel.deleteGroup(it) },
            canReorder = user.hasTier(Tier.Silver) && golfersState.groups.size > 1,
            onMoveGroup = { from, to -> golfersViewModel.moveGroup(from, to) },
        )
    }
    composable(
        route = Routes.EditGroup,
        arguments = listOf(navArgument("id") { type = NavType.StringType }),
    ) { entry ->
        val golfersState by golfersViewModel.uiState.collectAsStateWithLifecycle()
        val rawId = entry.arguments?.getString("id").orEmpty().decodeRoute()
        val isNew = rawId.isBlank() || rawId.equals("new", ignoreCase = true)
        val group = if (isNew) {
            null
        } else {
            golfersState.groups.firstOrNull { it.id.equals(rawId, ignoreCase = true) }
        }
        LaunchedEffect(rawId) { golfersViewModel.syncFromServer() }
        EditGroupScreen(
            group = group,
            savedGolfers = golfersState.golfers,
            contactStatuses = golfersState.contactStatuses,
            isLoadingGolfers = golfersState.isLoading,
            isSaving = golfersState.isSavingGroup,
            onRefreshGolfers = { golfersViewModel.syncFromServer() },
            onBack = { nav.safePopBack(rootRoute) },
            onSave = { name, members ->
                when {
                    !isNew && group == null -> {
                        Toast.makeText(context, "Group not found. Pull to refresh and try again.", Toast.LENGTH_LONG).show()
                    }
                    group == null -> {
                        if (!golfersViewModel.canCreateGroup(user)) {
                            Toast.makeText(
                                context,
                                "Bronze accounts are limited to 3 friend groups.",
                                Toast.LENGTH_LONG,
                            ).show()
                            return@EditGroupScreen
                        }
                        golfersViewModel.createGroup(name, members) { nav.safePopBack(rootRoute) }
                    }
                    else -> {
                        golfersViewModel.updateGroup(group.copy(name = name, members = members)) {
                            nav.safePopBack(rootRoute)
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = LinksideColors.AccentLabel,
    selectedTextColor = LinksideColors.AccentLabel,
    unselectedIconColor = LinksideColors.TextTertiary,
    unselectedTextColor = LinksideColors.TextTertiary,
    indicatorColor = LinksideColors.AccentChipBackground,
)
