package com.github.lexya06.culinaryguide_fixed.model.database.repository

import com.github.lexya06.culinaryguide_fixed.model.database.dao.CookingStepDao
import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toEntity
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.module.AppDatabase
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CookingStepRepository @Inject constructor(
    appDatabase: AppDatabase
) : BaseRepository<CookingStep, CookingStepUiModel, CookingStepDao>(appDatabase) {

    override val dao = appDatabase.cookingStepDao()

    override fun mapToUi(entity: CookingStep): CookingStepUiModel = entity.toUiModel()
    override fun mapToEntity(uiModel: CookingStepUiModel): CookingStep = uiModel.toEntity(recipeId = 0L)

    suspend fun getLocalIdByRemoteId(remoteId: Long): Long? = dao.getLocalIdByRemoteId(remoteId)
    suspend fun upsertWithRecipeId(uiModel: CookingStepUiModel, recipeId: Long): Long {
        val entity = uiModel.toEntity(recipeId = recipeId)
        return dao.upsert(entity)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}