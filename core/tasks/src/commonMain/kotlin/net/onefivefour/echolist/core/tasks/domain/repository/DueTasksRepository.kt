package net.onefivefour.echolist.core.tasks.domain.repository

import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup

interface DueTasksRepository {
    suspend fun listDueTasks(): Result<List<DueTaskGroup>>
    suspend fun completeTask(taskListId: String, taskId: String, dueDate: LocalDate): Result<DueTaskGroup>
}
