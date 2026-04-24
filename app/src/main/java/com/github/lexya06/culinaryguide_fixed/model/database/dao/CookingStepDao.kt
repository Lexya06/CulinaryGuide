package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient

@Dao
abstract class CookingStepDao : BaseDao<CookingStep>() {

    @Query("DELETE FROM cooking_steps WHERE rec_id = :recipeId")
    abstract suspend fun deleteByRecipeId(recipeId: Long)

    @Query("UPDATE cooking_steps SET image_path = :newImagePath WHERE id = :stepId")
    abstract suspend fun updateImagePath(stepId: Long, newImagePath: String?)
}