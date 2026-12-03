package com.foodsocial.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp

@Composable
internal fun cookMateAiBackground(): Brush {
    val colors = MaterialTheme.colorScheme
    return Brush.verticalGradient(listOf(
        colors.surface,
        lerp(colors.surface, colors.primaryContainer, 0.60f),
        lerp(colors.surface, colors.secondaryContainer, 0.35f),
    ))
}
