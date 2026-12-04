package com.linkside.app.ui.simulators

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.linkside.app.data.model.SimulatorMoney
import com.linkside.app.data.model.SimulatorPackage
import com.linkside.app.data.model.formatFeet
import com.linkside.app.ui.theme.LinksideColors

@Composable
fun SimulatorImage(
    url: String?,
    modifier: Modifier = Modifier.fillMaxWidth(),
    height: Dp = 150.dp,
    cornerRadius: Dp = 12.dp,
) {
    Box(
        modifier = modifier.height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(LinksideColors.Muted)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        if (!url.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = LinksideColors.AccentLabel,
                        )
                    }
                },
                error = { SimulatorImagePlaceholder() },
            )
        } else {
            SimulatorImagePlaceholder()
        }
    }
}

@Composable
private fun SimulatorImagePlaceholder() {
    Icon(
        Icons.Default.Photo,
        contentDescription = null,
        tint = LinksideColors.TextTertiary,
        modifier = Modifier.size(28.dp),
    )
}

@Composable
fun SimulatorSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LinksideColors.Card)
            .border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = LinksideColors.TextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
fun SimulatorField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    singleLine: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = LinksideColors.TextTertiary) },
        singleLine = singleLine,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
        ),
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

@Composable
fun SimulatorChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) LinksideColors.Accent else LinksideColors.Muted
    val fg = if (selected) LinksideColors.OnGold else LinksideColors.TextPrimary
    Text(
        text = label,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(
                if (selected) Modifier else Modifier.border(1.dp, LinksideColors.CardBorder, RoundedCornerShape(50)),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = fg,
    )
}

@Composable
fun SimulatorPackageCard(
    pkg: SimulatorPackage,
    depositPercent: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val comingSoon = pkg.isComingSoon
    val popular = pkg.mostPopular && !comingSoon
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LinksideColors.Card)
            .border(
                width = if (popular) 1.5.dp else 1.dp,
                color = if (popular) LinksideColors.Accent else LinksideColors.CardBorder,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(enabled = !comingSoon, onClick = onClick)
            .padding(16.dp),
    ) {
        SimulatorImage(url = pkg.imageUrl, height = 150.dp)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pkg.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.TextPrimary,
            )
            if (popular) {
                Spacer(Modifier.width(8.dp))
                StatusPill("POPULAR", LinksideColors.OnGold, LinksideColors.Accent)
            }
            if (comingSoon) {
                Spacer(Modifier.width(8.dp))
                StatusPill("COMING SOON", LinksideColors.TextSecondary, LinksideColors.Muted)
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text("from", style = MaterialTheme.typography.labelSmall, color = LinksideColors.TextTertiary)
                Text(
                    SimulatorMoney.usd(pkg.basePriceCents),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = LinksideColors.AccentLabel,
                )
            }
        }
        if (pkg.subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(pkg.subtitle, style = MaterialTheme.typography.bodyMedium, color = LinksideColors.TextSecondary)
        }
        val w = pkg.minWidthFt
        val d = pkg.minDepthFt
        val h = pkg.minHeightFt
        if (w != null && d != null && h != null) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Straighten, contentDescription = null, tint = LinksideColors.TextTertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "${formatFeet(w)} × ${formatFeet(d)} × ${formatFeet(h)} ft space",
                    style = MaterialTheme.typography.labelMedium,
                    color = LinksideColors.TextTertiary,
                )
            }
        }
        val setting = listOfNotNull(
            if (pkg.indoorAllowed == true) "Indoor" else null,
            if (pkg.outdoorAllowed == true) "Outdoor" else null,
        ).joinToString(" + ")
        if (setting.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Home, contentDescription = null, tint = LinksideColors.TextTertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(setting, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextTertiary)
            }
        }
        val rec = pkg.recommendedFor.orEmpty()
        if (rec.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Best for: ${rec.take(4).joinToString(", ")}",
                style = MaterialTheme.typography.labelMedium,
                color = LinksideColors.TextSecondary,
            )
        }
        if (pkg.features.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            pkg.features.take(5).forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = LinksideColors.TextSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(feature, style = MaterialTheme.typography.labelMedium, color = LinksideColors.TextSecondary)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (comingSoon) {
            Text("Coming soon", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = LinksideColors.TextTertiary)
        } else {
            Text(
                "Book ${pkg.name.replace("Linkside ", "")}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = LinksideColors.AccentLabel,
            )
        }
    }
    if (comingSoon) {
        // Opacity is applied by the caller via Modifier if needed; card already greys copy.
    }
}

@Composable
fun StatusPill(text: String, fg: Color, bg: Color) {
    Text(
        text,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = fg,
    )
}

@Composable
fun SimulatorPriceLine(
    label: String,
    cents: Int,
    bold: Boolean = false,
    emphasize: Boolean = false,
) {
    val color = when {
        emphasize -> LinksideColors.AccentLabel
        bold -> LinksideColors.TextPrimary
        else -> LinksideColors.TextSecondary
    }
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color,
            modifier = Modifier.weight(1f),
        )
        val prefix = if (cents < 0) "−" else ""
        Text(
            prefix + SimulatorMoney.usd(kotlin.math.abs(cents), showCents = true),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold || emphasize) FontWeight.Bold else FontWeight.Normal,
            color = if (emphasize) LinksideColors.AccentLabel else LinksideColors.TextPrimary,
        )
    }
}
