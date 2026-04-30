package com.github.lexya06.culinaryguide_fixed.model.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "ingredients",
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["remote_id"], unique = true) // Индекс для быстрого поиска
    ]
)
data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    override val id: Long = 0,

    @ColumnInfo(name = "remote_id")
    var remoteId: Long? = null,

    var name: String,

    @ColumnInfo(name = "descr")
    var description: String? = null,

    @ColumnInfo(name = "image_path")
    var imagePath: String? = null,

    @ColumnInfo(name = "sync_status")
    var syncStatus: SyncStatus = SyncStatus.PENDING_CREATE
) : BaseEntity<Ingredient> {
    override fun copyWithId(newId: Long): Ingredient = this.copy(id = newId)
}