package com.linkside.app.ui.tournaments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.Tournament
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTournamentScreen(
    tournament: Tournament,
    courseResults: List<GolfCourse>,
    isSearchingCourse: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSearchCourse: (String) -> Unit,
    onClearCourseSearch: () -> Unit,
    onSave: (TournamentFormState) -> Unit,
) {
    var state by remember(tournament.id) { mutableStateOf(tournament.toFormState()) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Edit Tournament", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TournamentEditorFields(
                state = state,
                onChange = { state = it },
                courseResults = courseResults,
                isSearchingCourse = isSearchingCourse,
                onSearchCourse = onSearchCourse,
                onClearCourseSearch = onClearCourseSearch,
                showStatus = true,
            )
            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
            }
            PrimaryButton(
                title = if (isSaving) "Saving…" else "Save Changes",
                onClick = { onSave(state) },
                enabled = state.canSubmit && !isSaving,
            )
        }
    }
}
