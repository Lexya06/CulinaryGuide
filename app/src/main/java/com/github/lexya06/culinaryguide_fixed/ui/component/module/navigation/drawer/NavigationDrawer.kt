package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.drawer

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import kotlinx.coroutines.launch

@Composable
fun NavigationDrawer(
    currentRoute: ITopRoute,
    navDrawerItems: Collection<NavDrawerItem>,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavDrawerContent(
                navDrawerItems = navDrawerItems,
                route = currentRoute,
                onItemClick = { drawerItem -> onNavigate(drawerItem.route) },
                afterItemClick = {
                    scope.launch {
                        drawerState.close()
                    }
                },
                )

        },
        modifier = modifier
    ) {
        content()
    }
}