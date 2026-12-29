package net.onefivefour.echolist.feature.tasksettings.ui

import kotlinx.datetime.LocalDate

internal data class MainTaskSettingsUiState(
    val selectedDueDate: LocalDate?,
    val recurrenceState: RecurrenceState,
    val isNotificationEnabled: Boolean = true,
    val showRecurrenceValidationErrors: Boolean = false,
    val showDueDateRequiredError: Boolean = false
) {
    val isNotificationToggleEnabled: Boolean
        get() = selectedDueDate != null
}
