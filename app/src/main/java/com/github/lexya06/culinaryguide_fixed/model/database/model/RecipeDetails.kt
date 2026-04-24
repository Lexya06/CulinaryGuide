package com.github.lexya06.culinaryguide_fixed.model.database.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef

data class RecipeDetails(
    @Embedded val recipe: Recipe,
    @Relation(
        parentColumn = "id",
        entityColumn = "rec_id"
    )
    val cookingSteps: List<CookingStep>,

    @Relation(
        entity = RecipeIngredientXRef::class, // ЯВНО указываем таблицу-источник
        parentColumn = "id",                 // ID из таблицы Recipe
        entityColumn = "rec_id"              // ID рецепта в таблице XRef
    )
    val ingredientsWithAmount: List<IngredientWithAmount>

)