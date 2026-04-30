package com.github.lexya06.culinaryguide_fixed.model.database.model.ui

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus

data class IngredientUiModel(
    val id: Long = 0,
    val remoteId: Long? = null,
    val name: String,
    val description: String?,
    val imagePath: String?,
    val amount: String? = null,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val isEditable: Boolean = true
)