package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.github.lexya06.culinaryguide_fixed.ui.component.approute.toproute.ITopRoute
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.drawer.NavigationDrawer
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.provider.navEntryProvider
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.state.rememberNavigationState
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel.NavigationViewModel
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel.ScreenRegisterViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CulinaryGuideNavigation(
    modifier: Modifier = Modifier,
    viewModel: NavigationViewModel = hiltViewModel(),
    screenRegister: ScreenRegisterViewModel = hiltViewModel()
) {

    // Navigation state
    val navigationState = rememberNavigationState(
        startRoute = ITopRoute.Recipes,
        allTopRoutes = viewModel.allTopRoutes
    )
    viewModel.bind(navigationState)

    // Screen provider
    val entryProvider = navEntryProvider(screenRegister, navigationState::navigate, navigationState::goBack)

    // Drawer state
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // coroutine scope
    val scope = rememberCoroutineScope()

    // Handle back moves
    BackHandler(enabled = navigationState.canGoBack()) {
        navigationState.goBack()
    }



        NavigationDrawer(
            drawerState = drawerState,
            currentRoute = navigationState.currentTopLevel.value,
            navDrawerItems = viewModel.navDrawerItems,
            onNavigate = { route ->
                navigationState.navigate(route)
            },
            modifier = modifier
        ) {
            MainContent(
                onMenuClick = {
                    scope.launch { drawerState.open() }
                },
                entryProvider = entryProvider,
                navViewModel = viewModel,
                modifier = modifier
            )

        }




}