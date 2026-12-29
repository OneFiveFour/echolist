package net.onefivefour.echolist.feature.tasksettings.ui

import net.onefivefour.echolist.core.tasks.domain.model.TaskSettingsChanges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.nextOrSame
import kotlinx.datetime.parseOrNull
import net.onefivefour.echolist.core.notifications.domain.NotificationPermissionChecker
import net.onefivefour.echolist.core.notifications.domain.NotificationPermissionRequester

internal class MainTaskSettingsViewModel(
    private val mainTaskId: String,
    currentDueDate: String,
    currentRecurrence: String,
    currentIsNotificationEnabled: Boolean,
    private val permissionChecker: NotificationPermissionChecker,
    private val permissionRequester: NotificationPermissionRequester,
    private val resultBus: net.onefivefour.echolist.core.tasks.domain.TaskSettingsResultSink
) : ViewModel() {

    val uiState: StateFlow<MainTaskSettingsUiState>
        field = MutableStateFlow<MainTaskSettingsUiState>(
            MainTaskSettingsUiState(
                selectedDueDate = LocalDate.parseOrNull(currentDueDate),
                recurrenceState = rruleToRecurrenceState(currentRecurrence),
                isNotificationEnabled = currentIsNotificationEnabled
            )
        )

    fun onDateSelected(date: LocalDate) {
        uiState.update { state ->
            state.copy(
                selectedDueDate = date,
                showRecurrenceValidationErrors = false,
                showDueDateRequiredError = false
            ).alignWeeklyDueDate()
        }
        confirm()
    }

    fun onDateCleared() {
        uiState.update {
            it.copy(
                selectedDueDate = null,
                recurrenceState = RecurrenceState.Off,
                showRecurrenceValidationErrors = false,
                showDueDateRequiredError = false
            )
        }
        confirm()
    }

    fun onNotificationToggleChanged(isEnabled: Boolean) {
        uiState.update { it.copy(isNotificationEnabled = isEnabled && it.isNotificationToggleEnabled) }
        confirm()
    }

    fun onRecurrenceIntervalSelected(interval: RecurrenceInterval) {
        val newRecurrenceState = when (interval) {
            RecurrenceInterval.Off -> RecurrenceState.Off
            RecurrenceInterval.Daily -> RecurrenceState.Daily()
            RecurrenceInterval.Weekly -> RecurrenceState.Weekly()
            RecurrenceInterval.Monthly -> RecurrenceState.Monthly()
            RecurrenceInterval.Yearly -> RecurrenceState.Yearly
        }

        uiState.update { state ->
            if (state.recurrenceState.interval == interval) state else state.copy(
                recurrenceState = newRecurrenceState,
                showRecurrenceValidationErrors = false,
                showDueDateRequiredError = false
            )
        }
        confirm()
    }

    fun onRecurrenceDetailChanged(state: RecurrenceState) {
        uiState.update { it.copy(recurrenceState = state).alignWeeklyDueDate() }
        confirm()
    }

    fun onWeekdayToggled(day: DayOfWeek) {
        val state = uiState.value
        val recurrence = when (val current = state.recurrenceState) {
            is RecurrenceState.Daily -> current.copy(selectedDays = toggleDay(current.selectedDays, day))
            is RecurrenceState.Weekly -> current.copy(
                selectedDays = toggleDay(current.selectedDaysOrDueWeekday(state.selectedDueDate), day)
            )
            else -> return
        }
        onRecurrenceDetailChanged(recurrence)
    }

    private fun confirm() {
        val currentState = uiState.value

        if (currentState.recurrenceState != RecurrenceState.Off && currentState.selectedDueDate == null) {
            uiState.update { it.copy(showDueDateRequiredError = true) }
            return
        }

        if (!currentState.recurrenceState.hasValidDetails()) {
            uiState.update { it.copy(showRecurrenceValidationErrors = true) }
            return
        }

        viewModelScope.launch {
            resultBus.emit(currentState.toTaskSettingsChanges())
        }
    }

    fun onScreenLeaving() {
        viewModelScope.launch {
            val state = uiState.value

            if (!state.isNotificationEnabled || state.selectedDueDate == null || !state.recurrenceState.hasValidDetails()) {
                return@launch
            }

            val isGranted = runCatching { permissionChecker.isGranted() }.getOrDefault(false)
            if (isGranted) return@launch

            val wasGranted = runCatching { permissionRequester.request() }.getOrDefault(false)
            if (wasGranted) return@launch

            uiState.update { it.copy(isNotificationEnabled = false) }

            resultBus.emit(state.toTaskSettingsChanges(isNotificationEnabled = false))
        }
    }

    private fun MainTaskSettingsUiState.toTaskSettingsChanges(
        isNotificationEnabled: Boolean = this.isNotificationEnabled
    ): TaskSettingsChanges = TaskSettingsChanges(
        mainTaskId = mainTaskId,
        dueDate = selectedDueDate?.toString().orEmpty(),
        recurrence = recurrenceState.toRrule(),
        isNotificationEnabled = isNotificationEnabled
    )
}

private fun MainTaskSettingsUiState.alignWeeklyDueDate(): MainTaskSettingsUiState {
    val rule = recurrenceState as? RecurrenceState.Weekly ?: return this
    if (rule.selectedDays.isEmpty()) return this
    val date = selectedDueDate ?: return this
    if (date.dayOfWeek in rule.selectedDays) return this

    val nextDueDate = rule.selectedDays.minOf { day -> date.nextOrSame(day) }
    return copy(selectedDueDate = nextDueDate)
}
