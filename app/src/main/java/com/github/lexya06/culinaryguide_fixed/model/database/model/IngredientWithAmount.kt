package com.github.lexya06.culinaryguide_fixed.model.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef

data class IngredientWithAmount(
    @Embedded val xref: RecipeIngredientXRef, // Тут лежит наш amount
    @Relation(
        parentColumn = "ingr_id",
        entityColumn = "id"
    )
    val ingredient: Ingredient
)