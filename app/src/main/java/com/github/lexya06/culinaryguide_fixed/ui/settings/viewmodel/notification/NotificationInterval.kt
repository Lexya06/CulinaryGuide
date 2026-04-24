package com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.notification

import androidx.annotation.StringRes
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.general.ISign
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageSigns
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageSigns.DEFAULT

enum class NotificationInterval(val timeInMillis: Long, override val resourceMean: Int) : ISign {
    OFF(0L, R.string.notif_off),
    MIN_15(15 * 60 * 1000L, R.string.notif_15_min),
    HOUR_1(60 * 60 * 1000L, R.string.notif_1_hour),
    HOUR_3(3 * 60 * 60 * 1000L, R.string.notif_3_hour),
    DAY_1(24 * 60 * 60 * 1000L, R.string.notif_1_day),
    DEFAULT(OFF.timeInMillis, OFF.resourceMean);

    companion object {
        fun fromInterval(sign: Long): NotificationInterval {
            return NotificationInterval.entries.find { it.timeInMillis == sign } ?: DEFAULT
        }


        fun getMeansByOrdinal():List<Int>{
            return NotificationInterval.entries.filter { it != DEFAULT }.sortedBy { it.ordinal }.map { it.resourceMean }

        }

    }

}