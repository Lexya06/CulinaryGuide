package com.github.lexya06.culinaryguide_fixed.ui.settings.manager

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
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