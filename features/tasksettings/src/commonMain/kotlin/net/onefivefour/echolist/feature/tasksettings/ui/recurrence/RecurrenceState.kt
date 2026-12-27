package net.onefivefour.echolist.feature.tasksettings.ui.recurrence

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

internal sealed interface RecurrenceState {
    val interval: RecurrenceInterval

    data object Off : RecurrenceState {
        override val interval = RecurrenceInterval.Off
    }

    data class Daily(
        val selectedDays: Set<DayOfWeek> = emptySet()
    ) : RecurrenceState {
        override val interval = RecurrenceInterval.Daily
    }

    data class Weekly(
        val everyNWeeks: Int? = 1,
        val selectedDays: Set<DayOfWeek> = emptySet()
    ) : RecurrenceState {
        override val interval = RecurrenceInterval.Weekly
    }

    data class Monthly(
        val everyNMonths: Int? = 1,
        val dayOfMonth: Int? = 1
    ) : RecurrenceState {
        override val interval = RecurrenceInterval.Monthly
    }

    data object Yearly : RecurrenceState {
        override val interval = RecurrenceInterval.Yearly
    }
}

internal fun RecurrenceState.Weekly.selectedDaysOrDueWeekday(dueDate: LocalDate?): Set<DayOfWeek> =
    selectedDays.ifEmpty { dueDate?.let { setOf(it.dayOfWeek) }.orEmpty() }

internal fun toggleDay(days: Set<DayOfWeek>, day: DayOfWeek): Set<DayOfWeek> =
    if (day in days) days - day else days + day
