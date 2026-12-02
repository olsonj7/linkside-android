package com.linkside.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.data.model.ManualInvite
import com.linkside.app.data.model.User
import com.linkside.app.data.repository.LinksideRepository
import com.linkside.app.ui.components.rememberAvatars
import com.linkside.app.ui.trips.CreateGolfTripScreen
import com.linkside.app.ui.trips.EditGolfTripScreen
import com.linkside.app.ui.trips.ManageTripInviteesScreen
import com.linkside.app.ui.trips.TripDetailScreen
import com.linkside.app.viewmodel.GolfersUiState
import com.linkside.app.viewmodel.GolfersViewModel
import com.linkside.app.viewmodel.TripUiState
import com.linkside.app.viewmodel.TripViewModel

@Composable
fun WiredTripDetail(
    tripId: String,
    user: User,
    tripViewModel: TripViewModel,
    tripState: TripUiState,
    golfersState: GolfersUiState,
    golfersViewModel: GolfersViewModel,
    repository: LinksideRepository,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onTeeTimeClick: (String) -> Unit,
    onEdit: (String) -> Unit,
    onManageInvitees: (String) -> Unit,
    onDeleted: () -> Unit,
    onManualInvites: (List<ManualInvite>) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val trip = tripViewModel.trip(tripId)
    LaunchedEffect(tripId) {
        if (trip == null) tripViewModel.refreshTrip(tripId)
        tripViewModel.loadTripDetail(tripId)
        tripViewModel.loadPaymentInfo(tripId)
    }
    val current = tripViewModel.trip(tripId)
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LinksideColors.Accent)
        }
        return
    }
    TripDetailScreen(
        trip = current,
        user = user,
        inviteeAvatars = rememberAvatars(repository, current.invites.map { it.userId }),
        teeTimes = tripState.tripTeeTimes[tripId].orEmpty(),
        photos = tripState.tripPhotos[tripId].orEmpty(),
        announcements = tripState.tripAnnouncements[tripId].orEmpty(),
        isLoading = tripState.isLoading,
        isUploadingPhoto = tripState.isUploadingPhoto,
        isPostingAnnouncement = tripState.isPostingAnnouncement,
        onBack = onBack,
        onRsvp = { status, note -> tripViewModel.rsvpTrip(tripId, status, note) },
        onToggleDeposit = { invite, paid ->
            tripViewModel.setDepositPaid(tripId, invite.phone, invite.userId, paid)
        },
        onToggleBalance = { invite, paid ->
            tripViewModel.setBalancePaid(tripId, invite.phone, invite.userId, paid)
        },
        onNotifyOnYes = { enabled -> tripViewModel.setNotifyOnYes(tripId, enabled) },
        onToggleInviteAccess = { invite ->
            invite.userId?.let { tripViewModel.toggleInviteAccess(tripId, it) }
        },
        onOpenChat = onOpenChat,
        onTeeTimeClick = onTeeTimeClick,
        onUploadPhoto = { bytes, mime -> tripViewModel.uploadPhoto(tripId, bytes, mime) },
        onDeletePhoto = { photo -> tripViewModel.deletePhoto(tripId, photo.id) },
        onPostAnnouncement = { message -> tripViewModel.postAnnouncement(tripId, message) },
        onUpdateAnnouncement = { announcement, message ->
            tripViewModel.updateAnnouncement(tripId, announcement.id, message)
        },
        onDeleteAnnouncement = { announcement ->
            tripViewModel.deleteAnnouncement(tripId, announcement.id)
        },
        chatMessages = tripState.tripMessages[tripId].orEmpty(),
        onLoadMessages = { tripViewModel.loadMessages(tripId) },
        savedGolfers = golfersState.golfers,
        friendGroups = golfersState.groups,
        contactStatuses = golfersState.contactStatuses,
        collectEnabled = tripState.collectEnabled,
        payingKind = tripState.payingKind,
        isOnboarding = tripState.isOnboarding,
        paymentError = tripState.paymentError,
        pendingPayment = tripState.pendingPayment,
        onEdit = { onEdit(tripId) },
        onDelete = { tripViewModel.deleteTrip(tripId, onDeleted) },
        onManageInvitees = { onManageInvitees(tripId) },
        onAddInvitees = { friends ->
            tripViewModel.addInvites(tripId, friends) { manuals ->
                if (manuals.isNotEmpty()) onManualInvites(manuals)
            }
        },
        onPay = { kind -> tripViewModel.startTripPayment(tripId, kind) },
        onPaymentPresented = tripViewModel::onTripPaymentPresented,
        onPaymentCompleted = { tripViewModel.onTripPaymentCompleted(tripId) },
        onPaymentCanceled = tripViewModel::onTripPaymentCanceled,
        onPaymentFailed = tripViewModel::onTripPaymentFailed,
        onSetupPayments = { tripViewModel.startHostOnboarding(onOpenUrl) },
    )
}

@Composable
fun WiredCreateGolfTrip(
    tripViewModel: TripViewModel,
    tripState: TripUiState,
    golfersState: GolfersUiState,
    golfersViewModel: GolfersViewModel,
    onBack: () -> Unit,
    onCreated: (tripId: String, manuals: List<ManualInvite>) -> Unit,
) {
    LaunchedEffect(Unit) {
        tripViewModel.clearPlaceSearch()
        golfersViewModel.syncFromServer()
    }
    CreateGolfTripScreen(
        savedGolfers = golfersState.golfers,
        friendGroups = golfersState.groups,
        contactStatuses = golfersState.contactStatuses,
        placeResults = tripState.placeSearchResults,
        isSearchingPlaces = tripState.isSearchingPlaces,
        isSaving = tripState.isSavingTrip,
        errorMessage = tripState.errorMessage,
        onBack = onBack,
        onSearchPlaces = tripViewModel::searchPlaces,
        onClearPlaceSearch = tripViewModel::clearPlaceSearch,
        onCreate = { name, location, start, end, needed, invites, cost, deposit, notes, placeId, paymentLink, venmo ->
            tripViewModel.createTrip(
                name, location, start, end, needed, invites, cost, deposit, notes, placeId, paymentLink, venmo,
            ) { result ->
                onCreated(result.trip.id, result.manualInvites)
            }
        },
    )
}

@Composable
fun WiredEditGolfTrip(
    tripId: String,
    tripViewModel: TripViewModel,
    tripState: TripUiState,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val trip = tripViewModel.trip(tripId) ?: return
    LaunchedEffect(tripId) {
        tripViewModel.clearPlaceSearch()
        if (tripViewModel.trip(tripId) == null) tripViewModel.refreshTrip(tripId)
    }
    EditGolfTripScreen(
        trip = trip,
        placeResults = tripState.placeSearchResults,
        isSearchingPlaces = tripState.isSearchingPlaces,
        isSaving = tripState.isSavingTrip,
        errorMessage = tripState.errorMessage,
        onBack = onBack,
        onSearchPlaces = tripViewModel::searchPlaces,
        onClearPlaceSearch = tripViewModel::clearPlaceSearch,
        onSave = { name, location, start, end, needed, cost, deposit, notes, placeId, paymentLink, venmo ->
            tripViewModel.updateTrip(
                tripId, name, location, start, end, needed, cost, deposit, notes, placeId, paymentLink, venmo, onSaved,
            )
        },
    )
}

@Composable
fun WiredManageTripInvitees(
    tripId: String,
    user: User,
    tripViewModel: TripViewModel,
    tripState: TripUiState,
    golfersState: GolfersUiState,
    golfersViewModel: GolfersViewModel,
    repository: LinksideRepository,
    onBack: () -> Unit,
    onManualInvites: (List<ManualInvite>) -> Unit,
) {
    val trip = tripViewModel.trip(tripId) ?: return
    LaunchedEffect(tripId) {
        if (tripViewModel.trip(tripId) == null) tripViewModel.refreshTrip(tripId)
        golfersViewModel.syncFromServer()
    }
    ManageTripInviteesScreen(
        trip = trip,
        user = user,
        savedGolfers = golfersState.golfers,
        friendGroups = golfersState.groups,
        contactStatuses = golfersState.contactStatuses,
        inviteeAvatars = rememberAvatars(repository, trip.invites.map { it.userId }),
        isSaving = tripState.isSavingTrip,
        onBack = onBack,
        onRefreshStatuses = golfersViewModel::refreshContactStatuses,
        onAddInvites = { friends ->
            tripViewModel.addInvites(tripId, friends) { manuals ->
                if (manuals.isNotEmpty()) onManualInvites(manuals)
            }
        },
        onRemoveInvite = { invite ->
            invite.phone?.let { tripViewModel.removeInvite(tripId, it) }
        },
        onUpdateStatus = { invite, status ->
            tripViewModel.updateInviteStatus(tripId, invite.phone, invite.userId, status)
        },
        onToggleDeposit = { invite, paid ->
            tripViewModel.setDepositPaid(tripId, invite.phone, invite.userId, paid)
        },
        onToggleBalance = { invite, paid ->
            tripViewModel.setBalancePaid(tripId, invite.phone, invite.userId, paid)
        },
        onSendSms = onManualInvites,
    )
}
