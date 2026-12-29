package net.onefivefour.echolist.core.tasks.domain.model

/**
 * Shared back-and-forth data between TaskList and MainTaskSettings
 */
data class TaskSettingsChanges(
    val mainTaskId: String,
    val dueDate: String,
    val recurrence: String,
    val isNotificationEnabled: Boolean = true
)