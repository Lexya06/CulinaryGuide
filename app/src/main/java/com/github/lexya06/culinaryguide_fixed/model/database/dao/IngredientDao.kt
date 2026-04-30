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

    @Query("SELECT * FROM ingredients WHERE sync_status != 'PENDING_DELETE'")
    abstract fun observeAllActiveIngredients(): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE sync_status != 'PENDING_DELETE'")
    abstract fun observeAllVisibleIngredients(): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE sync_status = :status")
    abstract fun observeIngredientsBySyncStatus(status: SyncStatus): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE id = :ingredientId")
    abstract fun observeIngredientById(ingredientId: Long): Flow<Ingredient?>

    // ИЗМЕНЕНО: Теперь метод также сохраняет remote_id, пришедший с сервера
    @Query("UPDATE ingredients SET sync_status = :status, image_path = :newImagePath, remote_id = :remoteId WHERE id = :ingredientId")
    abstract suspend fun updateSyncStatusAndImage(ingredientId: Long, status: SyncStatus, newImagePath: String?, remoteId: Long)

    @Query("UPDATE ingredients SET sync_status = 'PENDING_DELETE' WHERE id = :ingredientId")
    abstract suspend fun softDelete(ingredientId: Long)

    @Query("UPDATE ingredients SET sync_status = 'PENDING_CREATE'")
    abstract fun forceCreate()

    // ДОБАВЛЕНО: Поиск локального ID по серверному
    @Query("SELECT id FROM ingredients WHERE remote_id = :remoteId")
    abstract suspend fun getLocalIdByRemoteId(remoteId: Long): Long?
}