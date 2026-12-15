package net.onefivefour.echolist.core.tasks.domain

import net.onefivefour.echolist.core.notifications.domain.NotificationScheduler
import net.onefivefour.echolist.core.tasks.domain.repository.TaskListRepository

/** Dismisses the visible reminder before completing the task through the repository. */
suspend fun completeRecurringTaskFromNotification(
    taskListRepository: TaskListRepository,
    notificationScheduler: NotificationScheduler,
    taskListId: String,
    taskId: String,
    expectedDueDate: String? = null
): Result<Unit> {
    notificationScheduler.cancel(taskId)
    return taskListRepository.completeTask(taskListId, taskId, expectedDueDate)
}
