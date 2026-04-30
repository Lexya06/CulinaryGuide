package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient

@Dao
abstract class CookingStepDao : BaseDao<CookingStep>() {

    @Query("DELETE FROM cooking_steps WHERE rec_id = :recipeId")
    abstract suspend fun deleteByRecipeId(recipeId: Long)

    @Query("DELETE FROM cooking_steps WHERE id = :cookId")
    abstract suspend fun deleteById(cookId: Long):Int


    @Query("UPDATE cooking_steps SET image_path = :newImagePath WHERE id = :stepId")
    abstract suspend fun updateImagePath(stepId: Long, newImagePath: String?)

    // ДОБАВЛЕНО: Поиск локального ID по серверному
    @Query("SELECT id FROM cooking_steps WHERE remote_id = :remoteId")
    abstract suspend fun getLocalIdByRemoteId(remoteId: Long): Long?
}