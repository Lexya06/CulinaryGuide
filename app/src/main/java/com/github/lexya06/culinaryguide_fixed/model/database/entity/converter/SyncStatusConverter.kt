package com.github.lexya06.culinaryguide_fixed.model.database.entity.converter

import androidx.room.TypeConverter
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus

class SyncStatusConverter {
    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = enumValueOf(value)
}