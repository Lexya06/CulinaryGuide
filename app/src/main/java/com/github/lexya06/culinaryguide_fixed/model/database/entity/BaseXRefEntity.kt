package com.github.lexya06.culinaryguide_fixed.model.database.entity

interface BaseXRefEntity<T: BaseXRefEntity<T>> {
    val firstId: Long
    val secondId: Long

    fun copyWithId(newFirstId: Long, newSecondId: Long) : T
}
