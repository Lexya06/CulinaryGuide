package com.github.lexya06.culinaryguide_fixed.model.database.mapper.util

import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus

// Безопасный конвертер из строки в Enum для сетевых данных
fun String.toSafeSyncStatus(): SyncStatus {
    return try {
        SyncStatus.valueOf(this)
    } catch (e: Exception) {
        SyncStatus.SYNCED
    }
}