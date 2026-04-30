package com.github.lexya06.culinaryguide_fixed.model.database.repository

import androidx.room.Query
import com.github.lexya06.culinaryguide_fixed.model.database.module.AppDatabase
import javax.inject.Inject
import javax.inject.Singleton
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef
import com.github.lexya06.culinaryguide_fixed.model.database.dao.RecipeIngredientXRefDao
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toEntity
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeIngredientXRefUiModel

@Singleton
class RecipeIngredientXRefRepository @Inject constructor(
    appDatabase: AppDatabase
) : BaseXRefRepository<RecipeIngredientXRef, RecipeIngredientXRefUiModel, RecipeIngredientXRefDao>(appDatabase){
    override val dao: RecipeIngredientXRefDao = appDatabase.recipeIngredientXRefDao()
    override fun mapToUi(entity: RecipeIngredientXRef): RecipeIngredientXRefUiModel = entity.toUiModel()
    override fun mapToEntity(uiModel: RecipeIngredientXRefUiModel): RecipeIngredientXRef = uiModel.toEntity()

    suspend fun unlink(firstId: Long, secondId: Long) = dao.unlink(firstId, secondId)
    suspend fun getByFirstId(firstId: Long): List<RecipeIngredientXRefUiModel> = dao.getByFirstId(firstId).map { it.toUiModel() }

    suspend fun getBySecondId(secondId: Long): List<RecipeIngredientXRefUiModel> = dao.getBySecondId(secondId).map { it.toUiModel() }

    suspend fun existsByLinks(firstId: Long, secondId: Long): Boolean = dao.existsByLinks(firstId, secondId)

    suspend fun deleteByFirstId(firstId: Long): Int = dao.deleteByFirstId(firstId)

    suspend fun deleteBySecondId(secondId: Long): Int = dao.deleteBySecondId(secondId)



}