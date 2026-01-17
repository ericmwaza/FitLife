package com.fitlife.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

object DateUtils {

    private val zoneId: ZoneId = ZoneId.systemDefault()

    fun LocalDate.toEpochMilli(): Long {
        return this.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun Long.toLocalDate(): LocalDate {
        return Instant.ofEpochMilli(this).atZone(zoneId).toLocalDate()
    }

    fun Long.toLocalDateTime(): LocalDateTime {
        return Instant.ofEpochMilli(this).atZone(zoneId).toLocalDateTime()
    }

    fun LocalDate.formatShort(): String {
        return this.format(DateTimeFormatter.ofPattern("MMM d"))
    }

    fun LocalDate.formatFull(): String {
        return this.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
    }

    fun LocalDate.getWeekStartDate(): LocalDate {
        val weekFields = WeekFields.of(Locale.getDefault())
        return this.with(weekFields.dayOfWeek(), 1)
    }

    fun LocalDate.getDayOfWeekNumber(): Int {
        return this.dayOfWeek.value // 1 = Monday, 7 = Sunday
    }
}
