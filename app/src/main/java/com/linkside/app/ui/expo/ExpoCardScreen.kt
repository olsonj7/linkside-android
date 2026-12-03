package com.linkside.app.ui.expo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkside.app.LinksideApplication
import com.linkside.app.data.model.EXPO_INVITES_NEEDED
import com.linkside.app.data.model.expoFriendsStillNeeded
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import com.linkside.app.viewmodel.ExpoViewModel

@Composable
fun ExpoCardScreen(
    eventId: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpoViewModel = viewModel(
        key = eventId,
        factory = ExpoViewModel.Factory(
            (LocalContext.current.applicationContext as LinksideApplication).linksideRepository,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(eventId) { viewModel.join(eventId) }
    BackHandler(onBack = onDismiss)

    val status = state.status
    val inviteCount = status?.inviteCount ?: 0
    val remaining = expoFriendsStillNeeded(inviteCount)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LinksideColors.Primary)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            IconButton(onClick = onDismiss, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = LinksideColors.TextSecondary)
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("🎰", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "You're in!",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = LinksideColors.Accent,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Show this card at the Linkside booth\nto spin the prize wheel.",
                style = MaterialTheme.typography.bodyMedium,
                color = LinksideColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(28.dp))

            val token = status?.spinToken
            when {
                !token.isNullOrBlank() -> {
                    Text(
                        text = "YOUR SPIN TOKEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = LinksideColors.TextSecondary,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = token,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = LinksideColors.Accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(LinksideColors.Card)
                            .border(1.dp, LinksideColors.Accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 28.dp, vertical = 16.dp),
                    )
                    if (status.spinUsed == true) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = LinksideColors.TextSecondary)
                            Text(
                                "Token already used",
                                fontWeight = FontWeight.SemiBold,
                                color = LinksideColors.TextSecondary,
                            )
                        }
                    }
                }
                status?.qualified == true -> {
                    PrimaryButton(
                        title = if (state.isLoading) "Generating…" else "Get My Spin Token",
                        onClick = { viewModel.claimSpinToken() },
                        enabled = !state.isLoading,
                    )
                }
                else -> {
                    Text(
                        text = "Invite $remaining more friend${if (remaining == 1) "" else "s"} to qualify",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = LinksideColors.TextPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(EXPO_INVITES_NEEDED) { index ->
                            val filled = index < inviteCount
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (filled) LinksideColors.Accent else LinksideColors.Card)
                                    .border(1.dp, LinksideColors.Accent.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (filled) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = LinksideColors.Primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Create a tee time and invite 3 friends via the app to earn your spin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }

            if (!state.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = state.errorMessage.orEmpty(),
                    color = LinksideColors.Danger,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
