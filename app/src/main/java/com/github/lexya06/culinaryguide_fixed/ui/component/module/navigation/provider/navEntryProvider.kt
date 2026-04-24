package com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.provider

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.viewmodel.ScreenRegisterViewModel

@Composable
fun navEntryProvider(
    screenRegister: ScreenRegisterViewModel,
    navigate: (NavKey) -> Unit,
    goBack: () -> Unit
): (NavKey) -> NavEntry<NavKey> {
    return { route ->
        NavEntry(
            key = route,
            content = { screenRegister.getScreen(route, navigate, goBack) }
        )
    }
}

