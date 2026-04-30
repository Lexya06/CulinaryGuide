package com.github.lexya06.culinaryguide_fixed.model.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef

@Dao
abstract class RecipeIngredientXRefDao : BaseXRefDao<RecipeIngredientXRef>() {
    @Query("DELETE FROM recipes_m2m_ingredients WHERE rec_id = :firstId AND ingr_id = :secondId")
    abstract suspend fun unlink(firstId: Long, secondId: Long) : Int

    @Query("SELECT * FROM recipes_m2m_ingredients  WHERE rec_id = :firstId")
    abstract suspend fun getByFirstId(firstId: Long): List<RecipeIngredientXRef>

    @Query("SELECT * FROM recipes_m2m_ingredients WHERE ingr_id = :secondId")
    abstract suspend fun getBySecondId(secondId: Long): List<RecipeIngredientXRef>

    @Query("SELECT EXISTS(SELECT 1 FROM recipes_m2m_ingredients WHERE rec_id = :firstId AND ingr_id = :secondId)")
    abstract suspend fun existsByLinks(firstId: Long, secondId: Long): Boolean

    @Query("DELETE FROM recipes_m2m_ingredients WHERE rec_id = :firstId")
    abstract suspend fun deleteByFirstId(firstId: Long): Int

    @Query("DELETE FROM recipes_m2m_ingredients WHERE ingr_id = :secondId")
    abstract suspend fun deleteBySecondId(secondId: Long): Int

}