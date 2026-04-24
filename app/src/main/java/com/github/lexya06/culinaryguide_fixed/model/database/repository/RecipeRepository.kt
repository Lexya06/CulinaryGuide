package com.github.lexya06.culinaryguide_fixed.model.database.repository

import androidx.room.Transaction
import com.github.lexya06.culinaryguide_fixed.model.database.dao.RecipeDao
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toEntity
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.module.AppDatabase
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    appDatabase: AppDatabase
) : BaseRepository<Recipe, RecipeUiModel, RecipeDao>(appDatabase) {

    override val dao = appDatabase.recipeDao()
    private val ingredientDao = appDatabase.ingredientDao()
    private val cookingStepDao = appDatabase.cookingStepDao()
    private val recipeIngredientXRefDao = appDatabase.recipeIngredientXRefDao()

    override fun mapToUi(entity: Recipe): RecipeUiModel = RecipeUiModel(
        id = entity.id,
        portions = entity.portions,
        time = entity.time,
        imagePath = entity.imagePath,
        name = entity.name,
        description = entity.description
    )

    override fun mapToEntity(uiModel: RecipeUiModel): Recipe = uiModel.toEntity()

    fun observeVisibleRecipes(): Flow<List<RecipeUiModel>> {
        return dao.observeAllVisibleRecipeDetails().map { detailsList ->
            detailsList.map { it.toUiModel() }
        }
    }

    fun observeFilteredAndPagedRecipes(
        query: String, ingredients: List<String>, sortByTime: Boolean, sortAscending: Boolean, limit: Int, offset: Int
    ): Flow<List<RecipeUiModel>> {
        return dao.observeRecipesFilteredAndPaged(
            query = query,
            ingredientNames = ingredients,
            ingredientCount = ingredients.size,
            sortByTime = sortByTime,
            sortAscending = sortAscending,
            limit = limit,
            offset = offset
        ).map { detailsList -> detailsList.map { it.toUiModel() } }
    }


    fun observeFullRecipeById(id: Long): Flow<RecipeUiModel?> {
        return dao.observeRecipeDetailsById(id).map { it?.toUiModel() }
    }


    fun getRecipesForSync(status: SyncStatus): Flow<List<RecipeUiModel>> {
        return dao.observeRecipesBySyncStatus(status).map { list ->
            list.map { it.toUiModel() }
        }
    }

    @Transaction
    suspend fun saveFullRecipe(recipeUi: RecipeUiModel) {
        val savedRecipeId = dao.saveAndGet(mapToEntity(recipeUi)).id

        cookingStepDao.deleteByRecipeId(savedRecipeId)
        cookingStepDao.insertAll(recipeUi.steps.map { it.toEntity(savedRecipeId) })

        recipeIngredientXRefDao.deleteByFirstId(savedRecipeId)

        recipeUi.ingredients.forEach { ingrUi ->
            val ingStatus = if (ingrUi.id == 0L) SyncStatus.PENDING_CREATE else ingrUi.syncStatus

            val ingEntity = Ingredient(
                id = ingrUi.id,
                name = ingrUi.name,
                description = ingrUi.description,
                imagePath = ingrUi.imagePath,
                syncStatus = ingStatus
            )

            val savedIngredient = ingredientDao.saveAndGet(ingEntity)

            recipeIngredientXRefDao.saveAndGet(
                RecipeIngredientXRef(
                    savedRecipeId,
                    savedIngredient.id,
                    ingrUi.amount
                )
            )
        }
    }

    suspend fun markAsSynced(recipeId: Long, newImagePath: String? = null) {
        dao.updateSyncStatusAndImage(recipeId, SyncStatus.SYNCED, newImagePath)
    }

    suspend fun updateStepImagePath(stepId: Long, newImagePath: String?) {
        cookingStepDao.updateImagePath(stepId, newImagePath)
    }

    suspend fun deleteSmart(recipeUi: RecipeUiModel) {
        if (recipeUi.syncStatus == SyncStatus.PENDING_CREATE) dao.hardDelete(recipeUi.id)
        else dao.softDelete(recipeUi.id)
    }

    suspend fun hardDeleteLocally(recipeId: Long) = dao.hardDelete(recipeId)

    suspend fun existsById(recipeId: Long) = dao.existsById(recipeId)
}