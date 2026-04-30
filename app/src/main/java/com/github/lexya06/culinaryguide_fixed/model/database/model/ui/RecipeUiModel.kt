package com.github.lexya06.culinaryguide_fixed.model.database.model.ui

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus

data class RecipeUiModel(
    val id: Long = 0,
    val remoteId: Long? = null,
    val name: String,
    val description: String?,
    val portions: Byte,
    val time: Long?,
    val imagePath: String?,
    val steps: List<CookingStepUiModel> = emptyList(),
    val ingredients: List<IngredientUiModel> = emptyList(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isEditable: Boolean = true
)
