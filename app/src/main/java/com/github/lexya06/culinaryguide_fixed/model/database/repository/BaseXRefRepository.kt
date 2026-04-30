package com.github.lexya06.culinaryguide_fixed.model.database.repository

import com.github.lexya06.culinaryguide_fixed.model.database.dao.BaseDao
import com.github.lexya06.culinaryguide_fixed.model.database.dao.BaseXRefDao
import com.github.lexya06.culinaryguide_fixed.model.database.entity.BaseEntity
import com.github.lexya06.culinaryguide_fixed.model.database.entity.BaseXRefEntity
import com.github.lexya06.culinaryguide_fixed.model.database.module.AppDatabase

abstract class BaseXRefRepository<E : BaseXRefEntity<E>, U, Dao : BaseXRefDao<E>>(
    protected val database: AppDatabase
) {
    protected abstract val dao: Dao

    protected abstract fun mapToUi(entity: E): U
    protected abstract fun mapToEntity(uiModel: U): E

    suspend fun update(uiModel: U): Int = dao.update(mapToEntity(uiModel))

    suspend fun updateAll(uiModels: List<U>): Int = dao.updateAll(uiModels.map { mapToEntity(it) })

    suspend fun insert(uiModel: U) = dao.insert(mapToEntity(uiModel))

    suspend fun insertAll(uiModels: List<U>) = dao.insertAll(uiModels.map { mapToEntity(it) })

    suspend fun upsert(uiModel: U) = dao.upsert(mapToEntity(uiModel))

    suspend fun upsertAll(uiModels: List<U>) = dao.upsertAll(uiModels.map { mapToEntity(it) })

    suspend fun delete(uiModel: U): Int = dao.delete(mapToEntity(uiModel))

    suspend fun deleteAll(uiModels: List<U>): Int = dao.deleteAll(uiModels.map { mapToEntity(it) })

    suspend fun saveAndGet(uiModel: U): U {
        val entity = mapToEntity(uiModel)
        val savedEntity = dao.saveAndGet(entity)
        return mapToUi(savedEntity)
    }
}