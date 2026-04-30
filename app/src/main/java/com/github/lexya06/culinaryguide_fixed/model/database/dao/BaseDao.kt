package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Upsert
import com.github.lexya06.culinaryguide_fixed.model.database.entity.BaseEntity

abstract class BaseDao<T : BaseEntity<T>> {
    @Update
    abstract suspend fun update(entity: T) : Int

    @Update
    abstract suspend fun updateAll(entities: List<T>) : Int

    @Insert
    abstract suspend fun insert(entity: T) : Long

    @Insert
    abstract suspend fun insertAll(entities: List<T>) : List<Long>

    @Upsert
    abstract suspend fun upsert(entity: T) : Long

    @Upsert
    abstract suspend fun upsertAll(entities: List<T>) : List<Long>

    @Delete
    abstract suspend fun delete(entity: T): Int

    @Delete
    abstract suspend fun deleteAll(entity: List<T>): Int

    suspend fun saveAndGet(entity: T): T {
        val resultId = upsert(entity)
        return if (resultId != -1L) {
            entity.copyWithId(resultId)
        } else {
            entity
        }
    }

}