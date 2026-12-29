package net.onefivefour.echolist.feature.tasksettings.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal fun String.toLocalDateOrNull(): LocalDate? =
    runCatching { LocalDate.parse(this) }.getOrNull()

internal fun dueDateToUtcMillis(dueDate: String): Long? =
    dueDate
        .toLocalDateOrNull()
        ?.atStartOfDayIn(TimeZone.UTC)
        ?.toEpochMilliseconds()

internal fun utcMillisToDueDate(utcMillis: Long): String =
    Instant
        .fromEpochMilliseconds(utcMillis)
        .toLocalDateTime(TimeZone.UTC)
        .date
        .toString()