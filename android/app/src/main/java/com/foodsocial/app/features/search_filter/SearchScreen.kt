package com.foodsocial.app.features.search_filter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.RecipeEmpty
import com.foodsocial.app.core.designsystem.RecipeGrid
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.domain.model.Recipe
import com.foodsocial.app.domain.model.searchableText
import com.foodsocial.app.features.profile.ProfileAvatar
import com.foodsocial.app.features.profile.SampleAvatar
import kotlinx.coroutines.delay

internal data class PublicCook(val nickname: String, val name: String, val avatar: SampleAvatar)

internal fun publicCooks(recipes: List<Recipe>): List<PublicCook> =
    recipes.map { it.author }.distinct().mapIndexed { index, name ->
        val nickname = searchableText(name).replace(Regex("[^a-z0-9]+"), "_").trim('_')
        PublicCook("${nickname}_${index + 1}", name, SampleAvatar.entries[index % SampleAvatar.entries.size])
    }

@Composable
internal fun PublicCookScreen(cook: PublicCook, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RecipeHeader("Hồ sơ công khai", onBack)
        ProfileAvatar(cook.avatar)
        Text(cook.name, style = MaterialTheme.typography.headlineSmall)
        Text("@${cook.nickname}")
    }
}

@Composable
internal fun SearchScreen(
    recipes: List<Recipe>,
    favorites: Set<String>,
    showFiltersInitially: Boolean,
    onBack: () -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
    onToggleFavorite: (Recipe) -> Unit,
    store: FilterStore,
    title: String = "Tìm kiếm",
    allergyKeys: Set<String> = emptySet(),
    allergyIds: Set<Int> = emptySet(),
    allergyNames: List<String> = emptyList(),
    canEditAllergies: Boolean = false,
    onEditAllergies: () -> Unit,
    cooks: List<PublicCook> = emptyList(),
    onOpenCook: ((PublicCook) -> Unit)? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var appliedQuery by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(if (showFiltersInitially) 1 else 0) }
    var selection by rememberSaveable { mutableStateOf(if (onOpenCook != null) store.initial() else FilterSelection()) }
    val filters = selection.resolve(store.presets)
    var showFilters by rememberSaveable { mutableStateOf(showFiltersInitially) }
    val focus = LocalFocusManager.current
    val hasUsers = onOpenCook != null
    val showRecipes = !hasUsers || tab != 2
    val target = searchableText(appliedQuery)
    LaunchedEffect(query) {
        if (query.isNotBlank()) delay(250)
        appliedQuery = query.trim()
    }
    val results = remember(recipes, filters, appliedQuery, allergyKeys, allergyIds, showRecipes) {
        if (showRecipes) filterRecipes(recipes, appliedQuery, filters, allergyKeys, allergyIds) else emptyList()
    }
    val users = remember(cooks, target, hasUsers, tab) {
        if (!hasUsers || tab == 1 || target.isEmpty()) emptyList()
        else cooks.filter { searchableText(it.name).contains(target) || it.nickname.contains(target.removePrefix("@")) }
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            RecipeHeader(title, onBack)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    query, { query = it }, Modifier.weight(1f),
                    label = { Text(if (hasUsers) "Tên món hoặc người dùng" else "Tên món hoặc nguyên liệu") },
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                    trailingIcon = {
                        if (query.isNotEmpty()) TextButton(onClick = { query = "" }) { Text("Xóa") }
                    },
                )
                if (showRecipes) TextButton(onClick = {
                    focus.clearFocus()
                    showFilters = true
                }) { Text("Lọc") }
            }
        }
        if (showRecipes && filters.usesBrowse(allergyKeys.isNotEmpty() || allergyIds.isNotEmpty()) && query.isNotBlank()) {
            Text("Bộ lọc công thức tìm theo tên món", Modifier.padding(horizontal = 12.dp),
                style = MaterialTheme.typography.bodySmall)
        }
        if (hasUsers) {
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf("Tất cả", "Công thức", "Người dùng").forEachIndexed { index, label ->
                    Tab(tab == index, { tab = index }, text = { Text(label) })
                }
            }
        }
        if (query.trim() != appliedQuery) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(12.dp))
        } else RecipeGrid(
            recipes = results, favorites = favorites, onOpen = onOpenRecipe, onToggleFavorite = onToggleFavorite,
            header = {
                if (hasUsers && tab != 1 && (appliedQuery.isNotBlank() || tab == 2)) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("Người dùng · ${users.size}", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(users.size, key = { users[it].nickname }, span = { GridItemSpan(maxLineSpan) }) { index ->
                        val cook = users[index]
                        ListItem(
                            modifier = Modifier.clickable { onOpenCook?.invoke(cook) },
                            headlineContent = { Text(cook.name) },
                            supportingContent = { Text("@${cook.nickname}") },
                            leadingContent = { ProfileAvatar(cook.avatar, size = 48.dp) },
                        )
                    }
                    if (users.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                        RecipeEmpty(if (target.isEmpty()) "Nhập tên hoặc nickname người dùng" else "Không tìm thấy người dùng", "")
                    }
                }
                if (showRecipes) item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Công thức · ${results.size}", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
                }
            },
            empty = {
                if (showRecipes) RecipeEmpty("Không tìm thấy công thức", "Thử từ khóa khác hoặc bỏ bớt điều kiện lọc.")
            },
        )
    }
    if (showFilters) RecipeFilterSheet(filters, selection.presetId, allergyNames, onEditAllergies, canEditAllergies, store,
        onPresetDeleted = { selection = selection.withoutPreset(it) },
        onApply = {
            selection = it
            if (hasUsers) store.record(it)
            showFilters = false
        },
        onDismiss = { showFilters = false },
    )
}
