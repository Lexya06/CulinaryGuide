package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.RecipeDetails
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecipeDao : BaseDao<Recipe>() {
    @Transaction // Важно: загружает Recipe + Steps + IngredientsWithAmount
    @Query("SELECT * FROM recipes WHERE id = :id")
    abstract fun observeRecipeDetailsById(id: Long): Flow<RecipeDetails?>

    @Transaction
    @Query("""
    SELECT * FROM recipes r
    WHERE (:query = '' OR r.name LIKE '%' || :query || '%')
    AND (
        :ingredientCount = 0 OR r.id IN (
            SELECT xref.rec_id 
            FROM recipes_m2m_ingredients xref
            INNER JOIN ingredients i ON xref.ingr_id = i.id
            WHERE i.name IN (:ingredientNames)
            GROUP BY xref.rec_id
            HAVING COUNT(DISTINCT i.id) = :ingredientCount
        )
    )
    ORDER BY 
        -- 1. Время ВСЕГДА сортируем от быстрого к долгому (если флаг включен)
        CASE WHEN :sortByTime = 1 THEN r.time END ASC,
        
        -- 2. Если время включено, алфавит работает как тай-брейкер с учетом направления (А-Я / Я-А)
        CASE WHEN :sortByTime = 1 AND :sortAscending = 1 THEN r.name END ASC,
        CASE WHEN :sortByTime = 1 AND :sortAscending = 0 THEN r.name END DESC,
        
        -- 3. Если время ВЫКЛЮЧЕНО, алфавит становится главной сортировкой
        CASE WHEN :sortByTime = 0 AND :sortAscending = 1 THEN r.name END ASC,
        CASE WHEN :sortByTime = 0 AND :sortAscending = 0 THEN r.name END DESC
    LIMIT :limit OFFSET :offset
""")
    abstract fun observeRecipesFilteredAndPaged(
        query: String,
        ingredientNames: List<String>,
        ingredientCount: Int,
        sortByTime: Boolean,
        sortAscending: Boolean,
        limit: Int,
        offset: Int
    ): Flow<List<RecipeDetails>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE sync_status != 'PENDING_DELETE'")
    abstract fun observeAllVisibleRecipeDetails(): Flow<List<RecipeDetails>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE sync_status = :status")
    abstract fun observeRecipesBySyncStatus(status: SyncStatus): Flow<List<RecipeDetails>>

    @Query("DELETE FROM recipes WHERE id = :id")
    abstract suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM recipes WHERE id IN (:ids)")
    abstract suspend fun deleteAllById(ids: List<Long>): Int

    @Query("SELECT EXISTS(SELECT 1 FROM recipes WHERE id = :id)")
    abstract suspend fun existsById(id: Long): Boolean


    @Query("UPDATE recipes SET sync_status = :status, image_path = :newImagePath WHERE id = :recipeId")
    abstract suspend fun updateSyncStatusAndImage(recipeId: Long, status: SyncStatus, newImagePath: String?)

    @Query("UPDATE recipes SET sync_status = 'PENDING_DELETE' WHERE id = :recipeId")
    abstract suspend fun softDelete(recipeId: Long)

    @Query("UPDATE recipes SET sync_status = 'PENDING_CREATE'")
    abstract fun forceCreate()

    @Query("DELETE FROM recipes WHERE id = :recipeId")
    abstract suspend fun hardDelete(recipeId: Long)
}

