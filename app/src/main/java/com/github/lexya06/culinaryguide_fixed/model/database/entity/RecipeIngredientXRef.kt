package com.github.lexya06.culinaryguide_fixed.model.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(primaryKeys = ["rec_id","ingr_id"],
    indices = [Index(value = ["rec_id"]), Index(value = ["ingr_id"])],
    tableName = "recipes_m2m_ingredients",
    foreignKeys = [ForeignKey(
        entity = Recipe::class,
        parentColumns = ["id"],
        childColumns = ["rec_id"],
        onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
        entity = Ingredient::class,
        parentColumns = ["id"],
        childColumns = ["ingr_id"],
        onDelete = ForeignKey.CASCADE
    )
    ])
data class RecipeIngredientXRef(
    @ColumnInfo(name = "rec_id")
    override val firstId: Long,

    @ColumnInfo(name = "ingr_id")
    override val secondId: Long,

    val amount: String?
): BaseXRefEntity<RecipeIngredientXRef> {
    override fun copyWithId(
        newFirstId: Long,
        newSecondId: Long
    ): RecipeIngredientXRef = this.copy(firstId = newFirstId, secondId = newSecondId)
}