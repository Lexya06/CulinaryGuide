package com.github.lexya06.culinaryguide_fixed.model.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recipes",
    indices = [
        Index(value = ["name"]),
        Index(value = ["remote_id"], unique = true)
    ]
)
data class Recipe(
    @PrimaryKey(autoGenerate = true)
    override val id: Long = 0,

    @ColumnInfo(name = "remote_id")
    var remoteId: Long? = null,

    @ColumnInfo(name = "port_numb")
    var portions: Byte = 1,

    var time: Long?,

    @ColumnInfo(name = "image_path")
    var imagePath: String?,

    var name: String,

    @ColumnInfo(name = "descr")
    var description: String?,

    @ColumnInfo(name = "sync_status")
    var syncStatus: SyncStatus = SyncStatus.PENDING_CREATE
): BaseEntity<Recipe> {
    override fun copyWithId(newId: Long): Recipe = this.copy(id = newId)
}