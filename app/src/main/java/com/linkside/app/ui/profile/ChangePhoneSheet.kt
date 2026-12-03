package com.linkside.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.linkside.app.data.api.PhoneUtils
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors

/** Two-step sheet: enter new phone → verify OTP → phone updated. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePhoneSheet(
    onDismiss: () -> Unit,
    onSendCode: (phone: String, onResult: (Boolean) -> Unit) -> Unit,
    onConfirm: (phone: String, code: String, onSuccess: () -> Unit) -> Unit,
    isConfirming: Boolean,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newPhone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }

    val normalized = PhoneUtils.normalizePhone(newPhone)
    val canSend = PhoneUtils.isValidPhone(newPhone) && !isSending
    val canConfirm = code.trim().length >= 4 && !isConfirming

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LinksideColors.Primary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "Change Phone Number",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = LinksideColors.TextPrimary,
            )
            if (!codeSent) {
                Text(
                    "Enter your new phone number. We'll send a 6-digit verification code.",
                    color = LinksideColors.TextSecondary,
                )
                OutlinedTextField(
                    value = newPhone,
                    onValueChange = { newPhone = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("+1 (555) 000-0000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                PrimaryButton(
                    title = if (isSending) "Sending…" else "Send Code",
                    enabled = canSend,
                    onClick = {
                        isSending = true
                        onSendCode(normalized) { sent ->
                            isSending = false
                            if (sent) codeSent = true
                        }
                    },
                )
            } else {
                Text(
                    "Enter the 6-digit code sent to ${normalized.ifEmpty { newPhone }}.",
                    color = LinksideColors.TextSecondary,
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.filter(Char::isDigit).take(6) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("000000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                PrimaryButton(
                    title = if (isConfirming) "Verifying…" else "Confirm",
                    enabled = canConfirm,
                    onClick = { onConfirm(normalized, code.trim(), onDismiss) },
                )
                TextButton(onClick = { codeSent = false; code = "" }) {
                    Text("Change number", color = LinksideColors.AccentLabel)
                }
            }
        }
    }
}
