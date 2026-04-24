package com.github.lexya06.culinaryguide_fixed.ui.screen.recipesscreen.ui.util

import kotlin.time.Duration.Companion.seconds

fun formatTime(totalSeconds: Long): String {
    return totalSeconds.seconds.toComponents { d, h, m, s, _ ->
        listOf("${d}д", "${h}ч", "${m}м", "${s}с")
            .filter { !it.startsWith("0") }
            .joinToString(" ")
    }
}