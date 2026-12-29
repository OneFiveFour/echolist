package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import kotlin.time.Instant

@Composable
internal fun SettingsDatePicker(selectedDate: LocalDate?, onDateSelected: (LocalDate) -> Unit) {
    val defaultYearRange = DatePickerDefaults.YearRange
    var firstYear by rememberSaveable { mutableStateOf(defaultYearRange.first) }
    var lastYear by rememberSaveable { mutableStateOf(defaultYearRange.last) }
    val selectedYear = selectedDate?.year
    val yearRange = minOf(firstYear, selectedYear ?: firstYear)..maxOf(lastYear, selectedYear ?: lastYear)

    SideEffect {
        firstYear = yearRange.first
        lastYear = yearRange.last
    }

    val selectedDateMillis = selectedDate?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds()
    val pickerState = key(yearRange) {
        rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis, yearRange = yearRange)
    }
    val currentOnDateSelected by rememberUpdatedState(onDateSelected)

    // Keep the feature's selection authoritative, including dates adjusted by recurrence.
    val pickerAdapter = remember(pickerState) {
        object : DatePickerState by pickerState {
            override var selectedDateMillis: Long?
                get() = pickerState.selectedDateMillis
                set(value) {
                    if (value != null) {
                        currentOnDateSelected(Instant.fromEpochMilliseconds(value).toLocalDateTime(TimeZone.UTC).date)
                    }
                }
        }
    }

    LaunchedEffect(pickerState, selectedDateMillis) {
        if (pickerState.selectedDateMillis != selectedDateMillis) {
            pickerState.selectedDateMillis = selectedDateMillis
            if (selectedDateMillis != null) pickerState.displayedMonthMillis = selectedDateMillis
        }
    }

    DatePicker(
        state = pickerAdapter,
        modifier = Modifier.fillMaxWidth(),
        colors = DatePickerDefaults.colors(containerColor = EchoListTheme.materialColors.surface),
        title = null,
        headline = null,
        showModeToggle = false
    )
}
