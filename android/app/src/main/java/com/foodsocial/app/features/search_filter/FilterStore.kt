package com.foodsocial.app.features.search_filter

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.foodsocial.app.domain.model.CatalogRecipeCategory
import org.json.JSONArray
import org.json.JSONObject

internal data class FilterPreset(val id: String, val name: String, val filters: RecipeFilters, val isDefault: Boolean)

internal data class FilterSelection(val filters: RecipeFilters = RecipeFilters(), val presetId: String? = null) :
    java.io.Serializable {
    fun withoutPreset(id: String) = if (presetId == id) FilterSelection() else this

    fun resolve(presets: List<FilterPreset>): RecipeFilters {
        val id = presetId ?: return filters
        return presets.firstOrNull { it.id == id }?.filters ?: RecipeFilters()
    }
}

internal fun List<FilterPreset>.upsertPreset(preset: FilterPreset): List<FilterPreset> {
    val hasId = any { it.id == preset.id }
    return map {
        when {
            it.id == preset.id -> preset
            preset.isDefault && it.isDefault -> it.copy(isDefault = false)
            else -> it
        }
    } + listOfNotNull(preset.takeUnless { hasId })
}

internal class FilterStore(private val prefs: SharedPreferences) {
    var presets by mutableStateOf(loadPresets())
        private set
    var defaultEnabled by mutableStateOf(prefs.getBoolean("defaultEnabled", true))
        private set

    var onRemoteCreate: ((FilterPreset) -> Unit)? = null
    var onRemoteUpdate: ((FilterPreset) -> Unit)? = null
    var onRemoteDelete: ((String) -> Unit)? = null

    fun replacePresetsFromRemote(remote: List<FilterPreset>) {
        presets = remote
        persist()
    }

    fun rebindPresetId(localId: String, remoteId: String) {
        if (localId == remoteId) return
        presets = presets.map { if (it.id == localId) it.copy(id = remoteId) else it }
        if (prefs.getString("appliedPresetId", null) == localId) {
            prefs.edit().putString("appliedPresetId", remoteId).apply()
        }
        persist()
    }

    fun initial(): FilterSelection {
        val preset = presets.firstOrNull { it.isDefault && defaultEnabled }
        if (preset != null) return FilterSelection(preset.filters, preset.id)
        val applied = prefs.getString("applied", null)?.let { runCatching { decode(JSONObject(it)) }.getOrNull() }
        return FilterSelection(applied ?: RecipeFilters(), prefs.getString("appliedPresetId", null))
    }

    fun record(selection: FilterSelection) {
        prefs.edit().putString("applied", encode(selection.filters).toString())
            .putString("appliedPresetId", selection.presetId).apply()
    }

    fun enableDefault(enabled: Boolean) {
        defaultEnabled = enabled
        prefs.edit().putBoolean("defaultEnabled", enabled).apply()
    }

    fun save(name: String, filters: RecipeFilters, isDefault: Boolean): FilterPreset =
        FilterPreset(java.util.UUID.randomUUID().toString(), name, filters, isDefault).also {
            upsert(it)
            onRemoteCreate?.invoke(it)
        }

    fun update(preset: FilterPreset): Boolean {
        if (presets.none { it.id == preset.id }) return false
        upsert(preset)
        onRemoteUpdate?.invoke(preset)
        return true
    }

    private fun upsert(preset: FilterPreset) {
        val wasDefault = presets.any { it.id == preset.id && it.isDefault }
        presets = presets.upsertPreset(preset)
        persist()
        if (preset.isDefault && !wasDefault) enableDefault(true)
    }

    fun remove(id: String) {
        presets = presets.filterNot { it.id == id }
        persist(removedId = id)
        onRemoteDelete?.invoke(id)
    }

    private fun persist(removedId: String? = null) {
        val json = JSONArray()
        presets.forEach {
            json.put(JSONObject().put("id", it.id).put("name", it.name)
                .put("filters", encode(it.filters)).put("default", it.isDefault))
        }
        val edit = prefs.edit().putString("presets", json.toString())
        if (removedId != null && prefs.getString("appliedPresetId", null) == removedId) {
            edit.remove("applied").remove("appliedPresetId")
        }
        edit.apply()
    }

    private fun loadPresets(): List<FilterPreset> = runCatching {
        val json = JSONArray(prefs.getString("presets", "[]"))
        List(json.length()) { index ->
            val item = json.getJSONObject(index)
            FilterPreset(item.optString("id").ifBlank { "legacy-$index" }, item.getString("name"),
                decode(item.getJSONObject("filters")), item.getBoolean("default"))
        }
    }.getOrDefault(emptyList())

    private fun encode(filters: RecipeFilters) = JSONObject()
        .put("category", filters.category?.name)
        .put("minutes", filters.maxMinutes)
        .put("rating", filters.minRating)
        .put("diets", JSONArray(filters.dietaryIds))
        .put("allergies", filters.excludeAllergies)
        .put("sort", filters.sort.name)
        .put("customTime", filters.customTime)

    private fun decode(json: JSONObject) = RecipeFilters(
        category = CatalogRecipeCategory.entries.firstOrNull { it.name == json.optString("category") },
        maxMinutes = json.optInt("minutes").takeIf { it > 0 },
        minRating = json.optDouble("rating").takeIf { it.isFinite() },
        dietaryIds = json.getJSONArray("diets").let { list -> ArrayList(List(list.length(), list::getInt)) },
        excludeAllergies = if (json.has("allergies")) json.getBoolean("allergies") else null,
        customTime = json.optBoolean("customTime"),
        sort = RecipeSort.entries.firstOrNull { it.name == json.optString("sort") } ?: RecipeSort.Newest,
    )
}
