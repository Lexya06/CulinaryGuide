package com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource

import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel

interface RemoteDataSource {
    suspend fun searchRecipes(query: String): List<RecipeUiModel>
    suspend fun searchIngredients(query: String): List<IngredientUiModel>

    // ВАЖНО: Возвращаем сгенерированный сервером ID (Long?), а не Boolean
    suspend fun createIngredient(ingredient: IngredientUiModel): Long?
    suspend fun updateIngredient(ingredient: IngredientUiModel): Boolean

    // Переименовал параметр для наглядности (SyncManager передает сюда именно remoteId)
    suspend fun deleteIngredient(remoteIngredientId: Long): Boolean

    // ВАЖНО: Возвращаем сгенерированный сервером ID (Long?), а не Boolean
    suspend fun createRecipe(recipe: RecipeUiModel): Long?
    suspend fun updateRecipe(recipe: RecipeUiModel): Boolean

    // Переименовал параметр для наглядности
    suspend fun deleteRecipe(remoteRecipeId: Long): Boolean
}