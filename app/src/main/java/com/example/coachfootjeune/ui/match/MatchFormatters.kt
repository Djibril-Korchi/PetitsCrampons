package com.example.coachfootjeune.ui.match

import java.util.Locale

fun formaterChrono(ms: Long): String {
    val secondes = ms.coerceAtLeast(0L) / 1_000L
    return String.format(Locale.ROOT, "%02d:%02d", secondes / 60, secondes % 60)
}

fun formaterCompteARebours(ms: Long): String {
    val secondes = (ms.coerceAtLeast(0L) + 999L) / 1_000L
    return String.format(Locale.ROOT, "%d:%02d", secondes / 60, secondes % 60)
}
