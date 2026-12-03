package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.foodsocial.app.data.local.ingredientArtwork

@Composable
internal fun IngredientThumbnail(
    name: String,
    modifier: Modifier = Modifier,
    catalogId: Int? = null,
    id: String? = null,
    placeholder: (@Composable () -> Unit)? = null,
) {
    val artwork = ingredientArtwork(name, catalogId, id)
    if (artwork == null) {
        placeholder?.invoke()
        return
    }
    Image(
        painterResource(artwork),
        contentDescription = null,
        modifier = modifier.clip(MaterialTheme.shapes.small),
        contentScale = ContentScale.Fit,
    )
}
