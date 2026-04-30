package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.RecipeIngredientXRef
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeIngredientXRefUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeIngredientXRefDto

fun RecipeIngredientXRef.toUiModel() = RecipeIngredientXRefUiModel(
    recipeId = firstId,
    ingredientId = secondId,
    amount = amount
)

fun RecipeIngredientXRefUiModel.toEntity() = RecipeIngredientXRef(
    firstId = recipeId,
    secondId = ingredientId,
    amount = amount
)

fun RecipeIngredientXRefUiModel.toDto() = RecipeIngredientXRefDto(
    recipeId = recipeId,
    ingredientId = ingredientId,
    amount = amount
)

fun RecipeIngredientXRefDto.toUiModel() = RecipeIngredientXRefUiModel(
    recipeId = recipeId,
    ingredientId = ingredientId,
    amount = amount
)