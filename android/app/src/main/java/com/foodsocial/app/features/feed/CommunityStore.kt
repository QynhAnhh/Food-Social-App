package com.foodsocial.app.features.feed

import android.content.SharedPreferences
import androidx.compose.runtime.*
import com.foodsocial.app.domain.model.Recipe
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal data class CookingPost(
    val id: String, val authorId: String, val recipeId: String, val caption: String,
    val photo: String?, val date: Long, val likes: Set<String> = emptySet(),
    val comments: List<Pair<String, String>> = emptyList(),
    val recipeShare: Boolean = false,
    val draft: Boolean = false,
    val sourceSnapshot: Recipe? = null,
)

internal fun List<CookingPost>.byAuthors(ids: Set<String>) = filter { it.authorId in ids }

internal class CommunityStore(private val prefs: SharedPreferences) {
    private val samples = listOf(
        CookingPost("sample-post-an", "sample-an", "tomato-eggs", "Cuối tuần mình thử làm trứng xào cà chua.", null, 1764594000000),
        CookingPost("sample-post-minh", "sample-minh", "pork-omelette", "Món trứng cho bữa cơm nhà.", null, 1764590400000),
        CookingPost("sample-post-cookmate", "sample-cookmate", "tomato-tofu", "Đậu hũ mềm với sốt cà chua.", null, 1764586800000),
    )
    var posts by mutableStateOf(load())
        private set

    fun saveShare(author: String, recipe: String, caption: String, photo: String?, draft: Boolean = false, sourceSnapshot: Recipe? = null): String {
        val prior = posts.firstOrNull { it.recipeShare && it.authorId == author && it.recipeId == recipe }
        val item = CookingPost(prior?.id ?: UUID.randomUUID().toString(), author, recipe, caption.trim(), photo,
            System.currentTimeMillis(), recipeShare = true, draft = draft, sourceSnapshot = sourceSnapshot ?: prior?.sourceSnapshot)
        save(listOf(item) + posts.filterNot { it.id == item.id })
        return item.id
    }

    private fun save(items: List<CookingPost>) {
        val data = JSONArray()
        items.forEach { p ->
            data.put(JSONObject().put("id", p.id).put("author", p.authorId).put("recipe", p.recipeId)
                .put("caption", p.caption).put("photo", p.photo).put("date", p.date)
                .put("sourceSnapshot", p.sourceSnapshot?.let(::encodeSharedRecipe))
                .put("recipeShare", p.recipeShare).put("draft", p.draft)
                .put("likes", JSONArray(p.likes.toList()))
                .put("comments", JSONArray(p.comments.map { JSONArray(listOf(it.first, it.second)) })))
        }
        prefs.edit().putString("posts", data.toString()).apply()
        posts = items
    }

    private fun load(): List<CookingPost> = runCatching {
        val data = JSONArray(prefs.getString("posts", null) ?: return samples)
        List(data.length()) { index ->
            val p = data.getJSONObject(index)
            val likes = p.getJSONArray("likes")
            val comments = p.getJSONArray("comments")
            CookingPost(p.getString("id"), p.getString("author"), p.getString("recipe"), p.getString("caption"),
                p.optString("photo").ifBlank { null }, p.getLong("date"),
                List(likes.length()) { likes.getString(it) }.toSet(),
                List(comments.length()) { i -> comments.getJSONArray(i).let { it.getString(0) to it.getString(1) } }, p.optBoolean("recipeShare"), p.optBoolean("draft"),
                p.optJSONObject("sourceSnapshot")?.let { runCatching { decodeSharedRecipe(it) }.getOrNull() })
        }
    }.getOrDefault(samples)
}
