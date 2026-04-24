package com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource

import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel

interface RemoteDataSource {
    suspend fun searchRecipes(query: String): List<RecipeUiModel>
    suspend fun searchIngredients(query: String): List<IngredientUiModel>

    suspend fun createIngredient(ingredient: IngredientUiModel): Boolean
    suspend fun updateIngredient(ingredient: IngredientUiModel): Boolean
    suspend fun deleteIngredient(ingredientId: Long): Boolean

    suspend fun createRecipe(recipe: RecipeUiModel): Boolean
    suspend fun updateRecipe(recipe: RecipeUiModel): Boolean
    suspend fun deleteRecipe(recipeId: Long): Boolean
}