package com.github.lexya06.culinaryguide_fixed.model.database.model.ui

data class CookingStepUiModel(
    val id: Long = 0,
    val remoteId: Long? = null,
    val stepNumber: Short,
    val description: String,
    val imagePath: String?
)