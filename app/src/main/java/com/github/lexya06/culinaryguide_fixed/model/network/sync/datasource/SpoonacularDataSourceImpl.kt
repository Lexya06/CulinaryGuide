package com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource

import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.SpoonacularApi
import com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain.toUiModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpoonacularDataSourceImpl @Inject constructor(
    private val api: SpoonacularApi
) : RemoteDataSource {

    override suspend fun searchRecipes(query: String): List<RecipeUiModel> =
        try { api.searchRecipes(query).results.map { it.toUiModel() } } catch (e: Exception) { emptyList() }

    override suspend fun searchIngredients(query: String): List<IngredientUiModel> =
        try { api.searchIngredients(query).results.map { it.toUiModel() } } catch (e: Exception) { emptyList() }

    // Spoonacular — библиотека только для чтения, поэтому CRUD возвращает false
    override suspend fun createRecipe(recipe: RecipeUiModel) = false
    override suspend fun updateRecipe(recipe: RecipeUiModel) = false
    override suspend fun deleteRecipe(recipeId: Long) = false
    override suspend fun createIngredient(ingredient: IngredientUiModel) = false
    override suspend fun updateIngredient(ingredient: IngredientUiModel) = false
    override suspend fun deleteIngredient(ingredientId: Long) = false
}