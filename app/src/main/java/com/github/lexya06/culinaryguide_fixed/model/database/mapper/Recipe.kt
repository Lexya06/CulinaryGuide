package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.model.RecipeDetails
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientRefDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeBaseDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeDto

fun RecipeDetails.toUiModel(): RecipeUiModel {
    val ingredientsUi = ingredientsWithAmount.map { ingredientWithAmount ->
        ingredientWithAmount.ingredient.toUiModel(ingredientWithAmount.xref.amount)
    }

    return RecipeUiModel(
        id = recipe.id,
        remoteId = recipe.remoteId,
        name = recipe.name,
        description = recipe.description,
        portions = recipe.portions,
        time = recipe.time,
        imagePath = recipe.imagePath,
        syncStatus = recipe.syncStatus,
        steps = cookingSteps.map { it.toUiModel() },
        ingredients = ingredientsUi
    )
}

fun RecipeUiModel.toEntity() = Recipe(
    id = id,
    remoteId = remoteId,
    portions = portions,
    time = time,
    imagePath = imagePath,
    name = name,
    description = description,
    syncStatus = syncStatus
)

fun RecipeDto.toUiModel(): RecipeUiModel {
    val ingredientsUi = ingredientRefs.map { ingredientRef ->
        ingredientRef.ingredient.toUiModel(ingredientRef.amount)
    }

    return RecipeUiModel(
        id = 0L, // Генерируется Room
        remoteId = id, // Из DTO берем как remoteId
        name = name,
        description = description,
        portions = portions,
        time = time,
        imagePath = imagePath,
        steps = cookingSteps.map { it.toUiModel() },
        ingredients = ingredientsUi,
        syncStatus = syncStatus
    )
}

fun RecipeUiModel.toDto() = RecipeDto(
    id = remoteId,
    name = name,
    description = description,
    portions = portions,
    time = time,
    imagePath = imagePath,
    cookingSteps = steps.map { it.toDto(this.remoteId ?: 0L) }, // Шаги привязываем к remoteId рецепта
    ingredientRefs = ingredients.map { ingredientUi ->
        IngredientRefDto(
            amount = ingredientUi.amount,
            ingredient = ingredientUi.toDto()
        )
    },
    syncStatus = syncStatus
)

fun RecipeDto.toBaseDto(): RecipeBaseDto {
    return RecipeBaseDto(
        id = this.id,
        name = this.name,
        description = this.description,
        portions = this.portions,
        time = this.time,
        imagePath = this.imagePath,
        syncStatus = this.syncStatus
    )
}