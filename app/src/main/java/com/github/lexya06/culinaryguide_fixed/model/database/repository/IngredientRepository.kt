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

    // ИЗМЕНЕНО: Добавлен обязательный параметр remoteId
    suspend fun markAsSynced(id: Long, remoteId: Long, newImagePath: String? = null) {
        dao.updateSyncStatusAndImage(id, SyncStatus.SYNCED, newImagePath, remoteId)
    }

    // ДОБАВЛЕНО
    suspend fun getLocalIdByRemoteId(remoteId: Long): Long? = dao.getLocalIdByRemoteId(remoteId)

    fun calculateLevenshtein(s1: String, s2: String): Int {
        if (s1 == s2) return 0
        if (s1.isEmpty()) return s2.length
        if (s2.isEmpty()) return s1.length

        var v0 = IntArray(s2.length + 1) { it }
        var v1 = IntArray(s2.length + 1)

        for (i in 0 until s1.length) {
            v1[0] = i + 1
            for (j in 0 until s2.length) {
                val cost = if (s1[i] == s2[j]) 0 else 1
                v1[j + 1] = minOf(v1[j] + 1, v0[j + 1] + 1, v0[j] + cost)
            }
            val temp = v0
            v0 = v1
            v1 = temp
        }
        return v0[s2.length]
    }

    fun observeFilteredAndPagedIngredients(
        query: String,
        sortAscending: Boolean,
        limit: Int,
        offset: Int,
        maxDistance: Int = 3
    ): Flow<List<IngredientUiModel>> {
        return dao.observeAllActiveIngredients().map { ingredients ->
            val cleanQuery = query.trim().lowercase()

            val filteredIngredients = if (cleanQuery.isEmpty()) {
                ingredients
            } else {
                ingredients.filter { ingredient ->
                    val nameClean = ingredient.name.lowercase()
                    if (nameClean.contains(cleanQuery)) {
                        return@filter true
                    }
                    calculateLevenshtein(cleanQuery, nameClean) <= maxDistance
                }
            }

            val sortedIngredients = if (sortAscending) {
                filteredIngredients.sortedBy { it.name.lowercase() }
            } else {
                filteredIngredients.sortedByDescending { it.name.lowercase() }
            }

            sortedIngredients
                .drop(offset)
                .take(limit)
                .map { it.toUiModel(null) }
        }
    }


    fun observeIngredientById(id: Long): Flow<IngredientUiModel?> {
        return dao.observeIngredientById(id).map { ingr ->
            ingr?.toUiModel(null)
        }
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun existsById(id: Long) = dao.existsById(id)
}