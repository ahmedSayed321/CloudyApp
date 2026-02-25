package com.example.cloudyapp.presentation.view.home

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle
import java.util.Locale

fun formatTimeFromTimestamp(timestamp: Long, timezone: Int, language: String): String {

    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)

    val locale = if (language == "ar") Locale("ar") else Locale.ENGLISH

    val formatter = DateTimeFormatter
        .ofPattern("h:mm a", locale)

    val formattedTime = formatter.format(instant.atZone(zone))

    return if (language == "ar") {
        val numberFormatter = NumberFormat.getInstance(Locale("ar"))
        formattedTime.map { char ->
            if (char.isDigit())
                numberFormatter.format(char.toString().toInt())[0]
            else char
        }.joinToString("")
    } else {
        formattedTime
    }
}


fun getShortDayFromTimestamp(timestamp: Long, timezone: Int, language: String): String {

    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val dayOfWeek = instant.atZone(zone).dayOfWeek

    val locale = if (language == "ar") Locale("ar") else Locale.ENGLISH

    return dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
}

fun formatNumberToArabic(num: Double): String {
    val arabicNum = NumberFormat.getInstance(Locale("ar")).format(num.toInt())
    return arabicNum
}

fun formatDate(
    timestamp: Long,
    timezone: Int,
    language: String
): String {

    val locale = when (language) {
        "ar" -> Locale("ar")
        "en" -> Locale.ENGLISH
        else -> Locale.getDefault()
    }

    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val instant = Instant.ofEpochSecond(timestamp)

    val formatter = DateTimeFormatter
        .ofPattern("EEE, dd MMM")
        .withLocale(locale)
        .withDecimalStyle(DecimalStyle.of(locale))

    return formatter.format(instant.atZone(zone))
}

fun getTemperatureSymbol(
    unit: String,
    language: String
): String {

    return when (unit) {
        "metric" -> {
            if (language == "ar") "مئوية" else "Celsius"
        }

        "imperial" -> {
            if (language == "ar") "فهرنهايت" else "Fahrenheit"
        }

        else -> {
            if (language == "ar") "كلفن" else "Kelvin"
        }
    }
}