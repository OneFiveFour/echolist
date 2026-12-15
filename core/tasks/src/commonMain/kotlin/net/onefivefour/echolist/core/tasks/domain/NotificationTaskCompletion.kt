package net.onefivefour.echolist.core.tasks.domain

import net.onefivefour.echolist.core.notifications.domain.NotificationScheduler

import net.onefivefour.echolist.core.tasks.domain.model.MainTask
import net.onefivefour.echolist.core.tasks.domain.model.TaskList
import net.onefivefour.echolist.core.tasks.domain.model.UpdateTaskListParams
import net.onefivefour.echolist.core.tasks.domain.repository.TaskListRepository

/**
 * Marks a recurring task as done in response to a notification "Done" action.
 *
 * There is no "mark single task done" endpoint, so this fetches the owning task
 * list, flips the matching task's [MainTask.isDone] flag, and syncs the whole
 * list. The backend advances the recurring task to its next due date and returns
 * the updated list. On success the notification is rescheduled for the newly
 * computed due date (or cancelled if the task is no longer recurring / due).
 *
 * The currently shown notification is dismissed up front via [NotificationScheduler.cancel]
 * so the interaction feels immediate regardless of network latency.
 *
 * @param taskListRepository repository used to read and update the task list
 * @param notificationScheduler scheduler used to dismiss and reschedule the notification
 * @param taskListId id of the task list that owns the task
 * @param taskId id of the recurring task to mark done
 * @return [Result.success] when the task was marked done and synced, otherwise [Result.failure]
 */
suspend fun completeRecurringTaskFromNotification(
    taskListRepository: TaskListRepository,
    notificationScheduler: NotificationScheduler,
    taskListId: String,
    taskId: String,
    expectedDueDate: String? = null
): Result<Unit> {
    // Dismiss the currently shown notification immediately.
    notificationScheduler.cancel(taskId)

    val updated = taskListRepository.completeTaskOccurrence(taskListId, taskId, expectedDueDate).getOrElse {
        return Result.failure(it)
    }

    updated.tasks.firstOrNull { it.id == taskId }?.let { syncedTask ->
        scheduleTaskNotification(
            scheduler = notificationScheduler,
            task = syncedTask,
            taskListName = updated.name,
            taskListId = updated.id
        )
    }

    return Result.success(Unit)
}

internal suspend fun TaskListRepository.completeTaskOccurrence(
    taskListId: String,
    taskId: String,
    expectedDueDate: String?
): Result<TaskList> {
    val taskList = getTaskList(taskListId).getOrElse { return Result.failure(it) }
    val current = taskList.tasks.firstOrNull { it.id == taskId }
    if (current == null && expectedDueDate == null) {
        return Result.failure(IllegalStateException("Task $taskId not found in task list $taskListId"))
    }
    if (current == null || current.isDone || (expectedDueDate != null && current.dueDate != expectedDueDate)) {
        return Result.success(taskList)
    }

    val updatedTasks = when {
        taskList.isAutoDelete && current.recurrence.isBlank() -> taskList.tasks.filterNot { it.id == taskId }
        else -> taskList.tasks.map { task ->
            when {
                task.id == taskId -> task.copy(isDone = true)
                else -> task
            }
        }
    }

    return updateTaskList(
        UpdateTaskListParams(
            id = taskList.id,
            title = taskList.name,
            tasks = updatedTasks,
            isAutoDelete = taskList.isAutoDelete
        )
    )
}
