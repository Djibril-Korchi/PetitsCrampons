package com.example.coachfootjeune.ui.history

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val matchDateFormatter = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH)

fun formatMatchDate(date: LocalDate): String =
    date.format(matchDateFormatter).replaceFirstChar { it.titlecase(Locale.FRENCH) }
