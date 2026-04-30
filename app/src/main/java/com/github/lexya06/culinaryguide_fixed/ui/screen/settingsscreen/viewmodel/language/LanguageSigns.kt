package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.language

import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general.ISign


enum class LanguageSigns(private val sign: String, override val resourceMean: Int) : ISign{
    ENGLISH("en", R.string.english_lang),
    RUSSIAN("ru", R.string.russian_lang),
    DEFAULT(ENGLISH.sign, ENGLISH.resourceMean);
    override fun toString(): String {
        return sign
    }
    companion object {
        fun fromString(sign: String): LanguageSigns {
            return entries.find { it.sign == sign } ?: DEFAULT
        }


        fun getMeansByOrdinal():List<Int>{
            return entries.filter { it != DEFAULT }.sortedBy { it.ordinal }.map { it.resourceMean }

        }

    }
}