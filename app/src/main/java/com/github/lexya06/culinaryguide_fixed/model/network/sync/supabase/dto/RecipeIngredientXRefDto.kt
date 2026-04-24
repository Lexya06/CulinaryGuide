package com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeIngredientXRefDto (
    @SerialName("rec_id") val recipeId: Long,
    @SerialName("ingr_id") val ingredientId: Long,
    val amount: String?
)