package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.rememberNavBackStack
import com.github.lexya06.culinaryguide_fixed.app.module.factory.NavigationStateFactoryProvider
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import dagger.hilt.android.EntryPointAccessors

@Composable
fun rememberNavigationState(
    startRoute: ITopRoute,
    allTopRoutes: Set<ITopRoute>
): NavigationState {
    val context = LocalContext.current
    val factory = remember {
       EntryPointAccessors.fromApplication(context.applicationContext,
           NavigationStateFactoryProvider::class.java).provideNavigationStateFactory()
    }

    val navBackStacks = allTopRoutes.associateWith { topRoute ->
        rememberNavBackStack(topRoute)
    }

    return remember{
        factory.create(navBackStacks, startRoute)
    }
}