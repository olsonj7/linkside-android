package com.linkside.app.ui.tournaments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.TournamentProduct
import com.linkside.app.ui.components.LinksideTopAppBar
import com.linkside.app.ui.theme.LinksideColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageProductsScreen(
    products: List<TournamentProduct>,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onAdd: (name: String, priceCents: Int, description: String?, isAddon: Boolean) -> Unit,
    onDelete: (TournamentProduct) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<TournamentProduct?>(null) }
    Scaffold(
        containerColor = LinksideColors.Primary,
        topBar = {
            LinksideTopAppBar(
                title = "Ticket Types & Products",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showAdd = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add product", tint = LinksideColors.AccentLabel)
                    }
                },
            )
        },
    ) { padding ->
        if (products.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = LinksideColors.TextSecondary)
                Text("No products yet.", fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary, modifier = Modifier.padding(top = 12.dp))
                Text(
                    "Add ticket types, sponsorship packages, or any fee players can select when joining.",
                    color = LinksideColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(products, key = { it.id }) { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(LinksideColors.Card)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(product.name, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
                            Text(
                                buildString {
                                    append(product.priceDisplay)
                                    if (product.resolvedIsAddon) append(" · Add-on")
                                },
                                color = LinksideColors.TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            product.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = LinksideColors.TextTertiary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { deleteTarget = product }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = LinksideColors.Danger)
                        }
                    }
                }
                if (!errorMessage.isNullOrBlank()) {
                    item { Text(errorMessage, color = LinksideColors.Danger) }
                }
            }
        }
    }
    if (showAdd) {
        AddProductDialog(
            isSaving = isSaving,
            onDismiss = { showAdd = false },
            onAdd = { name, cents, desc, addon ->
                onAdd(name, cents, desc, addon)
                showAdd = false
            },
        )
    }
    deleteTarget?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete ${product.name}?") },
            text = { Text("Players will no longer be able to select this product.") },
            confirmButton = {
                TextButton(onClick = { onDelete(product); deleteTarget = null }) {
                    Text("Delete", color = LinksideColors.Danger)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AddProductDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onAdd: (name: String, priceCents: Int, description: String?, isAddon: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isFree by remember { mutableStateOf(false) }
    var isAddon by remember { mutableStateOf(false) }
    val canSave = name.trim().isNotEmpty() && (isFree || price.isNotBlank()) && !isSaving
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product name") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Free (no payment required)", modifier = Modifier.weight(1f))
                    Switch(checked = isFree, onCheckedChange = { isFree = it })
                }
                if (!isFree) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Price") },
                        prefix = { Text("$") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("This is an add-on")
                        Text("e.g. mulligans, cart, dinner", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                    }
                    Switch(checked = isAddon, onCheckedChange = { isAddon = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    val cents = if (isFree) 0 else ((price.toDoubleOrNull() ?: 0.0) * 100).toInt()
                    onAdd(name.trim(), cents, description.trim().ifEmpty { null }, isAddon)
                },
            ) { Text(if (isSaving) "Adding…" else "Add Product") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
