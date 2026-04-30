package com.github.lexya06.culinaryguide_fixed.model.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cooking_steps",
    indices = [
        Index(value = ["rec_id"]),
        Index(value = ["remote_id"], unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"], // Связь строго по локальному ID!
            childColumns = ["rec_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CookingStep(
    @PrimaryKey(autoGenerate = true)
    override val id: Long = 0,

    @ColumnInfo(name = "remote_id")
    var remoteId: Long? = null,

    @ColumnInfo(name = "rec_id")
    val recipeId: Long,

    @ColumnInfo(name = "step_numb")
    var stepNumber: Short,

    @ColumnInfo(name = "desсr")
    var description: String,

    @ColumnInfo(name = "image_path")
    var imagePath: String? = null
) : BaseEntity<CookingStep> {
    override fun copyWithId(newId: Long): CookingStep = this.copy(id = newId)
}


