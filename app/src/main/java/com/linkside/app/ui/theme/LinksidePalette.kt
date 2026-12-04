package com.linkside.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Brand tokens aligned with iOS `Theme.swift` and Theme* colorsets. */
data class LinksidePalette(
    val background: Color,
    val card: Color,
    val muted: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentLabel: Color,
    val accentChipBackground: Color,
    val goldenBg: Color,
    val goldenText: Color,
    val gold: Color,
    val danger: Color,
    val terracotta: Color,
    val success: Color,
    val successLabel: Color,
    val optedInGreen: Color,
    val maybe: Color,
    val cardBorder: Color,
    val onGold: Color,
    val rainBlue: Color = Color(0xFF60A5FA),
) {
    /** Tournament console lime — iOS `Theme.fairwayLime`. */
    val fairwayLime: Color get() = accent

    /** Tournament trophy gold — iOS `Theme.tournamentGold`. */
    val tournamentGold: Color get() = gold
}

val LinksideDark = LinksidePalette(
    // iOS ThemeBackground / ThemeCard / ThemeMuted dark appearances (develop tip)
    background = Color(0xFF0B0F0D),
    card = Color(0xFF121815),
    muted = Color(0xFF0E1512),
    textPrimary = Color(0xFFE8F0EC),
    textSecondary = Color(0xFF8A9A92),
    textTertiary = Color(0xFF5C6B64),
    accent = Color(0xFF83CA9F),
    accentLabel = Color(0xFF83CA9F),
    accentChipBackground = Color(0x3883CA9F),
    goldenBg = Color(0xFF3A2E15),
    goldenText = Color(0xFFE0B050),
    gold = Color(0xFFF59E0B),
    danger = Color(0xFFFF5A5F),
    terracotta = Color(0xFFC07050),
    success = Color(0xFF34D399),
    successLabel = Color(0xFF34D399),
    optedInGreen = Color(0xFF4DB880),
    maybe = Color(0xFFF0C84A),
    cardBorder = Color(0xFF232F29),
    onGold = Color(0xFF0A1F16),
)

val LinksideLight = LinksidePalette(
    background = Color(0xFFF2F5F3),
    card = Color(0xFFFFFFFF),
    muted = Color(0xFFE0E7E2),
    textPrimary = Color(0xFF24313A),
    textSecondary = Color(0xFF3A6050),
    textTertiary = Color(0xFF567567),
    accent = Color(0xFF83CA9F),
    accentLabel = Color(0xFF0A7A42),
    accentChipBackground = Color(0x4283CA9F),
    goldenBg = Color(0xFFF3D4A3),
    goldenText = Color(0xFF8B6F39),
    gold = Color(0xFFF59E0B),
    danger = Color(0xFFFF5A5F),
    terracotta = Color(0xFFC07050),
    success = Color(0xFF34D399),
    successLabel = Color(0xFF166534),
    optedInGreen = Color(0xFF0D6644),
    maybe = Color(0xFFD4A017),
    cardBorder = Color(0xFFD1DDD6),
    onGold = Color(0xFF0A1F16),
)

val LocalLinksidePalette = staticCompositionLocalOf { LinksideDark }

@Composable
fun ProvideLinksidePalette(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLinksidePalette provides if (darkTheme) LinksideDark else LinksideLight,
        content = content,
    )
}

@Composable
fun linksidePalette(): LinksidePalette = LocalLinksidePalette.current
