package com.example.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeUtil {
    private val indonesianLocale = Locale("id", "ID")

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun nowDownloadTimestamp(): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", indonesianLocale).format(Date())

    fun todayDisplayLong(): String =
        SimpleDateFormat("dd MMMM yyyy", indonesianLocale).format(Date())

    fun formatIsoToDisplay(iso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = parser.parse(iso) ?: return iso
            SimpleDateFormat("dd MMM yyyy", indonesianLocale).format(parsed)
        } catch (_: Exception) {
            iso
        }
    }

    fun greetingForHour(hour24: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)): String {
        return when (hour24) {
            in 4..10 -> "Selamat pagi"
            in 11..14 -> "Selamat siang"
            in 15..18 -> "Selamat sore"
            else -> "Selamat malam"
        }
    }
}
