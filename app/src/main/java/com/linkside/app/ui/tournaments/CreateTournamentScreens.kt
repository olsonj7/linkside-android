package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.GolfCourse
import com.linkside.app.data.model.tournamentFormatLabel
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.components.SecondaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTournamentEntryScreen(
    onBack: () -> Unit,
    onWizard: () -> Unit,
    onManual: () -> Unit,
) {
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "New Tournament", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("How would you like to set this up?", color = LinksideColors.TextSecondary)
            ChoiceCard(
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LinksideColors.AccentLabel) },
                title = "Guided Setup Wizard",
                detail = "Step-by-step through basics, format, capacity, and payment.",
                onClick = onWizard,
            )
            ChoiceCard(
                icon = { Icon(Icons.Default.Edit, contentDescription = null, tint = LinksideColors.AccentLabel) },
                title = "Manual Setup",
                detail = "Fill out one form with every field at once.",
                onClick = onManual,
            )
        }
    }
}

@Composable
private fun ChoiceCard(icon: @Composable () -> Unit, title: String, detail: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTournamentScreen(
    courseResults: List<GolfCourse>,
    isSearchingCourse: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSearchCourse: (String) -> Unit,
    onClearCourseSearch: () -> Unit,
    onCreate: (TournamentFormState, status: String) -> Unit,
) {
    var state by remember { mutableStateOf(TournamentFormState()) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "New Tournament", onBack = onBack) },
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
            )
            CreateActions(state, isSaving, errorMessage, onCreate)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSetupWizardScreen(
    courseResults: List<GolfCourse>,
    isSearchingCourse: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSearchCourse: (String) -> Unit,
    onClearCourseSearch: () -> Unit,
    onCreate: (TournamentFormState, status: String) -> Unit,
) {
    val fieldSteps = EditorSection.entries
    val lastIndex = fieldSteps.size // review step
    var step by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf(TournamentFormState()) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "New Tournament", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(lastIndex + 1) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (index <= step) LinksideColors.Accent else LinksideColors.Muted.copy(alpha = 0.4f),
                            ),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    if (step < fieldSteps.size) fieldSteps[step].name.replaceFirstChar { it.uppercase() } else "Review",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.TextPrimary,
                )
                if (step < fieldSteps.size) {
                    TournamentEditorFields(
                        state = state,
                        onChange = { state = it },
                        courseResults = courseResults,
                        isSearchingCourse = isSearchingCourse,
                        onSearchCourse = onSearchCourse,
                        onClearCourseSearch = onClearCourseSearch,
                        sections = setOf(fieldSteps[step]),
                    )
                } else {
                    ReviewCard(state)
                    CreateActions(state, isSaving, errorMessage, onCreate)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (step > 0) {
                    SecondaryButton(
                        title = "Back",
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (step < lastIndex) {
                    PrimaryButton(
                        title = "Next",
                        onClick = { step += 1 },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(state: TournamentFormState) {
    val date = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
        .format(Instant.ofEpochMilli(state.dateMillis).atZone(ZoneId.systemDefault()).toLocalDate())
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(state.name.ifBlank { "Untitled" }, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        Text(state.courseName.ifBlank { "Course TBA" }, color = LinksideColors.TextSecondary)
        Text(date, color = LinksideColors.TextSecondary)
        Text(tournamentFormatLabel(state.format), color = LinksideColors.TextSecondary)
        state.entryFee.toDoubleOrNull()?.takeIf { it > 0 }?.let {
            Text("Entry $${String.format("%.2f", it)}", color = LinksideColors.AccentLabel)
        }
    }
}

@Composable
private fun CreateActions(
    state: TournamentFormState,
    isSaving: Boolean,
    errorMessage: String?,
    onCreate: (TournamentFormState, status: String) -> Unit,
) {
    if (!errorMessage.isNullOrBlank()) {
        Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
    }
    PrimaryButton(
        title = if (isSaving) "Saving…" else "Open for Registration",
        onClick = { onCreate(state, "open") },
        enabled = state.canOpen && !isSaving,
    )
    if (state.linksidePayNeedsFee) {
        Text(
            "Set an entry fee above to open registration with Linkside payments, or save as a draft first.",
            style = MaterialTheme.typography.bodySmall,
            color = LinksideColors.Terracotta,
        )
    }
    SecondaryButton(
        title = if (isSaving) "Saving…" else "Save as Draft",
        onClick = { onCreate(state, "draft") },
        enabled = state.canSubmit && !isSaving,
    )
    if (!state.canSubmit && !isSaving) {
        Text(
            "Enter a tournament name and select a course to save or open registration.",
            style = MaterialTheme.typography.bodySmall,
            color = LinksideColors.Terracotta,
        )
    }
}
