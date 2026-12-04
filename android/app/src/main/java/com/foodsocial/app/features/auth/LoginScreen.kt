package com.foodsocial.app.features.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foodsocial.app.R
import com.foodsocial.app.core.designsystem.CookMateArtwork
import com.foodsocial.app.core.designsystem.CookMateLogo
import com.foodsocial.app.core.designsystem.CookMateWordmark
import com.foodsocial.app.ui.theme.LoginCream
import com.foodsocial.app.ui.theme.LoginForestGreen
import com.foodsocial.app.ui.theme.LoginInk

/**
 * Màn Đăng nhập Google thực tế (Firebase Auth + Credential Manager),
 * đã bỏ hoàn toàn hộp thoại đăng nhập mô phỏng.
 */
@Composable
fun LoginScreen(
    onGoogleLoginClick: () -> Unit,
    onGuestClick: () -> Unit,
    isSigningIn: Boolean = false,
) {
    Surface(color = LoginCream, contentColor = LoginInk, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 28.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            ) {
                CookMateLogo(Modifier.size(124.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "Chào mừng bạn đến với",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                        ),
                        textAlign = TextAlign.Center,
                    )
                    CookMateWordmark()
                }
                Text(
                    "Đăng nhập bằng tài khoản Google để đồng bộ công thức, tủ lạnh thông minh và thông báo.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onGoogleLoginClick,
                    enabled = !isSigningIn,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LoginForestGreen,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        CookMateArtwork(R.drawable.google_mark, Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(if (isSigningIn) "Đang đăng nhập..." else "Tiếp tục với Google")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("hoặc", Modifier.padding(horizontal = 12.dp))
                    HorizontalDivider(Modifier.weight(1f))
                }
                TextButton(
                    onClick = onGuestClick,
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.textButtonColors(contentColor = LoginForestGreen),
                ) { Text("Khám phá ở chế độ khách") }
            }
        }
    }
}
