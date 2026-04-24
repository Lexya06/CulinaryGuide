package com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular.domain

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel

data class SpoonacularIngredient(
    val id: Long,
    val name: String,
    val amount: Double,
    val unit: String?,
    val image: String?
)

fun SpoonacularIngredient.toUiModel() = IngredientUiModel(
    id = id, name = name, description = null,
    imagePath = image?.let { "https://spoonacular.com/cdn/ingredients_100x100/$it" },
    amount = if (unit.isNullOrBlank()) "$amount" else "$amount $unit",
    syncStatus = SyncStatus.SYNCED,
    isEditable = true
)