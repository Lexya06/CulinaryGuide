package com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeDto(
    val id: Long? = null,
    val name: String,
    @SerialName("descr") val description: String? = null,
    @SerialName("port_numb") val portions: Byte,
    val time: Long? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("sync_status") val syncStatus: SyncStatus = SyncStatus.SYNCED,

    @SerialName("cooking_steps") // Имя таблицы шагов в Supabase
    val cookingSteps: List<CookingStepDto> = emptyList(),

    @SerialName("recipes_m2m_ingredients") // Имя промежуточной таблицы
    val ingredientRefs: List<IngredientRefDto> = emptyList()
)