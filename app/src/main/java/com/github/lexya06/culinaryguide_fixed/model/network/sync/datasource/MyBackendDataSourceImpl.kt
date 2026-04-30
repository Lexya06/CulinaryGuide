package com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource

import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toBaseDto
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toDto
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientBaseDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeBaseDto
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
            // Для чтения мы оставляем вложенный запрос и декодируем в ПОЛНЫЙ RecipeDto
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

    override suspend fun createIngredient(ingredient: IngredientUiModel): Long? {
        return try {
            val baseDto = ingredient.toDto().toBaseDto()

            val inserted = postgrest["ingredients"].insert(baseDto) {
                select()
            }.decodeSingle<IngredientBaseDto>() // Декодируем в BaseDto

            inserted.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun updateIngredient(ingredient: IngredientUiModel): Boolean {
        return try {
            val baseDto = ingredient.toDto().toBaseDto()
            val dtoId = baseDto.id ?: return false
            postgrest["ingredients"].update(baseDto) { filter { eq("id", dtoId) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteIngredient(remoteIngredientId: Long): Boolean {
        return try {
            postgrest["ingredients"].delete { filter { eq("id", remoteIngredientId) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun createRecipe(recipe: RecipeUiModel): Long? {
        return try {
            val fullDto = recipe.toDto()          // Храним полный DTO, чтобы достать списки
            val baseDto = fullDto.toBaseDto()     // Делаем плоский DTO для основной таблицы

            // 1. Создаем рецепт
            val insertedRecipe = postgrest["recipes"].insert(baseDto) {
                select()
            }.decodeSingle<RecipeBaseDto>()

            val newRecipeId = insertedRecipe.id ?: return null

            // 2. Вставляем шаги (используем списки из fullDto)
            val steps = fullDto.cookingSteps.map {
                it.copy(recipeId = newRecipeId).toBaseDto()
            }
            if (steps.isNotEmpty()) {
                postgrest["cooking_steps"].insert(steps)
            }

            // 3. Вставляем связи M2M (XRefDto уже плоский, его не нужно toBaseDto)
            val m2mRefs = fullDto.ingredientRefs.mapNotNull { ref ->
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

            newRecipeId
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun updateRecipe(recipe: RecipeUiModel): Boolean {
        return try {
            val fullDto = recipe.toDto()          // Храним полный DTO, чтобы достать списки
            val baseDto = fullDto.toBaseDto()     // Делаем плоский DTO для обновления основной таблицы

            val recipeId = baseDto.id ?: return false

            // 1. Обновляем основу
            postgrest["recipes"].update(baseDto) { filter { eq("id", recipeId) } }

            // 2. Перезаписываем шаги
            postgrest["cooking_steps"].delete { filter { eq("rec_id", recipeId) } }
            val steps = fullDto.cookingSteps.map {
                it.copy(recipeId = recipeId).toBaseDto()
            }
            if (steps.isNotEmpty()) {
                postgrest["cooking_steps"].insert(steps)
            }

            // 3. Перезаписываем связи
            postgrest["recipes_m2m_ingredients"].delete { filter { eq("rec_id", recipeId) } }
            val m2mRefs = fullDto.ingredientRefs.mapNotNull { ref ->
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

    override suspend fun deleteRecipe(remoteRecipeId: Long): Boolean {
        return try {
            postgrest["cooking_steps"].delete { filter { eq("rec_id", remoteRecipeId) } }
            postgrest["recipes_m2m_ingredients"].delete { filter { eq("rec_id", remoteRecipeId) } }
            postgrest["recipes"].delete { filter { eq("id", remoteRecipeId) } }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}