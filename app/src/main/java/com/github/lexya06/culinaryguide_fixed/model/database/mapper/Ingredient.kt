package com.github.lexya06.culinaryguide_fixed.model.database.mapper

import com.github.lexya06.culinaryguide_fixed.model.database.entity.Ingredient
import com.github.lexya06.culinaryguide_fixed.model.database.mapper.util.toSafeSyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientDto

fun Ingredient.toUiModel(amount: String?) = IngredientUiModel(
    id = id,
    name = name,
    description = description,
    imagePath = imagePath,
    amount = amount,
    syncStatus = syncStatus // Прямой проброс
)

fun IngredientUiModel.toEntity() = Ingredient(
    id = id,
    name = name,
    description = description,
    imagePath = imagePath,
    syncStatus = syncStatus // Прямой проброс
)

fun IngredientDto.toUiModel(amount: String?) = IngredientUiModel(
    id = id ?: 0,
    name = name,
    description = description,
    imagePath = imagePath,
    amount = amount,
    // Если статус с сервера пришел - берем его, если null - оставляем дефолтный SYNCED
    syncStatus = syncStatus.toSafeSyncStatus()
)

fun IngredientUiModel.toDto() = IngredientDto(
    id = if (id == 0L) null else id,
    name = name,
    description = description,
    imagePath = imagePath,
    syncStatus = syncStatus.name // Прямой проброс в строку
)