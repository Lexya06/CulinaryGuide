package com.github.lexya06.culinaryguide_fixed.model.database.model.ui

data class RecipeIngredientXRefUiModel (
    val recipeId: Long,
    val ingredientId: Long,
    val amount: String?
) {
}