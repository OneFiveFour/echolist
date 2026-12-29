@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_choose_year
import net.onefivefour.echolist.feature.tasksettings.resources.settings_clear_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_date_short
import net.onefivefour.echolist.feature.tasksettings.resources.settings_date_full
import net.onefivefour.echolist.feature.tasksettings.resources.settings_month_and_year
import net.onefivefour.echolist.feature.tasksettings.resources.settings_month_names
import net.onefivefour.echolist.feature.tasksettings.resources.settings_no_due_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_due_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_next_month
import net.onefivefour.echolist.feature.tasksettings.resources.settings_previous_month
import net.onefivefour.echolist.feature.tasksettings.resources.settings_weekdays
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@Composable
internal fun SettingsDueDate(
    selectedDate: LocalDate?,
    dueDateLabel: String,
    onDateSelected: (Long) -> Unit,
    onDateCleared: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSection(
        number = "01",
        label = stringResource(Res.string.settings_due_date),
        value = dueDateLabel,
        modifier = modifier,
        action = {
            if (selectedDate != null) {
                Button(
                    onClick = onDateCleared,
                    shape = EchoListTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EchoListTheme.materialColors.surfaceVariant,
                        contentColor = EchoListTheme.materialColors.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(
                        horizontal = EchoListTheme.dimensions.m,
                        vertical = EchoListTheme.dimensions.xs
                    )
                ) {
                    Text(
                        stringResource(Res.string.settings_clear_date),
                        style = EchoListTheme.typography.labelSmall
                    )
                }
            }
        }
    ) {
        SettingsCalendar(selectedDate, onDateSelected)
    }
}

@Composable
private fun SettingsCalendar(
    selectedDate: LocalDate?,
    onDateSelected: (Long) -> Unit
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var displayedMonthKey by rememberSaveable {
        mutableStateOf((selectedDate ?: today).startOfMonth().toString())
    }
    val displayedMonth = LocalDate.parse(displayedMonthKey)
    val previousMonth = displayedMonth.plus(-1, DateTimeUnit.MONTH)
    val nextMonth = displayedMonth.plus(1, DateTimeUnit.MONTH)
    val defaultYearRange = DatePickerDefaults.YearRange
    val selectedYear = selectedDate?.year ?: displayedMonth.year
    val yearRange = minOf(defaultYearRange.first, selectedYear)..maxOf(defaultYearRange.last, selectedYear)
    var isYearPickerVisible by rememberSaveable { mutableStateOf(false) }
    var lastSelectedDate by rememberSaveable { mutableStateOf(selectedDate?.toString()) }

    LaunchedEffect(selectedDate) {
        val selectedDateKey = selectedDate?.toString()
        if (selectedDateKey != lastSelectedDate && selectedDate != null) {
            displayedMonthKey = selectedDate.startOfMonth().toString()
        }
        lastSelectedDate = selectedDateKey
    }

    fun showMonth(date: LocalDate) {
        displayedMonthKey = date.startOfMonth().toString()
        isYearPickerVisible = false
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = EchoListTheme.dimensions.l, vertical = EchoListTheme.dimensions.m)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { showMonth(previousMonth) },
                enabled = previousMonth.year in yearRange
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(Res.string.settings_previous_month),
                    modifier = Modifier.size(EchoListTheme.dimensions.xl)
                )
            }
            val chooseYearLabel = stringResource(Res.string.settings_choose_year)
            TextButton(
                onClick = { isYearPickerVisible = !isYearPickerVisible },
                modifier = Modifier.weight(1f).semantics { contentDescription = chooseYearLabel }
            ) {
                Text(
                    text = stringResource(
                        Res.string.settings_month_and_year,
                        stringArrayResource(Res.array.settings_month_names)[displayedMonth.month.ordinal],
                        displayedMonth.year
                    ),
                    style = EchoListTheme.typography.titleSmall,
                    color = EchoListTheme.materialColors.onSurface
                )
            }
            IconButton(
                onClick = { showMonth(nextMonth) },
                enabled = nextMonth.year in yearRange
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(Res.string.settings_next_month),
                    modifier = Modifier.size(EchoListTheme.dimensions.xl)
                )
            }
        }

        if (isYearPickerVisible) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = rememberLazyGridState(initialFirstVisibleItemIndex = displayedMonth.year - yearRange.first),
                modifier = Modifier.fillMaxWidth().height(EchoListTheme.dimensions.xxxl * 5).selectableGroup()
            ) {
                items(yearRange.toList()) { year ->
                    Box(
                        modifier = Modifier.height(EchoListTheme.dimensions.xxxl)
                            .clip(EchoListTheme.shapes.small)
                            .selectable(
                                selected = year == displayedMonth.year,
                                role = Role.RadioButton,
                                onClick = { showMonth(LocalDate(year, displayedMonth.month, 1)) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = year.toString(),
                            style = EchoListTheme.typography.labelLarge,
                            color = if (year == displayedMonth.year) {
                                EchoListTheme.echoListColorScheme.taskColor
                            } else {
                                EchoListTheme.materialColors.onSurface
                            }
                        )
                    }
                }
            }
        } else {
            MonthDays(
                displayedMonth = displayedMonth,
                today = today,
                selectedDate = selectedDate,
                onDateSelected = onDateSelected
            )
        }
    }
}

@Composable
private fun MonthDays(
    displayedMonth: LocalDate,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDateSelected: (Long) -> Unit
) {
    val weekdays = stringArrayResource(Res.array.settings_weekdays)
    val monthNames = stringArrayResource(Res.array.settings_month_names)
    val startOffset = displayedMonth.dayOfWeek.ordinal
    val dayCount = displayedMonth.daysUntil(displayedMonth.plus(1, DateTimeUnit.MONTH))
    val weekCount = (startOffset + dayCount + DayOfWeek.entries.lastIndex) / DayOfWeek.entries.size

    Row(Modifier.fillMaxWidth()) {
        weekdays.forEach { day ->
            Box(
                modifier = Modifier.weight(1f).height(EchoListTheme.dimensions.xl).semantics { contentDescription = day },
                contentAlignment = Alignment.Center
            ) {
                Text(day.take(1), style = EchoListTheme.typography.labelSmall, color = EchoListTheme.materialColors.onSurfaceVariant)
            }
        }
    }

    Column(Modifier.selectableGroup()) {
        repeat(weekCount) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(DayOfWeek.entries.size) { column ->
                    val day = week * DayOfWeek.entries.size + column - startOffset + 1
                    if (day in 1..dayCount) {
                        val date = LocalDate(displayedMonth.year, displayedMonth.month, day)
                        val isSelected = date == selectedDate
                        val description = stringResource(
                            Res.string.settings_date_full,
                            weekdays[date.dayOfWeek.ordinal],
                            monthNames[date.month.ordinal],
                            date.day,
                            date.year
                        )
                        Box(
                            modifier = Modifier.weight(1f).padding(EchoListTheme.dimensions.xxs)
                                .height(EchoListTheme.dimensions.xxxl - EchoListTheme.dimensions.xs)
                                .clip(EchoListTheme.shapes.small)
                                .then(if (isSelected) Modifier.background(EchoListTheme.echoListColorScheme.taskColor) else Modifier)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { onDateSelected(date.utcMillis()) }
                                )
                                .semantics { contentDescription = description },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(),
                                style = EchoListTheme.typography.labelMedium,
                                color = when {
                                    isSelected -> EchoListTheme.materialColors.onPrimary
                                    date == today -> EchoListTheme.echoListColorScheme.taskColor
                                    else -> EchoListTheme.materialColors.onSurface
                                }
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun LocalDate.utcMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

private fun LocalDate.startOfMonth(): LocalDate = LocalDate(year, month, 1)

@Composable
internal fun settingsDueDateLabel(date: LocalDate?): String {
    if (date == null) return stringResource(Res.string.settings_no_due_date)

    val weekday = stringArrayResource(Res.array.settings_weekdays)[date.dayOfWeek.ordinal]
    val month = stringArrayResource(Res.array.settings_month_names)[date.month.ordinal]
    return stringResource(Res.string.settings_date_short, weekday.take(3), month.take(3), date.day)
}
