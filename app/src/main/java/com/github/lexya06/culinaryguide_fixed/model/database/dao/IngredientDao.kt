package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
abstract class IngredientDao : BaseDao<Ingredient>() {
    @Query("DELETE FROM ingredients WHERE id = :id")
    abstract suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM ingredients WHERE id IN (:ids)")
    abstract suspend fun deleteAllById(ids: List<Long>): Int

    @Query("SELECT EXISTS(SELECT 1 FROM ingredients WHERE id = :id)")
    abstract suspend fun existsById(id: Long): Boolean

    @Query("""
        SELECT * FROM ingredients 
        WHERE sync_status != 'PENDING_DELETE'
        AND (:query = '' OR name LIKE '%' || :query || '%')
        ORDER BY 
            /* Если sortAscending = true, сортируем от А до Я */
            CASE WHEN :sortAscending = 1 THEN name END ASC,
            /* Если sortAscending = false, сортируем от Я до А */
            CASE WHEN :sortAscending = 0 THEN name END DESC
        LIMIT :limit OFFSET :offset
    """)
    abstract fun observeIngredientsFilteredAndPaged(
        query: String,
        sortAscending: Boolean, /* true = А-Я, false = Я-А */
        limit: Int,
        offset: Int
    ): Flow<List<Ingredient>>


    @Query("SELECT * FROM ingredients WHERE sync_status != 'PENDING_DELETE'")
    abstract fun observeAllVisibleIngredients(): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE sync_status = :status")
    abstract fun observeIngredientsBySyncStatus(status: SyncStatus): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE id = :ingredientId")
    abstract fun observeIngredientById(ingredientId: Long): Flow<Ingredient?>


    @Query("UPDATE ingredients SET sync_status = :status, image_path = :newImagePath WHERE id = :ingredientId")
    abstract suspend fun updateSyncStatusAndImage(ingredientId: Long, status: SyncStatus, newImagePath: String?)

    @Query("UPDATE ingredients SET sync_status = 'PENDING_DELETE' WHERE id = :ingredientId")
    abstract suspend fun softDelete(ingredientId: Long)

    @Query("UPDATE ingredients SET sync_status = 'PENDING_CREATE'")
    abstract fun forceCreate()

    @Query("DELETE FROM ingredients WHERE id = :ingredientId")
    abstract suspend fun hardDelete(ingredientId: Long)
}