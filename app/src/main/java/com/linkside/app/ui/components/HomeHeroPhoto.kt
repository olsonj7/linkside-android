package com.linkside.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linkside.app.R

/**
 * iOS `HomeHeaderPhoto` treatment: golf-course photo + dark gradient scrim.
 * Used on Home; pass the same backdrop anywhere iOS uses that header pattern.
 */
@Composable
fun HomeHeroPhotoBackdrop(
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(0x4D0B0F0D),
                spotColor = Color(0x4D0B0F0D),
            )
            .clip(shape),
    ) {
        Image(
            painter = painterResource(R.drawable.home_header_photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xE00E3526),
                            Color(0x8C0E3526),
                            Color(0xBF184D3B),
                        ),
                    ),
                ),
        )
        content()
    }
}
