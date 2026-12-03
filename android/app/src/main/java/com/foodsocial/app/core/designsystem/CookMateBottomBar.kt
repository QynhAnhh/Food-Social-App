package com.foodsocial.app.core.designsystem

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.foodsocial.app.navigation.AppDestination
import com.foodsocial.app.ui.theme.CookMateCircle

@Composable
internal fun CookMateBottomBar(
    current: AppDestination,
    onDestinationClick: (AppDestination) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(
        containerColor = colors.surface,
        tonalElevation = 0.dp,
    ) {
        AppDestination.bottomBarItems.forEach { destination ->
            val selected = destination == current
            val create = destination == AppDestination.Create
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationClick(destination) },
                alwaysShowLabel = true,
                icon = {
                    if (create) {
                        Surface(
                            modifier = Modifier.offset(y = (-4).dp).size(48.dp),
                            shape = CookMateCircle,
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, null, Modifier.size(24.dp))
                            }
                        }
                    } else {
                        val icon = when (destination) {
                            AppDestination.Home -> Icons.Rounded.Home
                            AppDestination.Fridge -> Icons.Rounded.Kitchen
                            AppDestination.Utilities -> Icons.Rounded.RestaurantMenu
                            else -> Icons.Rounded.Person
                        }
                        Icon(icon, null, Modifier.size(24.dp))
                    }
                },
                label = {
                    val labelStyle = MaterialTheme.typography.labelSmall
                    BasicText(
                        if (create) "Tạo món" else destination.title,
                        modifier = if (create) Modifier.offset(y = (-12).dp) else Modifier,
                        maxLines = 1,
                        softWrap = false,
                        style = labelStyle.copy(
                            color = LocalContentColor.current,
                            textAlign = TextAlign.Center,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 8.sp,
                            maxFontSize = labelStyle.fontSize,
                            stepSize = 0.25.sp,
                        ),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = if (create) colors.surface else colors.primaryContainer,
                    selectedIconColor = colors.primary,
                    selectedTextColor = colors.primary,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}
