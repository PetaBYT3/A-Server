package com.a.server.data.mapper

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.time.Instant

private val shortMonths = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

fun Long?.toFormattedDuration(): String {
    if (this == null || this <= 0) {
        return "00:00:00, 00 Days"
    }

    val totalSeconds = this / 1000

    val hours = (totalSeconds % 86400) / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val days = totalSeconds / 86400

    val formattedHours = hours.toString().padStart(2, '0')
    val formattedMinutes = minutes.toString().padStart(2, '0')
    val formattedSeconds = seconds.toString().padStart(2, '0')
    val formattedDays = days.toString().padStart(2, '0')

    return "$formattedHours:$formattedMinutes:$formattedSeconds, $formattedDays Days"
}

fun Long?.toFormattedDate(
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): String {
    if (this == null) {
        return "Unknown"
    }

    val localDateTime = Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone)
    val monthName = shortMonths[localDateTime.monthNumber - 1]
    val day = localDateTime.dayOfMonth.toString().padStart(2, '0')
    val year = localDateTime.year

    return "$monthName $day $year"
}

fun Long?.toFormattedDateTime(
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): String {
    if (this == null) {
        return "Unknown"
    }

    val localDateTime = Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone)
    val monthName = shortMonths[localDateTime.monthNumber - 1]
    val day = localDateTime.dayOfMonth.toString().padStart(2, '0')
    val year = localDateTime.year
    val hour = localDateTime.hour.toString().padStart(2, '0')
    val minute = localDateTime.minute.toString().padStart(2, '0')

    return "$monthName $day $year $hour:$minute"
}

fun Long.toReadableSize(decimals: Int = 2): String {
    if (this <= 0) return "0.00 B"

    val bytes = this.toDouble()
    val k = 1024.0
    val units = arrayOf("B", "KB", "MB", "GB", "TB", "PB")

    val i = (kotlin.math.log10(bytes) / kotlin.math.log10(k)).toInt().coerceIn(0, units.lastIndex)
    val value = bytes / k.pow(i.toDouble())

    return "${value.format(decimals)} ${units[i]}"
}

private fun Double.format(digits: Int): String {
    var multiplier = 1.0
    repeat(digits) { multiplier *= 10.0 }

    val rounded = (this * multiplier).roundToLong()
    val integerPart = rounded / multiplier.toLong()
    val decimalPart = kotlin.math.abs(rounded % multiplier.toLong())

    val decimalString = decimalPart.toString().padStart(digits, '0')

    return "$integerPart.$decimalString"
}