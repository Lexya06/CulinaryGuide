package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Upsert
import com.github.lexya06.culinaryguide_fixed.model.database.entity.BaseXRefEntity

abstract class BaseXRefDao<T: BaseXRefEntity<T>> {

    @Insert
    abstract suspend fun insert(crossRef: T) : Long

    @Insert
    abstract suspend fun insertAll(crossRefs: List<T>) : List<Long>

    @Update
    abstract suspend fun update(crossRef: T) : Int

    @Update
    abstract suspend fun updateAll(crossRefs: List<T>) : Int

    @Delete
    abstract suspend fun delete(crossRef: T) : Int

    @Delete
    abstract suspend fun deleteAll(crossRefs: List<T>) : Int

    @Upsert
    abstract suspend fun upsert(crossRef: T) : Long

    @Upsert
    abstract suspend fun upsertAll(crossRefs: List<T>) : List<Long>

    suspend fun saveAndGet(crossRef: T) : T{
        upsert(crossRef)
        return crossRef
    }

}


