package com.github.lexya06.culinaryguide_fixed.ui.settings.manager

import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.core.view.WindowCompat
import com.github.lexya06.culinaryguide_fixed.ui.theme.ThemeColors
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class ThemeManager @Inject constructor(
    private val themeColors: ThemeColors
) {

    fun getColorScheme(isDark: Boolean): ColorScheme {
        return if (isDark) themeColors.darkColorScheme else themeColors.lightColorScheme
    }

    fun updateStatusBarColor(isDark: Boolean, view: View){
        val window = (view.context as ComponentActivity).window
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
    }
}