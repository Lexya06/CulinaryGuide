package com.github.lexya06.culinaryguide_fixed.ui.settings.manager

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.DisposableEffectResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.CulinaryGuideApp
import com.github.lexya06.culinaryguide_fixed.MainActivity
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageManager @Inject constructor(
) {
    var lastApplied : String? = null
       private set

    fun updateLocale(sign: String) {
        if (sign != lastApplied){
            val localeList = LocaleListCompat.forLanguageTags(sign)
            AppCompatDelegate.setApplicationLocales(localeList)
            lastApplied = sign
        }

    }

}