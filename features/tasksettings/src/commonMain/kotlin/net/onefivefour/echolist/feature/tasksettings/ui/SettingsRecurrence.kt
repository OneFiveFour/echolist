package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.DayOfWeek
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_day_of_month
import net.onefivefour.echolist.feature.tasksettings.resources.settings_day_of_month_required
import net.onefivefour.echolist.feature.tasksettings.resources.settings_due_date_required
import net.onefivefour.echolist.feature.tasksettings.resources.settings_month_count
import net.onefivefour.echolist.feature.tasksettings.resources.settings_positive_interval_required
import net.onefivefour.echolist.feature.tasksettings.resources.settings_recurrence
import net.onefivefour.echolist.feature.tasksettings.resources.settings_repeat_every
import net.onefivefour.echolist.feature.tasksettings.resources.settings_week_count
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.NumberStepper
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceInterval
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceIntervalPicker
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceState
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.WeekdayPicker
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.isValidDayOfMonth
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.isValidPositiveInt
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.selectedDaysOrDueWeekday
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsRecurrence(
    uiState: MainTaskSettingsUiState.Ready,
    recurrenceLabel: String,
    hasWideCard: Boolean,
    onIntervalSelected: (RecurrenceInterval) -> Unit,
    onRecurrenceDetailChanged: (RecurrenceState) -> Unit,
    onWeekdayToggled: (DayOfWeek) -> Unit
) {
    val recurrence = uiState.recurrenceState

    SettingsSection(number = "02", label = stringResource(Res.string.settings_recurrence), value = recurrenceLabel) {
        Column(
            modifier = Modifier.padding(
                start = EchoListTheme.dimensions.l,
                top = EchoListTheme.dimensions.l,
                end = EchoListTheme.dimensions.l,
                bottom = EchoListTheme.dimensions.xl
            ),
            verticalArrangement = Arrangement.spacedBy(if (hasWideCard) EchoListTheme.dimensions.l else EchoListTheme.dimensions.m)
        ) {
            RecurrenceIntervalPicker(recurrence.interval, onIntervalSelected)
            when (recurrence) {
                RecurrenceState.Off, RecurrenceState.Yearly -> Unit

                is RecurrenceState.Daily -> WeekdayPicker(
                    selectedDays = recurrence.selectedDays,
                    hasWideCard = hasWideCard,
                    onDayToggled = onWeekdayToggled
                )

                is RecurrenceState.Weekly -> {
                    val weekCount = recurrence.everyNWeeks
                    NumberStepper(
                        label = stringResource(Res.string.settings_repeat_every),
                        summary = weekCount?.let {
                            pluralStringResource(Res.plurals.settings_week_count, it, it)
                        }.orEmpty(),
                        value = weekCount,
                        errorMessage = positiveIntervalError(uiState.showRecurrenceValidationErrors, weekCount),
                        onValueChanged = { onRecurrenceDetailChanged(recurrence.copy(everyNWeeks = it)) }
                    )
                    WeekdayPicker(
                        selectedDays = recurrence.selectedDaysOrDueWeekday(uiState.selectedDueDate.toLocalDateOrNull()),
                        hasWideCard = hasWideCard,
                        onDayToggled = onWeekdayToggled
                    )
                }

                is RecurrenceState.Monthly -> {
                    val monthCount = recurrence.everyNMonths
                    NumberStepper(
                        label = stringResource(Res.string.settings_repeat_every),
                        summary = monthCount?.let {
                            pluralStringResource(Res.plurals.settings_month_count, it, it)
                        }.orEmpty(),
                        value = monthCount,
                        errorMessage = positiveIntervalError(uiState.showRecurrenceValidationErrors, monthCount),
                        onValueChanged = { onRecurrenceDetailChanged(recurrence.copy(everyNMonths = it)) }
                    )
                    NumberStepper(
                        label = stringResource(Res.string.settings_day_of_month),
                        summary = "",
                        value = recurrence.dayOfMonth,
                        onValueChanged = { onRecurrenceDetailChanged(recurrence.copy(dayOfMonth = it)) },
                        maximum = 31,
                        errorMessage = when {
                            uiState.showRecurrenceValidationErrors && !isValidDayOfMonth(recurrence.dayOfMonth) ->
                                stringResource(Res.string.settings_day_of_month_required)
                            else -> null
                        }
                    )
                }
            }

            if (uiState.showDueDateRequiredError) {
                Text(
                    text = stringResource(Res.string.settings_due_date_required),
                    style = EchoListTheme.typography.bodySmall,
                    color = EchoListTheme.materialColors.error
                )
            }
        }
    }
}

@Composable
private fun positiveIntervalError(shouldShowValidationErrors: Boolean, value: Int?): String? = when {
    shouldShowValidationErrors && !isValidPositiveInt(value) -> stringResource(Res.string.settings_positive_interval_required)
    else -> null
}
