package net.onefivefour.echolist.core.tasks.domain.model

import kotlinx.datetime.LocalDate

data class DueTaskGroup(
    val taskListId: String,
    val taskListName: String,
    val parentDir: String,
    val tasks: List<DatedTask>
)

data class DatedTask(
    val id: String,
    val title: String,
    val dueDate: LocalDate,
    val isRecurring: Boolean
)
