package com.linkside.app.ui.tournaments

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.linkside.app.data.model.Tournament
import com.linkside.app.data.model.TournamentSponsor
import com.linkside.app.data.model.UpsertTournamentSponsorRequest
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.share.copyTextToClipboard
import com.linkside.app.ui.theme.LinksideColors
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSponsorsScreen(
    tournament: Tournament,
    sponsors: List<TournamentSponsor>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onCreate: (UpsertTournamentSponsorRequest, onDone: (TournamentSponsor) -> Unit) -> Unit,
    onUpdate: (sponsorId: String, UpsertTournamentSponsorRequest, onDone: (TournamentSponsor) -> Unit) -> Unit,
    onDelete: (TournamentSponsor) -> Unit,
    onGenerateLink: (TournamentSponsor, onUrl: (String) -> Unit) -> Unit,
    onOpenSms: (phone: String, body: String) -> Unit,
) {
    var editing by remember { mutableStateOf<TournamentSponsor?>(null) }
    var adding by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Manage Sponsors",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { adding = true; editing = null }) {
                        Icon(Icons.Default.Add, contentDescription = "Add sponsor", tint = LinksideColors.AccentLabel)
                    }
                },
            )
        },
    ) { padding ->
        if (adding || editing != null) {
            SponsorEditor(
                tournament = tournament,
                sponsor = editing,
                isSaving = isSaving,
                errorMessage = errorMessage,
                modifier = Modifier.padding(padding),
                onCancel = { adding = false; editing = null },
                onSave = { body ->
                    val existing = editing
                    if (existing == null) {
                        onCreate(body) { adding = false }
                    } else {
                        onUpdate(existing.id, body) { editing = null }
                    }
                },
                onGenerateLink = { current, onUrl ->
                    if (current != null) onGenerateLink(current, onUrl)
                },
                onOpenSms = onOpenSms,
            )
        } else if (sponsors.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = LinksideColors.TextSecondary)
                Text("No Sponsors Yet", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, modifier = Modifier.padding(top = 12.dp))
                TextButton(onClick = { adding = true }) { Text("Add First Sponsor") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    item { Text(errorMessage, color = LinksideColors.Danger) }
                }
                items(sponsors, key = { it.id }) { sponsor ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .clickable { editing = sponsor; adding = false }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (!sponsor.logoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = sponsor.logoUrl,
                                contentDescription = sponsor.companyName,
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sponsor.companyName, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                            Text(
                                listOfNotNull(
                                    sponsor.formattedAmount,
                                    if (sponsor.isPaid) "Paid" else if (!sponsor.paymentLink.isNullOrBlank()) "Link Sent" else null,
                                ).joinToString(" · ").ifBlank { "Tap to edit" },
                                style = MaterialTheme.typography.bodySmall,
                                color = LinksideColors.TextSecondary,
                            )
                        }
                        IconButton(onClick = { onDelete(sponsor) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = LinksideColors.Danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SponsorEditor(
    tournament: Tournament,
    sponsor: TournamentSponsor?,
    isSaving: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
    onSave: (UpsertTournamentSponsorRequest) -> Unit,
    onGenerateLink: (TournamentSponsor?, onUrl: (String) -> Unit) -> Unit,
    onOpenSms: (phone: String, body: String) -> Unit,
) {
    val context = LocalContext.current
    var companyName by remember(sponsor?.id) { mutableStateOf(sponsor?.companyName.orEmpty()) }
    var companyAddress by remember(sponsor?.id) { mutableStateOf(sponsor?.companyAddress.orEmpty()) }
    var contactName by remember(sponsor?.id) { mutableStateOf(sponsor?.contactName.orEmpty()) }
    var contactEmail by remember(sponsor?.id) { mutableStateOf(sponsor?.contactEmail.orEmpty()) }
    var contactPhone by remember(sponsor?.id) { mutableStateOf(sponsor?.contactPhone.orEmpty()) }
    var amount by remember(sponsor?.id) { mutableStateOf(sponsor?.amountSponsored?.takeIf { it > 0 }?.let { String.format("%.2f", it) }.orEmpty()) }
    var logoBase64 by remember(sponsor?.id) { mutableStateOf<String?>(null) }
    var paymentLink by remember(sponsor?.id) { mutableStateOf(sponsor?.paymentLink) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        logoBase64 = jpegBase64(context, uri)
    }
    val canSave = companyName.trim().isNotEmpty() && !isSaving
    val hasAmount = (amount.toDoubleOrNull() ?: 0.0) > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(if (sponsor == null) "Add Sponsor" else "Edit Sponsor", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        OutlinedTextField(value = companyName, onValueChange = { companyName = it }, label = { Text("Company Name*") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = companyAddress, onValueChange = { companyAddress = it }, label = { Text("Company Address") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Contact Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = contactEmail, onValueChange = { contactEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = contactPhone,
            onValueChange = { contactPhone = it },
            label = { Text("Cell Phone") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text("Sponsorship Amount") },
            prefix = { Text("$") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = { picker.launch("image/*") }) { Text(if (logoBase64 != null) "Change Logo" else "Choose from Photo Library") }
        if (!errorMessage.isNullOrBlank()) Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodySmall)
        val body = {
            UpsertTournamentSponsorRequest(
                companyName = companyName.trim(),
                contactName = contactName.trim().ifEmpty { null },
                contactEmail = contactEmail.trim().ifEmpty { null },
                contactPhone = contactPhone.trim().ifEmpty { null },
                companyAddress = companyAddress.trim().ifEmpty { null },
                amountSponsored = amount.toDoubleOrNull(),
                logoBase64 = logoBase64,
            )
        }
        if (sponsor != null && canSave && hasAmount) {
            TextButton(
                onClick = {
                    onGenerateLink(sponsor) { url -> paymentLink = url }
                },
                enabled = !isSaving,
            ) { Text(if (paymentLink.isNullOrBlank()) "Generate Payment Link" else "Regenerate Payment Link") }
        }
        paymentLink?.takeIf { it.isNotBlank() }?.let { link ->
            Text(link, style = MaterialTheme.typography.bodySmall, color = LinksideColors.AccentLabel)
            Row {
                TextButton(onClick = { copyTextToClipboard(context, "Payment link", link) }) { Text("Copy Link") }
                if (contactPhone.isNotBlank()) {
                    TextButton(onClick = {
                        val name = contactName.ifBlank { "there" }
                        onOpenSms(contactPhone, "Hi $name, thank you so much for sponsoring ${tournament.name}! You can complete your sponsorship payment here: $link")
                    }) { Text("Text Thanks") }
                }
            }
        }
        PrimaryButton(title = if (isSaving) "Saving…" else "Save", onClick = { onSave(body()) }, enabled = canSave)
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

private fun jpegBase64(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return null
        val scaled = if (bitmap.width > 1200) {
            val ratio = 1200f / bitmap.width
            Bitmap.createScaledBitmap(bitmap, 1200, (bitmap.height * ratio).toInt(), true)
        } else {
            bitmap
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}
