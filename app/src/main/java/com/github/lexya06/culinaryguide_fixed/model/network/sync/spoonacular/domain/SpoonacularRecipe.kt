package com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel

data class SpoonacularRecipe(
    val id: Long,
    val title: String,
    val image: String?,
    val readyInMinutes: Long, // В API приходят минуты
    val servings: Byte,
    val summary: String?,
    val extendedIngredients: List<SpoonacularIngredient>?,
    val analyzedInstructions: List<SpoonacularInstruction>?
)

fun SpoonacularRecipe.toUiModel() = RecipeUiModel(
    id = id,
    portions = servings,


    time = readyInMinutes * 60,

    imagePath = image,
    name = title,

    description = summary?.replace(Regex("<.*?>"), ""),

    ingredients = extendedIngredients?.map {
        it.toUiModel().copy(isEditable = true)
    } ?: emptyList(),

    steps = analyzedInstructions?.firstOrNull()?.steps?.map { spoonStep ->
        CookingStepUiModel(
            id = 0,
            stepNumber = spoonStep.number,
            description = spoonStep.step,
            imagePath = null
        )
    } ?: emptyList(),

    syncStatus = SyncStatus.SYNCED,
    isEditable = true
)