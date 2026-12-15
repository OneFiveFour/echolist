package net.onefivefour.echolist.core.tasks.data.repository

import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.core.tasks.domain.model.TaskList
import net.onefivefour.echolist.core.tasks.domain.repository.DueTasksRepository
import net.onefivefour.echolist.core.tasks.domain.repository.TaskListRepository

internal class DueTasksRepositoryImpl(
    private val taskListRepository: TaskListRepository
) : DueTasksRepository {
    override suspend fun listDueTasks(): Result<List<DueTaskGroup>> =
        // The global query takes an inclusive cutoff in YYYY-MM-DD. Include past dates too.
        taskListRepository
            .listUpcomingMainTasks(LocalDate(0, 1, 1))
            .map { tasks ->
                tasks
                    .groupBy { it.taskListId }
                    .map { (taskListId, sourceTasks) ->
                        val source = sourceTasks.first()
                        DueTaskGroup(
                            taskListId = taskListId,
                            taskListName = source.taskListTitle,
                            parentDir = source.parentDir,
                            tasks = sourceTasks.map { task ->
                                DatedTask(
                                    id = task.taskId,
                                    title = task.title,
                                    dueDate = task.dueDate,
                                    isRecurring = task.isRecurring == true
                                )
                            }.sortedBy { it.dueDate }
                        )
                    }
            }

    override suspend fun completeTask(taskListId: String, taskId: String, dueDate: LocalDate): Result<DueTaskGroup> {
        taskListRepository.completeTask(taskListId, taskId, expectedDueDate = dueDate.toString())
            .getOrElse { return Result.failure(it) }
        val taskList = taskListRepository.getTaskList(taskListId).getOrElse { return Result.failure(it) }
        return Result.success(taskList).mapCatching { it.toDueTaskGroup() }
    }
}

private fun TaskList.toDueTaskGroup(): DueTaskGroup = DueTaskGroup(
    taskListId = id,
    taskListName = name,
    parentDir = parentDir,
    tasks = tasks.filter { !it.isDone && it.dueDate.isNotEmpty() }.map { task ->
        DatedTask(
            id = task.id,
            title = task.description,
            dueDate = LocalDate.parse(task.dueDate),
            isRecurring = task.recurrence.isNotBlank()
        )
    }.sortedBy { it.dueDate }
)
