package com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CookingStepDto (
    val id: Long? = null,
    @SerialName("rec_id") val recipeId: Long,
    @SerialName("step_numb") val stepNumber: Short,
    @SerialName("descr") val description: String,
    @SerialName("image_path") val imagePath: String? = null
    )