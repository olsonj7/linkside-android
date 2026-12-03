package com.linkside.app.ui.admin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.linkside.app.data.model.SimulatorBooking
import com.linkside.app.data.model.canSubmitDeliveryHandoff
import com.linkside.app.ui.components.PrimaryButton
import com.linkside.app.ui.theme.LinksideColors
import java.io.ByteArrayOutputStream

private val RESPONSIBILITIES = listOf(
    "Keep the equipment dry and clear of food and drinks.",
    "Only Linkside staff move or adjust the simulator and enclosure.",
    "Report any damage or problems to your Linkside host right away.",
    "You're responsible for documented damage during your event — the card on file may be charged per the rental agreement you signed.",
    "Keep walkways and power cables clear for guest safety.",
    "Leave the setup in place; Linkside handles teardown.",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryHandoffSheet(
    booking: SimulatorBooking,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (signatureDataUrl: String, signedName: String) -> Unit,
) {
    var conditionConfirmed by remember { mutableStateOf(false) }
    var initials by remember { mutableStateOf("") }
    var signerName by remember {
        mutableStateOf("${booking.firstName} ${booking.lastName}".trim())
    }
    var strokes by remember { mutableStateOf(listOf<List<Offset>>()) }
    var currentStroke by remember { mutableStateOf(listOf<Offset>()) }
    var padSize by remember { mutableStateOf(Size.Zero) }
    val density = LocalDensity.current

    val canSubmit = canSubmitDeliveryHandoff(
        conditionConfirmed = conditionConfirmed,
        signerName = signerName,
        strokeCount = strokes.size,
        submitting = isSubmitting,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = LinksideColors.Primary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Delivery handoff",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LinksideColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Text("Close", color = LinksideColors.AccentLabel, fontWeight = FontWeight.SemiBold)
                }
            }

            HandoffCard("Equipment responsibility") {
                RESPONSIBILITIES.forEach { line ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(bottom = 6.dp),
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LinksideColors.Success)
                        Text(line, style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextSecondary)
                    }
                }
            }

            HandoffCard("Condition check") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "I've inspected the setup, it was delivered in good working condition, and I accept responsibility as described above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LinksideColors.TextPrimary,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    Switch(
                        checked = conditionConfirmed,
                        onCheckedChange = { conditionConfirmed = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LinksideColors.OnGold,
                            checkedTrackColor = LinksideColors.Accent,
                        ),
                    )
                }
                Field("Your initials (optional)", initials) { initials = it }
            }

            HandoffCard("Signature") {
                Field("Your full name", signerName) { signerName = it }
                Text("Sign below", style = MaterialTheme.typography.bodySmall, color = LinksideColors.TextTertiary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(10.dp))
                        .onSizeChanged { size: IntSize -> padSize = size.toSize() }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset -> currentStroke = listOf(offset) },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes = strokes + listOf(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    if (currentStroke.isNotEmpty()) {
                                        strokes = strokes + listOf(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                            )
                        },
                ) {
                    val all = if (currentStroke.isEmpty()) strokes else strokes + listOf(currentStroke)
                    Canvas(Modifier.fillMaxSize()) {
                        all.forEach { stroke ->
                            if (stroke.size < 2) return@forEach
                            val path = Path().apply {
                                moveTo(stroke.first().x, stroke.first().y)
                                stroke.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path,
                                color = Color.Black,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                    }
                }
                Text(
                    "Clear",
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.AccentLabel,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.clickable {
                        strokes = emptyList()
                        currentStroke = emptyList()
                    },
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(errorMessage, color = LinksideColors.Danger, style = MaterialTheme.typography.bodyMedium)
            }

            PrimaryButton(
                title = if (isSubmitting) "Saving…" else "Save signature",
                enabled = canSubmit,
                onClick = {
                    val dataUrl = renderSignatureDataUrl(strokes, padSize, density.density)
                    if (dataUrl == null) return@PrimaryButton
                    val trimmed = signerName.trim()
                    val init = initials.trim()
                    val name = if (init.isEmpty()) trimmed else "$trimmed ($init)"
                    onSubmit(dataUrl, name)
                },
            )
        }
    }
}

@Composable
private fun HandoffCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextPrimary)
        content()
    }
}

@Composable
private fun Field(placeholder: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = LinksideColors.TextTertiary) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = LinksideColors.Muted,
            unfocusedContainerColor = LinksideColors.Muted,
            focusedBorderColor = LinksideColors.CardBorder,
            unfocusedBorderColor = LinksideColors.CardBorder,
            focusedTextColor = LinksideColors.TextPrimary,
            unfocusedTextColor = LinksideColors.TextPrimary,
        ),
    )
}

internal fun renderSignatureDataUrl(strokes: List<List<Offset>>, size: Size, density: Float): String? {
    if (size.width <= 1f || size.height <= 1f || strokes.isEmpty()) return null
    val w = size.width.toInt().coerceAtLeast(1)
    val h = size.height.toInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply {
        color = android.graphics.Color.BLACK
        strokeWidth = 2.5f * density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    strokes.forEach { stroke ->
        if (stroke.size < 2) return@forEach
        val path = android.graphics.Path()
        path.moveTo(stroke.first().x, stroke.first().y)
        stroke.drop(1).forEach { path.lineTo(it.x, it.y) }
        canvas.drawPath(path, paint)
    }
    val out = ByteArrayOutputStream()
    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) return null
    return "data:image/png;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}
