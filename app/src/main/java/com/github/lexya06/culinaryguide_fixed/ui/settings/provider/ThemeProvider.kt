package com.github.lexya06.culinaryguide_fixed.ui.settings.provider

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.ThemeManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.theme.ThemeViewModel

@Composable
fun ThemeProvider(
    viewModel: ThemeViewModel = hiltViewModel(),
    themeManager: ThemeManager,
    content: @Composable () -> Unit
) {
    val isDark: Boolean by viewModel.dataValue.collectAsState()
    val colorScheme = remember(isDark){themeManager.getColorScheme(isDark)}
    val view = LocalView.current
    DisposableEffect(isDark) {
        themeManager.updateStatusBarColor(isDark, view)
        onDispose {  }
    }


    MaterialTheme(
        colorScheme = colorScheme
    ) {
        content()
    }

}