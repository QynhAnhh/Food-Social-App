package com.foodsocial.app.features.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.*
import com.foodsocial.app.ui.theme.LoginCream
import com.foodsocial.app.ui.theme.LoginForestGreen
import com.foodsocial.app.ui.theme.LoginInk
import kotlinx.coroutines.delay

@Composable
internal fun SplashScreen(onReady: () -> Unit) {
    val finish by rememberUpdatedState(onReady)
    LaunchedEffect(Unit) {
        delay(900)
        finish()
    }

    Surface(color = LoginCream, contentColor = LoginInk, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CookMateLogo(Modifier.size(124.dp))
                CookMateWordmark()
                Text(
                    "Hãy biến nguyên liệu thành món ăn ngay nào",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            LinearProgressIndicator(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp).width(120.dp),
                color = LoginForestGreen,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
            )
        }
    }
}
