package com.github.lexya06.culinaryguide_fixed.ui.settings.provider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.LanguageManager
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.language.LanguageViewModel


@Composable
fun LanguageProvider(
    viewModel: LanguageViewModel = hiltViewModel(),
    languageManager: LanguageManager,
    content: @Composable () -> Unit
){

    val sign by viewModel.dataValue.collectAsState()
    LaunchedEffect(sign) {
        languageManager.updateLocale(sign)}
    content()


}