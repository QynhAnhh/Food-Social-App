package com.foodsocial.app.features.feed

import com.foodsocial.app.domain.model.*
import org.json.JSONArray
import org.json.JSONObject

internal fun encodeSharedRecipe(recipe: Recipe) = JSONObject()
    .put("id", recipe.id).put("title", recipe.title).put("author", recipe.author)
    .put("authorId", recipe.authorId).put("public", recipe.isPublic)
    .put("description", recipe.description).put("category", recipe.category.name)
    .put("catalog", recipe.catalogCategory.name).put("difficulty", recipe.difficulty?.name)
    .put("minutes", recipe.minutes).put("servings", recipe.servings)
    .put("thumbnail", recipe.thumbnailUrl).put("localPhoto", recipe.localPhotoUri)
    .put("diet", JSONArray(recipe.dietaryRegimes.map { it.name }))
    .put("ingredients", JSONArray(recipe.ingredients.map {
        JSONObject().put("name", it.name).put("amount", it.amount)
            .put("fridgeNames", JSONArray(it.fridgeNames)).put("catalog", it.catalogId).put("note", it.note)
    }))
    .put("steps", JSONArray(recipe.steps))
    .put("media", JSONObject().apply {
        recipe.stepMedia.forEach { (index, media) ->
            put(index.toString(), JSONObject()
                .put("timer", media.timerSeconds).put("note", media.note).put("photo", media.localPhotoUri))
        }
    })

internal fun decodeSharedRecipe(json: JSONObject): Recipe {
    val ingredients = json.getJSONArray("ingredients")
    val media = json.getJSONObject("media")
    return Recipe(
        id = json.getString("id"), title = json.getString("title"), author = json.getString("author"),
        authorId = json.optionalString("authorId"), isPublic = json.getBoolean("public"),
        description = json.getString("description"), category = RecipeCategory.valueOf(json.getString("category")),
        catalogCategory = CatalogRecipeCategory.valueOf(json.getString("catalog")),
        difficulty = json.optionalString("difficulty")?.let(RecipeDifficulty::valueOf),
        minutes = json.getInt("minutes"), servings = json.getInt("servings"),
        thumbnailUrl = json.optionalString("thumbnail"), localPhotoUri = json.optionalString("localPhoto"),
        ingredients = List(ingredients.length()) { index ->
            val ingredient = ingredients.getJSONObject(index)
            RecipeIngredient(ingredient.getString("name"), ingredient.getString("amount"),
                ingredient.getJSONArray("fridgeNames").strings(),
                ingredient.optInt("catalog").takeIf { it > 0 }, ingredient.optionalString("note"))
        },
        steps = json.getJSONArray("steps").strings(),
        dietaryRegimes = json.getJSONArray("diet").strings().map(DietaryRegime::valueOf).toSet(),
        stepMedia = media.keys().asSequence().associate { index ->
            val item = media.getJSONObject(index)
            index.toInt() to RecipeStepMedia(timerSeconds = item.optInt("timer").takeIf { it > 0 },
                note = item.optionalString("note"), localPhotoUri = item.optionalString("photo"))
        },
    )
}

private fun JSONObject.optionalString(name: String): String? = optString(name).takeIf { it.isNotBlank() }
private fun JSONArray.strings(): List<String> = List(length(), ::getString)
