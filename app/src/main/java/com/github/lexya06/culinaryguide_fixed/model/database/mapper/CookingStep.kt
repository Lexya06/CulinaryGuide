package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.CookingStepDto

fun CookingStep.toUiModel() = CookingStepUiModel(
    id = id, stepNumber = stepNumber, description = description, imagePath = imagePath
)

fun CookingStepUiModel.toEntity(recipeId: Long) = CookingStep(
    id = id, recipeId = recipeId, stepNumber = stepNumber, description = description, imagePath = imagePath
)

fun CookingStepDto.toUiModel() = CookingStepUiModel(
    id = id ?: 0, stepNumber = stepNumber, description = description, imagePath = imagePath
)

fun CookingStepUiModel.toDto(recipeId: Long = 0L) = CookingStepDto(
    id = if (id == 0L) null else id,
    recipeId = recipeId,
    stepNumber = stepNumber, // DTO ожидает Short
    description = description,
    imagePath = imagePath
)