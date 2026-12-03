package com.foodsocial.app.features.feed

import android.content.SharedPreferences
import androidx.compose.runtime.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal data class CookingPost(
    val id: String, val authorId: String, val recipeId: String, val caption: String,
    val photo: String?, val date: Long, val likes: Set<String> = emptySet(),
    val comments: List<Pair<String, String>> = emptyList(),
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

    fun publish(author: String, recipe: String, caption: String, photo: String?) {
        save(listOf(CookingPost(UUID.randomUUID().toString(), author, recipe, caption.trim(), photo,
            System.currentTimeMillis())) + posts)
    }

    fun like(postId: String, user: String) = update(postId) {
        it.copy(likes = if (user in it.likes) it.likes - user else it.likes + user)
    }

    fun comment(postId: String, user: String, text: String) {
        if (text.isNotBlank()) update(postId) { it.copy(comments = it.comments + (user to text.trim())) }
    }

    private fun update(id: String, change: (CookingPost) -> CookingPost) =
        save(posts.map { if (it.id == id) change(it) else it })

    private fun save(items: List<CookingPost>) {
        val data = JSONArray()
        items.forEach { p ->
            data.put(JSONObject().put("id", p.id).put("author", p.authorId).put("recipe", p.recipeId)
                .put("caption", p.caption).put("photo", p.photo).put("date", p.date)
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
                List(comments.length()) { i -> comments.getJSONArray(i).let { it.getString(0) to it.getString(1) } })
        }
    }.getOrDefault(samples)
}
