package com.github.lexya06.culinaryguide_fixed.ui.settings.provider

import androidx.compose.runtime.Composable
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.LanguageManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.ThemeManager

@Composable
fun AppProviders(
    themeManager: ThemeManager,
    languageManager: LanguageManager,
    content: @Composable () -> Unit
){
    ThemeProvider(
        themeManager= themeManager,
    ) {
        LanguageProvider(
            languageManager = languageManager,
            content = content
        )
    }
}