package com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IngredientRefDto (
    val amount: String?,
    @SerialName("ingredients")
    val ingredient: IngredientDto
)