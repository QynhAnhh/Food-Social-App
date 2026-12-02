package com.foodsocial.app.features.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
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

@Composable
fun LoginScreen(
    onGoogleLoginClick: () -> Unit,
    onReturningSampleClick: () -> Unit,
    onGuestClick: () -> Unit,
) {
    var showGooglePreview by rememberSaveable { mutableStateOf(false) }
    Surface(color = LoginCream, contentColor = LoginInk, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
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
                    "Đăng nhập để thiết lập hồ sơ và lưu món yêu thích trong phiên mẫu của bạn.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { showGooglePreview = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LoginForestGreen,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                ) {
                    CookMateArtwork(R.drawable.google_mark, Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Tiếp tục với Google")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("hoặc", Modifier.padding(horizontal = 12.dp))
                    HorizontalDivider(Modifier.weight(1f))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TextButton(
                        onClick = onGuestClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = LoginForestGreen),
                    ) { Text("Dùng thử không cần tài khoản") }
                    Text(
                        "Chế độ mô phỏng · Dữ liệu cục bộ",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
    if (showGooglePreview) {
        AlertDialog(
            onDismissRequest = { showGooglePreview = false },
            title = { Text("Đăng nhập Google · Mô phỏng") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chọn trạng thái tài khoản để thử luồng đăng nhập.")
                    OutlinedButton(
                        onClick = {
                            showGooglePreview = false
                            onReturningSampleClick()
                        },
                        shape = MaterialTheme.shapes.small,
                    ) { Text("Tài khoản đã có hồ sơ") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showGooglePreview = false
                    onGoogleLoginClick()
                }) { Text("Tài khoản mới") }
            },
            dismissButton = { TextButton(onClick = { showGooglePreview = false }) { Text("Hủy") } },
        )
    }
}
