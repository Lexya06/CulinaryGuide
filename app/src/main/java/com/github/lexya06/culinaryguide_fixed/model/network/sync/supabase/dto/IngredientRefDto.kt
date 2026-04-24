package com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class IngredientRefDto (
    val amount: String?,
    @SerializedName("ingredients")
    val ingredient: IngredientDto
)