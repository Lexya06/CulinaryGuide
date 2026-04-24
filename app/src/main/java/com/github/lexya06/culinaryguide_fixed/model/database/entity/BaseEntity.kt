package com.github.lexya06.culinaryguide_fixed.model.database.entity

interface BaseEntity<T: BaseEntity<T>> {
    val id: Long
    fun copyWithId(newId: Long) : T
}