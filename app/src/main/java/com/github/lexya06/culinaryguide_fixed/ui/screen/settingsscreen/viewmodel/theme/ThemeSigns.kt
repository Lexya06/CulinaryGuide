package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.theme

import com.github.lexya06.culinaryguide_fixed.R

enum class ThemeSigns(private val sign: Boolean, val resourceMean: Int) {
    DARK(true, R.string.dark_theme),
    LIGHT(false, R.string.light_theme),
    DEFAULT(LIGHT.sign, LIGHT.resourceMean);
    fun toLogic(): Boolean {
        return sign
    }
    companion object {
        fun fromLogic(sign: Boolean): ThemeSigns {
            return entries.find { it.sign == sign } ?: DEFAULT
        }


        fun getMeansByOrdinal():List<Int>{
            return entries.filter { it != DEFAULT }.sortedBy { it.ordinal }.map { it.resourceMean }

        }

    }
}