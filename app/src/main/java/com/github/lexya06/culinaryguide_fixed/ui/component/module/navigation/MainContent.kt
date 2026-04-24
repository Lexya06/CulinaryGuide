package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel.NavigationViewModel
import com.github.lexya06.culinaryguide_fixed.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(
    onMenuClick: () -> Unit,
    navViewModel: NavigationViewModel,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier
){
    Scaffold(
        topBar = {
            TopAppBar(

                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu))
                    }
                },
                title = {Text(stringResource(R.string.app_name))}
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Box(modifier = modifier
            .padding(paddingValues)
        ) {
            NavDisplay(
                backStack = navViewModel.currentStack,
                onBack = {navViewModel.goBack()},
                entryProvider = entryProvider,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                )
            )
        }
    }
}