package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientBaseDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientDto

fun Ingredient.toUiModel(amount: String?) = IngredientUiModel(
    id = id,
    remoteId = remoteId,
    name = name,
    description = description,
    imagePath = imagePath,
    amount = amount,
    syncStatus = syncStatus
)

fun IngredientUiModel.toEntity() = Ingredient(
    id = id,
    remoteId = remoteId,
    name = name,
    description = description,
    imagePath = imagePath,
    syncStatus = syncStatus
)

fun IngredientDto.toUiModel(amount: String?) = IngredientUiModel(
    id = 0, // У серверных данных еще нет локального ID!
    remoteId = id, // ID с сервера уходит в remoteId
    name = name,
    description = description,
    imagePath = imagePath,
    amount = amount,
    syncStatus = syncStatus
)

fun IngredientUiModel.toDto() = IngredientDto(
    id = remoteId, // Отправляем серверу его же ID (или null для новых)
    name = name,
    description = description,
    imagePath = imagePath,
    syncStatus = syncStatus
)

fun IngredientDto.toBaseDto(): IngredientBaseDto {
    return IngredientBaseDto(
        id = this.id,
        name = this.name,
        description = this.description,
        imagePath = this.imagePath,
        syncStatus = this.syncStatus
    )
}