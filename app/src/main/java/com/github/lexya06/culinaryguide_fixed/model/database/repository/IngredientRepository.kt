package com.github.lexya06.culinaryguide_fixed.model.database.repository

import com.github.lexya06.culinaryguide_fixed.model.database.dao.IngredientDao
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toEntity
import com.github.lexya06.culinaryguide_fixed.model.database.module.AppDatabase
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IngredientRepository @Inject constructor(
    appDatabase: AppDatabase
) : BaseRepository<Ingredient, IngredientUiModel, IngredientDao>(appDatabase) {

    override val dao = appDatabase.ingredientDao()

    override fun mapToUi(entity: Ingredient): IngredientUiModel = entity.toUiModel(amount = null)
    override fun mapToEntity(uiModel: IngredientUiModel): Ingredient = uiModel.toEntity()

    fun observeVisibleIngredients(): Flow<List<IngredientUiModel>> {
        return dao.observeAllVisibleIngredients().map { list ->
            list.map { mapToUi(it) }
        }
    }

    fun getIngredientsForSync(status: SyncStatus): Flow<List<IngredientUiModel>> =
        dao.observeIngredientsBySyncStatus(status).map { list -> list.map {mapToUi(it)  } }

    suspend fun markAsSynced(id: Long, newImagePath: String? = null) {
        dao.updateSyncStatusAndImage(id, SyncStatus.SYNCED, newImagePath)
    }

    // В IngredientRepository.kt
    fun observeFilteredAndPagedIngredients(query: String, sortAscending: Boolean,limit: Int, offset: Int): Flow<List<IngredientUiModel>> {
        return dao.observeIngredientsFilteredAndPaged(query, sortAscending, limit, offset)
            .map { list -> list.map { mapToUi(it) } }
    }


    suspend fun deleteSmart(uiModel: IngredientUiModel) {
        if (uiModel.syncStatus != SyncStatus.PENDING_DELETE) dao.hardDelete(uiModel.id)
        else dao.softDelete(uiModel.id)
    }

    fun observeIngredientById(id: Long): Flow<IngredientUiModel?> {
        return dao.observeIngredientById(id)  // Flow<RecipeDetails?>
            .map {ingr ->
                ingr?.toUiModel(null)
        }
    }

    suspend fun hardDeleteLocally(id: Long) = dao.hardDelete(id)

    suspend fun existsById(id: Long) = dao.existsById(id)
}