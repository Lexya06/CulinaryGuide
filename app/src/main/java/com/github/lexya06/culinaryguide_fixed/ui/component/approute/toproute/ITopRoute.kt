package com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface ITopRoute : NavKey{
    @Serializable
    data object Recipes : ITopRoute

    @Serializable
    data object Ingredients : ITopRoute


    @Serializable
    data object Settings : ITopRoute
}