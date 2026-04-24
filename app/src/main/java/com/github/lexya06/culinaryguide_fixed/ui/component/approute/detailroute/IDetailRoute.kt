package com.github.lexya06.culinaryguide_fixed.ui.component.approute.detailroute

import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.IAppRoute
import kotlinx.serialization.Serializable

sealed interface IDetailRoute: NavKey {
    val id: Long
    @Serializable
    data class Ingredient(override val id: Long) : IDetailRoute

    @Serializable
    data class Recipe(override val id: Long) : IDetailRoute

}