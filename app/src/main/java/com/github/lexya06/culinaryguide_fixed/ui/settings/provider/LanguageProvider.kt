package com.github.lexya06.culinaryguide_fixed.ui.settings.provider

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.DisposableEffectScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.LanguageManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageViewModel
import kotlinx.coroutines.flow.MutableStateFlow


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