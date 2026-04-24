package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.Recipe
import com.github.lexya06.culinaryguide_fixed.model.database.model.RecipeDetails
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientRefDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeDto

fun RecipeDetails.toUiModel(): RecipeUiModel {
    val ingredientsUi = ingredientsWithAmount.map { ingredientWithAmount ->
        ingredientWithAmount.ingredient.toUiModel(ingredientWithAmount.xref.amount)
    }

    return RecipeUiModel(
        id = recipe.id,
        name = recipe.name,
        description = recipe.description,
        portions = recipe.portions,
        time = recipe.time,
        imagePath = recipe.imagePath,
        steps = cookingSteps.map { it.toUiModel() },
        ingredients = ingredientsUi
    )
}

fun RecipeUiModel.toEntity() = Recipe(
    id = id,
    portions = portions,
    time = time,
    imagePath = imagePath,
    name = name,
    description = description
)

fun RecipeDto.toUiModel(): RecipeUiModel {
    val ingredientsUi = ingredientRefs.map { ingredientRef ->
        ingredientRef.ingredient.toUiModel(ingredientRef.amount)
    }

    return RecipeUiModel(
        id = id ?: 0,
        name = name,
        description = description,
        portions = portions,
        time = time,
        imagePath = imagePath,
        steps = cookingSteps.map { it.toUiModel() },
        ingredients = ingredientsUi
    )
}

fun RecipeUiModel.toDto() = RecipeDto(
    id = if (id == 0L) null else id,
    name = name,
    description = description,
    portions = portions,
    time = time,
    imagePath = imagePath,
    cookingSteps = steps.map { it.toDto(this.id) },
    ingredientRefs = ingredients.map { ingredientUi ->
        IngredientRefDto(
            amount = ingredientUi.amount,
            ingredient = ingredientUi.toDto()
        )
    }
)