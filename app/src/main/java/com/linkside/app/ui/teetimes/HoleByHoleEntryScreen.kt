package com.linkside.app.ui.teetimes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.CourseSpecCandidate
import com.linkside.app.data.model.InviteStatus
import com.linkside.app.data.model.PlayFormat
import com.linkside.app.data.model.ScorecardHole
import com.linkside.app.data.model.TeeTime
import com.linkside.app.data.model.TeeTimeScorecard
import com.linkside.app.data.model.User
import com.linkside.app.data.repository.LinksideRepository
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.components.SecondaryButton
import com.linkside.app.ui.components.Tier
import com.linkside.app.ui.components.TierUpsellSheet
import com.linkside.app.ui.components.hasTier
import com.linkside.app.ui.theme.LinksideColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoleByHoleEntryScreen(
    teeTime: TeeTime,
    user: User,
    scorecards: List<TeeTimeScorecard>,
    repository: LinksideRepository,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (
        playerName: String,
        holes: List<ScorecardHole>,
        front9: Int,
        back9: Int,
        total: Int,
        courseRating: Double?,
        courseSlope: Double?,
        golferKey: String?,
    ) -> Unit,
) {
    val roundHoles = (teeTime.holesCount ?: 18).coerceIn(9, 18)
    val isTeamFormat = teeTime.playFormat == PlayFormat.SCRAMBLE.raw ||
        teeTime.playFormat == PlayFormat.BEST_BALL.raw
    val teamLabel = teeTime.teamName?.takeIf { it.isNotBlank() }
        ?: if (teeTime.playFormat == PlayFormat.SCRAMBLE.raw) "Team (Scramble)" else "Team (Best Ball)"
    val yesPlayers = remember(teeTime.invites) {
        teeTime.invites.filter { it.inviteStatus == InviteStatus.YES }
            .sortedByDescending { it.isHost == true }
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedInvite = yesPlayers.getOrNull(selectedIndex)
    val playerName = if (isTeamFormat) {
        teamLabel
    } else {
        selectedInvite?.name ?: user.displayName
    }
    val golferKey = if (isTeamFormat) null else (selectedInvite?.golferKey ?: user.id.takeIf { it.isNotBlank() }?.let { "user:$it" })

    var scoresByPlayer by remember { mutableStateOf(List(maxOf(yesPlayers.size, 1)) { mutableMapOf<Int, String>() }) }
    var totalOverride by remember { mutableStateOf(List(maxOf(yesPlayers.size, 1)) { "" }) }
    var holePars by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var holeHandicaps by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var ratingText by remember { mutableStateOf("") }
    var slopeText by remember { mutableStateOf("") }
    var guidance by remember { mutableStateOf<String?>(null) }
    var courseCandidates by remember { mutableStateOf<List<CourseSpecCandidate>>(emptyList()) }
    var teeCandidates by remember { mutableStateOf<List<CourseSpecCandidate>>(emptyList()) }
    var isLoadingSpecs by remember { mutableStateOf(true) }
    var isScanningSpecs by remember { mutableStateOf(false) }
    var showUpsell by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val specsPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isScanningSpecs = true
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Couldn't read photo")
                repository.scanScorecardSpecs(bytes, context.contentResolver.getType(uri) ?: "image/jpeg")
            }.onSuccess { specs ->
                holePars = specs.holes.mapNotNull { h -> h.par?.let { h.hole to it } }.toMap()
                holeHandicaps = specs.holes.mapNotNull { h ->
                    h.handicap?.takeIf { it in 1..18 }?.let { h.hole to it }
                }.toMap()
                if (specs.courseRating != null) ratingText = specs.courseRating.toString()
                if (specs.courseSlope != null) slopeText = specs.courseSlope.toInt().toString()
            }
            isScanningSpecs = false
        }
    }
    if (showUpsell) TierUpsellSheet(Tier.Silver) { showUpsell = false }

    LaunchedEffect(teeTime.id, scorecards) {
        val specsCard = scorecards.firstOrNull { it.playerName == "_specs_" }
            ?: scorecards.firstOrNull { it.source == "scan" }
            ?: scorecards.firstOrNull()
        val pars = mutableMapOf<Int, Int>()
        val hdcps = mutableMapOf<Int, Int>()
        specsCard?.holes.orEmpty().forEach { hole ->
            hole.par?.let { pars[hole.hole] = it }
            hole.handicap?.takeIf { it in 1..18 }?.let { hdcps[hole.hole] = it }
        }
        holePars = pars
        holeHandicaps = hdcps
        if (ratingText.isEmpty()) {
            val rating = teeTime.courseRating ?: scorecards.firstNotNullOfOrNull { it.courseRating }
            if (rating != null) ratingText = rating.toString()
        }
        if (slopeText.isEmpty()) {
            val slope = teeTime.courseSlope ?: scorecards.firstNotNullOfOrNull { it.courseSlope }
            if (slope != null) slopeText = slope.toInt().toString()
        }
        yesPlayers.forEachIndexed { index, invite ->
            val key = invite.golferKey
            val keyed = key?.let { k -> scorecards.lastOrNull { it.golferKey == k } }
            val card = keyed
                ?: scorecards.lastOrNull {
                    it.golferKey == null && it.playerName == invite.name && it.playerName != "_specs_"
                }
            if (card != null && scoresByPlayer.indices.contains(index)) {
                val map = scoresByPlayer[index].toMutableMap()
                card.holes.orEmpty().forEach { hole ->
                    hole.score?.takeIf { it > 0 }?.let { map[hole.hole] = it.toString() }
                }
                scoresByPlayer = scoresByPlayer.toMutableList().also { it[index] = map }
            }
        }
        if (pars.isEmpty()) {
            isLoadingSpecs = true
            runCatching { repository.fetchCourseSpecs(teeTime.courseId, teeTime.courseName) }
                .onSuccess { check ->
                    guidance = check.guidance
                    courseCandidates = check.courseCandidates.orEmpty()
                    teeCandidates = check.teeCandidates.orEmpty()
                    check.specs?.let { specs ->
                        holePars = specs.holes.mapNotNull { h -> h.par?.let { h.hole to it } }.toMap()
                        holeHandicaps = specs.holes.mapNotNull { h ->
                            h.handicap?.takeIf { it in 1..18 }?.let { h.hole to it }
                        }.toMap()
                        if (ratingText.isEmpty() && specs.courseRating != null) ratingText = specs.courseRating.toString()
                        if (slopeText.isEmpty() && specs.courseSlope != null) slopeText = specs.courseSlope.toInt().toString()
                    }
                }
            isLoadingSpecs = false
        } else {
            isLoadingSpecs = false
        }
    }

    val idx = selectedIndex.coerceIn(0, scoresByPlayer.lastIndex.coerceAtLeast(0))
    val scores = scoresByPlayer.getOrNull(idx).orEmpty()
    fun strokes(hole: Int): Int? = scores[hole]?.toIntOrNull()?.takeIf { it > 0 }
    val front9 = (1..9).mapNotNull { strokes(it) }.sum()
    val back9 = if (roundHoles == 18) (10..18).mapNotNull { strokes(it) }.sum() else 0
    val tallied = front9 + back9
    val overrideTotal = totalOverride.getOrNull(idx)?.toIntOrNull()?.takeIf { it > 0 }
    val total = overrideTotal ?: tallied
    val canSave = (1..roundHoles).any { strokes(it) != null } || overrideTotal != null ||
        ratingText.isNotBlank() || slopeText.isNotBlank()

    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Enter Scores",
                onBack = onBack,
                actions = {
                    if (canSave) {
                        TextButton(
                            onClick = {
                                val holes = (1..roundHoles).map { hole ->
                                    ScorecardHole(
                                        hole = hole,
                                        par = holePars[hole],
                                        score = strokes(hole),
                                        handicap = holeHandicaps[hole],
                                    )
                                }
                                onSave(
                                    playerName,
                                    holes,
                                    front9,
                                    back9,
                                    total,
                                    ratingText.toDoubleOrNull(),
                                    slopeText.toDoubleOrNull(),
                                    golferKey,
                                )
                            },
                            enabled = !isSaving,
                        ) {
                            Text(if (isSaving) "Saving…" else "Save", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!isTeamFormat && yesPlayers.size > 1) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    yesPlayers.forEachIndexed { i, invite ->
                        FilterChip(
                            selected = i == selectedIndex,
                            onClick = { selectedIndex = i },
                            label = { Text(invite.name.split(" ").first()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LinksideColors.Accent,
                                selectedLabelColor = LinksideColors.OnGold,
                            ),
                        )
                    }
                }
            } else {
                Text(playerName, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            }

            if (isLoadingSpecs) {
                CircularProgressIndicator(color = LinksideColors.Accent, modifier = Modifier.size(22.dp))
            }
            guidance?.takeIf { courseCandidates.isNotEmpty() || teeCandidates.isNotEmpty() }?.let {
                Text(it, color = LinksideColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            if (courseCandidates.isNotEmpty()) {
                Text("Which course?", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                courseCandidates.forEach { candidate ->
                    CandidateRow(candidate.label) {
                        scope.launch {
                            val tees = runCatching { repository.fetchCourseTeeCandidates(candidate.id) }.getOrDefault(emptyList())
                            courseCandidates = emptyList()
                            if (tees.size == 1) {
                                runCatching { repository.selectCourseSpecs(teeTime.courseId, teeTime.courseName, tees[0].id) }
                                    .onSuccess { check ->
                                        check.specs?.let { specs ->
                                            holePars = specs.holes.mapNotNull { h -> h.par?.let { h.hole to it } }.toMap()
                                            if (ratingText.isEmpty() && specs.courseRating != null) ratingText = specs.courseRating.toString()
                                            if (slopeText.isEmpty() && specs.courseSlope != null) slopeText = specs.courseSlope.toInt().toString()
                                        }
                                    }
                            } else {
                                teeCandidates = tees
                            }
                        }
                    }
                }
            }
            if (teeCandidates.isNotEmpty()) {
                Text("Which tees?", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                teeCandidates.forEach { candidate ->
                    CandidateRow(candidate.label) {
                        scope.launch {
                            runCatching { repository.selectCourseSpecs(teeTime.courseId, teeTime.courseName, candidate.id) }
                                .onSuccess { check ->
                                    teeCandidates = emptyList()
                                    check.specs?.let { specs ->
                                        holePars = specs.holes.mapNotNull { h -> h.par?.let { h.hole to it } }.toMap()
                                        if (ratingText.isEmpty() && specs.courseRating != null) ratingText = specs.courseRating.toString()
                                        if (slopeText.isEmpty() && specs.courseSlope != null) slopeText = specs.courseSlope.toInt().toString()
                                    }
                                }
                        }
                    }
                }
            }
            SecondaryButton(
                title = if (isScanningSpecs) "Scanning pars…" else "Scan card for pars",
                onClick = {
                    if (user.hasTier(Tier.Silver)) specsPicker.launch("image/*") else showUpsell = true
                },
                enabled = !isScanningSpecs,
            )

            HoleNine("FRONT 9", 1..9, scores, holePars) { hole, value ->
                val maps = scoresByPlayer.toMutableList()
                if (maps.indices.contains(idx)) {
                    maps[idx] = maps[idx].toMutableMap().also { it[hole] = value.filter(Char::isDigit).take(2) }
                    scoresByPlayer = maps
                }
            }
            if (roundHoles == 18) {
                HoleNine("BACK 9", 10..18, scores, holePars) { hole, value ->
                    val maps = scoresByPlayer.toMutableList()
                    if (maps.indices.contains(idx)) {
                        maps[idx] = maps[idx].toMutableMap().also { it[hole] = value.filter(Char::isDigit).take(2) }
                        scoresByPlayer = maps
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ScoreChip("F9", front9)
                if (roundHoles == 18) ScoreChip("B9", back9)
                ScoreChip("Tot", total)
            }

            OutlinedTextField(
                value = totalOverride.getOrNull(idx).orEmpty(),
                onValueChange = { next ->
                    totalOverride = totalOverride.toMutableList().also {
                        if (it.indices.contains(idx)) it[idx] = next.filter(Char::isDigit).take(3)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Total override (optional)") },
                placeholder = { Text("Use hole-by-hole total") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = { ratingText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Course rating") },
                    placeholder = { Text("71.4") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = slopeText,
                    onValueChange = { slopeText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Slope") },
                    placeholder = { Text("125") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }

            PrimaryButton(
                title = if (isSaving) "Saving…" else "Save $playerName",
                enabled = canSave && !isSaving,
                onClick = {
                    val holes = (1..roundHoles).map { hole ->
                        ScorecardHole(hole, holePars[hole], strokes(hole), holeHandicaps[hole])
                    }
                    onSave(
                        playerName,
                        holes,
                        front9,
                        back9,
                        total,
                        ratingText.toDoubleOrNull(),
                        slopeText.toDoubleOrNull(),
                        golferKey,
                    )
                },
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HoleNine(
    title: String,
    holes: IntRange,
    scores: Map<Int, String>,
    pars: Map<Int, Int>,
    onChange: (Int, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            holes.forEach { hole ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
                    Text("$hole", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
                    OutlinedTextField(
                        value = scores[hole].orEmpty(),
                        onValueChange = { onChange(hole, it) },
                        modifier = Modifier.height(52.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    pars[hole]?.let {
                        Text("p$it", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreChip(label: String, value: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(LinksideColors.Card)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextSecondary)
        Text("$value", fontWeight = FontWeight.Bold, color = LinksideColors.TextPrimary)
    }
}

@Composable
private fun CandidateRow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LinksideColors.Card)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Text(label, color = LinksideColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
