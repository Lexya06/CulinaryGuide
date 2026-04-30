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
    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :id")
    abstract fun observeRecipeDetailsById(id: Long): Flow<RecipeDetails?>

    @Transaction
    @Query("""
    SELECT * FROM recipes r
    WHERE r.sync_status != 'PENDING_DELETE'
    AND (:query = '' OR r.name LIKE '%' || :query || '%')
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
        CASE WHEN :sortByTime = 1 THEN r.time END ASC,
        CASE WHEN :sortByTime = 1 AND :sortAscending = 1 THEN r.name END ASC,
        CASE WHEN :sortByTime = 1 AND :sortAscending = 0 THEN r.name END DESC,
        CASE WHEN :sortByTime = 0 AND :sortAscending = 1 THEN r.name END ASC,
        CASE WHEN :sortByTime = 0 AND :sortAscending = 0 THEN r.name END DESC
    LIMIT :limit OFFSET :offset
""")
    abstract fun observeAllVisibleRecipesFilteredAndPaged(
        query: String,
        ingredientNames: List<String>,
        ingredientCount: Int,
        sortByTime: Boolean,
        sortAscending: Boolean,
        limit: Int,
        offset: Int
    ): Flow<List<RecipeDetails>>


    @Transaction
    @Query("SELECT * FROM recipes WHERE sync_status = :status")
    abstract fun observeRecipesBySyncStatus(status: SyncStatus): Flow<List<RecipeDetails>>

    @Query("DELETE FROM recipes WHERE id = :id")
    abstract suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM recipes WHERE id IN (:ids)")
    abstract suspend fun deleteAllById(ids: List<Long>): Int

    @Query("SELECT EXISTS(SELECT 1 FROM recipes WHERE id = :id)")
    abstract suspend fun existsById(id: Long): Boolean

    // ИЗМЕНЕНО: Теперь метод также сохраняет remote_id, пришедший с сервера
    @Query("UPDATE recipes SET sync_status = :status, image_path = :newImagePath, remote_id = :remoteId WHERE id = :recipeId")
    abstract suspend fun updateSyncStatusAndImage(recipeId: Long, status: SyncStatus, newImagePath: String?, remoteId: Long)

    @Query("UPDATE recipes SET sync_status = 'PENDING_DELETE' WHERE id = :recipeId")
    abstract suspend fun softDelete(recipeId: Long)

    @Query("UPDATE recipes SET sync_status = 'PENDING_CREATE'")
    abstract fun forceCreate()

    @Query("DELETE FROM recipes WHERE id = :recipeId")
    abstract suspend fun hardDelete(recipeId: Long)

    // ДОБАВЛЕНО: Поиск локального ID по серверному
    @Query("SELECT id FROM recipes WHERE remote_id = :remoteId")
    abstract suspend fun getLocalIdByRemoteId(remoteId: Long): Long?
}

