package com.linkside.app.ui.theme

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Test

class LinksidePaletteParityTest {
    @Test
    fun darkTokensMatchIosTheme() {
        assertEquals(0xFF0A1F16.toInt(), LinksideDark.background.toArgb())
        assertEquals(0xFF122A20.toInt(), LinksideDark.card.toArgb())
        assertEquals(0xFF1A3A2C.toInt(), LinksideDark.muted.toArgb())
        assertEquals(0xFF8A9A92.toInt(), LinksideDark.textSecondary.toArgb())
        assertEquals(0xFF5C6B64.toInt(), LinksideDark.textTertiary.toArgb())
        assertEquals(0xFF83CA9F.toInt(), LinksideDark.accent.toArgb())
        assertEquals(0xFF83CA9F.toInt(), LinksideDark.accentLabel.toArgb())
        assertEquals(0xFFF59E0B.toInt(), LinksideDark.gold.toArgb())
        assertEquals(0xFF34D399.toInt(), LinksideDark.success.toArgb())
        assertEquals(0xFF60A5FA.toInt(), LinksideDark.rainBlue.toArgb())
        assertEquals(0xFF232F29.toInt(), LinksideDark.cardBorder.toArgb())
    }

    @Test
    fun lightTokensMatchIosTheme() {
        assertEquals(0xFF83CA9F.toInt(), LinksideLight.accent.toArgb())
        assertEquals(0xFF0A7A42.toInt(), LinksideLight.accentLabel.toArgb())
        assertEquals(0xFFF59E0B.toInt(), LinksideLight.gold.toArgb())
        assertEquals(0xFF3A6050.toInt(), LinksideLight.textSecondary.toArgb())
        assertEquals(0xFF34D399.toInt(), LinksideLight.success.toArgb())
        assertEquals(0xFFD1DDD6.toInt(), LinksideLight.cardBorder.toArgb())
    }
}
