package com.foodsocial.app.features.utilities

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
internal fun UtilitiesScreen(onShopping: () -> Unit, onNewIngredient: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Nguyên liệu", style = MaterialTheme.typography.headlineSmall)
        UtilityCard("Danh sách mua sắm", "Quản lý nguyên liệu cần mua.", Icons.Rounded.ShoppingCart, onShopping)
        UtilityCard("Thêm nguyên liệu mới", "Bổ sung nguyên liệu chưa có trong hệ thống.",
            Icons.Rounded.AddCircle, onNewIngredient)
    }
}

@Composable
private fun UtilityCard(title: String, description: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        ListItem(
            headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
            supportingContent = { Text(description) },
            leadingContent = { Icon(icon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        )
    }
}
