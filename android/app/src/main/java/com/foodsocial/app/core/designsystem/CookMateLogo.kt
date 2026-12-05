package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.foodsocial.app.R
import com.foodsocial.app.ui.theme.LoginBrandRed
import com.foodsocial.app.ui.theme.LoginCream

@Composable
internal fun CookMateLogo(modifier: Modifier = Modifier, badge: Boolean = false) {
    if (badge) {
        Surface(modifier = modifier, shape = CircleShape, color = LoginCream) {
            Box { CookMateArtwork(R.drawable.login_pot, Modifier.fillMaxSize()) }
        }
    } else {
        CookMateArtwork(R.drawable.login_pot, modifier)
    }
}

@Composable
internal fun CookMateWordmark() {
    Text(
        "COOKMATE",
        color = LoginBrandRed,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
    )
}
