package com.foodsocial.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight

private val base = Typography()
private val cookMateType = base.copy(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun CookMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CookMateColors,
        typography = cookMateType,
        shapes = CookMateShapes,
        content = content,
    )
}
