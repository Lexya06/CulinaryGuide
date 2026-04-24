package com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel

data class SpoonacularIngredientDTO(
    val id: Long,
    val name: String,
    val image: String?
)
fun SpoonacularIngredientDTO.toUiModel() = IngredientUiModel(
    id = id,
    name = name,
    description = null,
    imagePath = image?.let { "https://spoonacular.com/cdn/ingredients_100x100/$it" },
    amount = null,
    syncStatus = SyncStatus.SYNCED,
    isEditable = false
)