package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.CookingStep
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.CookingStepBaseDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.CookingStepDto

fun CookingStep.toUiModel() = CookingStepUiModel(
    id = id,
    remoteId = remoteId,
    stepNumber = stepNumber,
    description = description,
    imagePath = imagePath
)

fun CookingStepUiModel.toEntity(recipeId: Long) = CookingStep(
    id = id,
    remoteId = remoteId,
    recipeId = recipeId,
    stepNumber = stepNumber,
    description = description,
    imagePath = imagePath
)

fun CookingStepDto.toUiModel() = CookingStepUiModel(
    id = 0,
    remoteId = id,
    stepNumber = stepNumber,
    description = description,
    imagePath = imagePath
)

fun CookingStepUiModel.toDto(recipeRemoteId: Long = 0L) = CookingStepDto(
    id = remoteId,
    recipeId = recipeRemoteId,
    stepNumber = stepNumber,
    description = description,
    imagePath = imagePath
)

fun CookingStepDto.toBaseDto(): CookingStepBaseDto {
    return CookingStepBaseDto(
        id = this.id,
        recipeId = this.recipeId,
        stepNumber = this.stepNumber,
        description = this.description,
        imagePath = this.imagePath
    )
}