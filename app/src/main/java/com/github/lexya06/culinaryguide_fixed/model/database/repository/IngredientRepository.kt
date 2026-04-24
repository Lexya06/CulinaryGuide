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

    // В IngredientRepository.kt
    fun observeFilteredAndPagedIngredients(
        query: String,
        sortAscending: Boolean,
        limit: Int,
        offset: Int,
        maxDistance: Int = 3 // Максимально допустимое количество опечаток
    ): Flow<List<IngredientUiModel>> {
        return dao.observeAllActiveIngredients().map { ingredients ->
            val cleanQuery = query.trim().lowercase()

            // 1. Алгоритм Левенштейна и поиск работают ТОЛЬКО как фильтр отсева
            val filteredIngredients = if (cleanQuery.isEmpty()) {
                ingredients
            } else {
                ingredients.filter { ingredient ->
                    val nameClean = ingredient.name.lowercase()

                    // Если есть точное вхождение подстроки — берем сразу
                    if (nameClean.contains(cleanQuery)) {
                        return@filter true
                    }

                    // Если нет, пропускаем через алгоритм Левенштейна
                    calculateLevenshtein(cleanQuery, nameClean) <= maxDistance
                }
            }

            // 2. ТЕПЕРЬ применяем строгую сортировку ко ВСЕМУ выжившему списку
            val sortedIngredients = if (sortAscending) {
                filteredIngredients.sortedBy { it.name.lowercase() }
            } else {
                filteredIngredients.sortedByDescending { it.name.lowercase() }
            }

            // 3. Пагинируем и отдаем в UI
            sortedIngredients
                .drop(offset)
                .take(limit)
                .map { it.toUiModel(null) }
        }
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