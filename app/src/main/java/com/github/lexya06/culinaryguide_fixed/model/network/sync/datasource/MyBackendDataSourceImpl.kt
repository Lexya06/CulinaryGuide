package com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource

import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toDto
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeIngredientXRefDto
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyBackendDataSourceImpl @Inject constructor(
    private val postgrest: Postgrest
) : RemoteDataSource {

    override suspend fun searchRecipes(query: String): List<RecipeUiModel> {
        return try {
            val columns = Columns.Companion.raw("*, cooking_steps(*), recipes_m2m_ingredients(amount, ingredients(*))")

            val dtos = postgrest["recipes"].select(columns = columns) {
                filter { ilike("name", "%$query%") }
            }.decodeList<RecipeDto>()

            dtos.map { it.toUiModel() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun searchIngredients(query: String): List<IngredientUiModel> {
        return try {
            val dtos = postgrest["ingredients"].select {
                filter { ilike("name", "%$query%") }
            }.decodeList<IngredientDto>()

            dtos.map { it.toUiModel(amount = null) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun createIngredient(ingredient: IngredientUiModel): Boolean {
        return try {
            postgrest["ingredients"].insert(ingredient.toDto())
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun updateIngredient(ingredient: IngredientUiModel): Boolean {
        return try {
            val dto = ingredient.toDto()
            val dtoId = dto.id ?: return false

            postgrest["ingredients"].update(dto) {
                filter { eq("id", dtoId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteIngredient(ingredientId: Long): Boolean {
        return try {
            postgrest["ingredients"].delete {
                filter { eq("id", ingredientId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun createRecipe(recipe: RecipeUiModel): Boolean {
        return try {
            val recipeDto = recipe.toDto()

            // 1. Создаем рецепт и получаем его обратно, чтобы узнать сгенерированный ID
            val insertedRecipe = postgrest["recipes"].insert(recipeDto) {
                select()
            }.decodeSingle<RecipeDto>()

            val newRecipeId = insertedRecipe.id ?: return false

            // 2. Вставляем шаги с новым ID рецепта
            val steps = recipeDto.cookingSteps.map { it.copy(recipeId = newRecipeId) }
            if (steps.isNotEmpty()) {
                postgrest["cooking_steps"].insert(steps)
            }

            // 3. Вставляем связи ингредиентов
            val m2mRefs = recipeDto.ingredientRefs.mapNotNull { ref ->
                ref.ingredient.id?.let { ingId ->
                    RecipeIngredientXRefDto(
                        recipeId = newRecipeId,
                        ingredientId = ingId,
                        amount = ref.amount
                    )
                }
            }
            if (m2mRefs.isNotEmpty()) {
                postgrest["recipes_m2m_ingredients"].insert(m2mRefs)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun updateRecipe(recipe: RecipeUiModel): Boolean {
        return try {
            val recipeDto = recipe.toDto()
            val recipeId = recipeDto.id ?: return false

            // 1. Обновляем основную таблицу рецепта
            postgrest["recipes"].update(recipeDto) {
                filter { eq("id", recipeId) }
            }

            // 2. Полностью перезаписываем шаги (удаляем старые, пишем новые)
            postgrest["cooking_steps"].delete { filter { eq("rec_id", recipeId) } }
            val steps = recipeDto.cookingSteps.map { it.copy(recipeId = recipeId) }
            if (steps.isNotEmpty()) {
                postgrest["cooking_steps"].insert(steps)
            }

            // 3. Полностью перезаписываем связи с ингредиентами
            postgrest["recipes_m2m_ingredients"].delete { filter { eq("rec_id", recipeId) } }
            val m2mRefs = recipeDto.ingredientRefs.mapNotNull { ref ->
                ref.ingredient.id?.let { ingId ->
                    RecipeIngredientXRefDto(
                        recipeId = recipeId,
                        ingredientId = ingId,
                        amount = ref.amount
                    )
                }
            }
            if (m2mRefs.isNotEmpty()) {
                postgrest["recipes_m2m_ingredients"].insert(m2mRefs)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteRecipe(recipeId: Long): Boolean {
        return try {
            postgrest["cooking_steps"].delete { filter { eq("rec_id", recipeId) } }
            postgrest["recipes_m2m_ingredients"].delete { filter { eq("rec_id", recipeId) } }

            postgrest["recipes"].delete {
                filter { eq("id", recipeId) }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}