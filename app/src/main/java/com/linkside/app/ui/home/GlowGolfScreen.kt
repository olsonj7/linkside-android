package com.linkside.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.data.repository.LinksideRepository
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import kotlinx.coroutines.launch

/** Nighttime golf waitlist — mirrors iOS GlowGolfView and the marketing site. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlowGolfScreen(
    repository: LinksideRepository,
    defaultEmail: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by remember { mutableStateOf(defaultEmail.orEmpty()) }
    var region by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val canSubmit = PhoneUtils.isValidEmail(email.trim()) && !isSubmitting

    Scaffold(
        modifier = modifier,
        containerColor = LinksideColors.Primary,
        topBar = { LinksideTopAppBar(title = "Glow Golf", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "🌙 GLOW GOLF · COMING SOON",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.Gold,
                )
                Text(
                    "Golf, after dark.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextPrimary,
                )
                Text(
                    "Glow Golf turns the course into a nighttime experience — glowing balls, lit flags and targets, and a party atmosphere. A whole new way to play with your crew when the sun goes down.",
                    color = LinksideColors.TextSecondary,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "THE EXPERIENCE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextSecondary,
                )
                ExperienceCard("🟢", "Glowing gear", "Light-up balls, targets and flags so the whole course comes alive at night.")
                ExperienceCard("🎶", "Party atmosphere", "Music, lights and a laid-back format — golf that feels like a night out.")
                ExperienceCard("👥", "Groups & events", "Great for parties, fundraisers, corporate nights and league socials.")
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "GET ON THE LIST",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextSecondary,
                )
                if (submitted) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.Success)
                        Text(
                            "You're on the list! We'll invite you to the first Glow Golf events.",
                            color = LinksideColors.TextPrimary,
                        )
                    }
                } else {
                    Text(
                        "We're lining up the first Glow Golf events. Leave your email and area and we'll invite you.",
                        color = LinksideColors.TextSecondary,
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("you@email.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    )
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ZIP / region") },
                        singleLine = true,
                    )
                    errorMessage?.let {
                        Text(it, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
                    }
                    PrimaryButton(
                        title = if (isSubmitting) "Sending…" else "Keep me posted",
                        enabled = canSubmit,
                        onClick = {
                            isSubmitting = true
                            errorMessage = null
                            scope.launch {
                                try {
                                    repository.joinWaitlist(email.trim(), region.trim())
                                    submitted = true
                                } catch (e: Exception) {
                                    errorMessage = e.message ?: "Couldn't sign you up right now. Please try again."
                                }
                                isSubmitting = false
                            }
                        },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ExperienceCard(emoji: String, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.Muted, RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
        }
    }
}
