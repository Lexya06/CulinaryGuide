package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.drawer.NavDrawerItem
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.state.NavigationState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor() : ViewModel() {

    private var _navigationState: NavigationState? = null
    private val navigationState: NavigationState
        get() = _navigationState ?: error("NavigationState not bound")


    val navDrawerItems = listOf(
        NavDrawerItem(ITopRoute.Recipes, R.string.main, Icons.AutoMirrored.Filled.MenuBook),
        NavDrawerItem(ITopRoute.Ingredients, R.string.ingredients, Icons.Default.ShoppingCart),
        NavDrawerItem(ITopRoute.Settings, R.string.settings, Icons.Default.Settings),
    )

    val allTopRoutes = setOf(
        ITopRoute.Recipes,
        ITopRoute.Ingredients,
        ITopRoute.Settings
    )

    // bind NavigationState
    fun bind(navigationState: NavigationState) {
        _navigationState = navigationState
    }

    // proxy methods (wrapper)
    fun navigate(route: NavKey) {
        navigationState.navigate(route)
    }

    fun goBack() {
        navigationState.goBack()
    }

    fun canGoBack(): Boolean = navigationState.canGoBack()

    // Getters for navigation state
    val currentTopLevel: ITopRoute
        get() = navigationState.currentTopLevel.value

    val currentStack: NavBackStack<NavKey>
        get() = navigationState.getCurrentStack()
}